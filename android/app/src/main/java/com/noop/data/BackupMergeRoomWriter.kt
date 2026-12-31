package com.noop.data

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adapter for the exact-key record engine. The live handle must be obtained from Room inside
 * RoomDatabase.runInTransaction; the source must be a separately staged, schema-validated database.
 * This adapter never closes Room, replaces a database file, or commits its caller's transaction.
 */
internal class BackupMergeRoomWriter(
    private val live: SupportSQLiteDatabase,
) : BackupMergeRecords.Writer {
    override fun find(lookup: BackupMergePolicy.Lookup): List<Map<String, Any?>> {
        check(live.inTransaction())
        return live.query(SimpleSQLiteQuery(lookup.sql, lookup.args.toTypedArray())).use { cursor ->
            buildList { while (cursor.moveToNext()) add(readRow(cursor)) }
        }
    }

    override fun insert(table: BackupMergePolicy.Table, row: Map<String, Any?>) {
        check(live.inTransaction())
        require(table in BackupMergePolicy.tables)
        val values = ContentValues(row.size)
        for ((column, value) in row) {
            when (value) {
                null -> values.putNull(column)
                is Long -> values.put(column, value)
                is Double -> values.put(column, value)
                is String -> values.put(column, value)
                is ByteArray -> values.put(column, value)
                else -> error("Unsupported SQLite value")
            }
        }
        // No IGNORE: a non-identity constraint or storage failure must abort the outer transaction.
        check(live.insert(table.name, SQLiteDatabase.CONFLICT_ABORT, values) != -1L)
    }

    data class Preview(val counts: BackupMergeRecords.Counts, val deferred: Long)

    private class PreviewRollback(val preview: Preview) : RuntimeException()

    companion object {
        /**
         * Run all record policies in one Room writer transaction. Throwing the private
         * sentinel rolls back a preview. Apply requires a matching report and a safety snapshot. Specialized rows use the same ordering and transaction as observations.
         */
        fun previewObservations(
            source: SupportSQLiteDatabase,
            live: WhoopDatabase,
            approved: Preview? = null,
            snapshot: (() -> Unit)? = null,
            checkCancelled: () -> Unit = {},
            progress: (Long, Long) -> Unit = { _, _ -> },
        ): Preview {
            check(!live.inTransaction())
            var total = 0L
            var tablesCounted = 0L
            progress(tablesCounted, -6L)
            for (table in BackupMergePolicy.tables) {
                checkCancelled()
                source.query("SELECT COUNT(*) FROM `${table.name}`").use { c ->
                    check(c.moveToFirst())
                    total += c.getLong(0)
                }
                tablesCounted++
                progress(tablesCounted, -6L)
            }
            var report: Preview? = null
            try {
                live.runInTransaction(Runnable {
                    val target = live.openHelper.writableDatabase
                    require(source !== target)
                    checkCancelled()
                    if (approved != null) {
                        // Report the safety-copy stage only after counting and acquiring the writer lock.
                        val saveSnapshot = checkNotNull(snapshot)
                        progress(0L, -3L)
                        saveSnapshot()
                    }
                    var new = 0L
                    var duplicate = 0L
                    var conflict = 0L
                    var deferred = 0L
                    progress(0, total)
                    for (table in BackupMergePolicy.tables) {
                        val before = new + duplicate + conflict + deferred
                        val counts = mergeTable(source, target, table, checkCancelled) { current ->
                            val done = before + current.processed
                            if (done == 1L || done % 512L == 0L || done == total) progress(done, total)
                        }
                        new += counts.inserted
                        duplicate += counts.duplicates
                        conflict += counts.conflicts
                        deferred += counts.deferred
                    }
                    val result = Preview(BackupMergeRecords.Counts(new, duplicate, conflict), deferred)
                    check(result.counts.processed + deferred == total)
                    checkCancelled()
                    if (approved == null) throw PreviewRollback(result)
                    check(result == approved) { "The records changed. Preview the backup again." }
                    progress(total, -5L)
                    target.query("PRAGMA quick_check(1)").use { c ->
                        check(c.moveToFirst() && c.getString(0) == "ok" && !c.moveToNext())
                    }
                    checkCancelled()
                    report = result
                })
            } catch (done: PreviewRollback) {
                return done.preview
            }
            return checkNotNull(report)
        }

        private fun readRow(cursor: Cursor): Map<String, Any?> =
            cursor.columnNames.mapIndexed { i, name ->
                name to when (cursor.getType(i)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(i)
                    Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(i)
                    Cursor.FIELD_TYPE_STRING -> cursor.getString(i)
                    Cursor.FIELD_TYPE_BLOB -> cursor.getBlob(i)
                    else -> error("Unknown SQLite storage class")
                }
            }.toMap()

        /**
         * Stream a validated table; column names must agree with the live table, regardless of
         * physical column order after migrations. No source-provided names become SQL identifiers.
         * The cursor stays open only for the synchronous merge call.
         */
        fun mergeTable(
            source: SupportSQLiteDatabase,
            live: SupportSQLiteDatabase,
            table: BackupMergePolicy.Table,
            checkCancelled: () -> Unit = {},
            progress: (BackupMergeRecords.Counts) -> Unit = {},
        ): BackupMergeRecords.Counts {
            check(source !== live && live.inTransaction())
            require(table in BackupMergePolicy.tables)
            val sql = "SELECT * FROM `${table.name}`"
            val liveColumns = live.query("$sql LIMIT 0").use { it.columnNames.toSet() }
            val order = if (table.name == "ouraMetSample") " ORDER BY deviceId,ts,met" else if (table.role == BackupMergePolicy.Role.OBSERVATION) "" else " ORDER BY " + table.primary.joinToString(",") { "`$it`" }
            return source.query(sql + order).use { cursor ->
                require(cursor.columnNames.toSet() == liveColumns) { "Schema mismatch: ${table.name}" }
                val rows = generateSequence { if (cursor.moveToNext()) readRow(cursor) else null }
                val writer = BackupMergeRoomWriter(live)
                when {
                    table.name == "labMarker" ->
                        BackupMergeRecords.mergeLabMarkers(table, rows, writer, checkCancelled, progress)
                    table.role == BackupMergePolicy.Role.OBSERVATION ->
                        BackupMergeRecords.mergeObservations(table, rows, writer, checkCancelled, progress)
                    else -> {
                        var added = 0L
                        var identical = 0L
                        var conflicts = 0L
                        var deferred = 0L
                        for (raw in rows) {
                            checkCancelled()
                            // Historical devices cannot take over a BLE connection or activate a pairing.
                            val row = when (table.name) {
                                "pairedDevice" -> raw + mapOf("status" to "archived", "peripheralId" to null)
                                "device" -> raw + ("mac" to null)
                                else -> raw
                            }
                            if (table.name == "scoreInputProvenance" ||
                                (table.role == BackupMergePolicy.Role.DERIVED &&
                                    (row["deviceId"] as? String)?.endsWith("-noop") == true) ||
                                (table.name == "liveSession" && row["endTs"] == null)) {
                                deferred++
                                progress(BackupMergeRecords.Counts(added, identical, conflicts, deferred))
                                continue
                            }
                            val matches = writer.find(BackupMergePolicy.identityLookup(table, row))
                            when (BackupMergePolicy.classify(row, matches)) {
                                BackupMergePolicy.Decision.CONFLICT -> conflicts++
                                BackupMergePolicy.Decision.DUPLICATE -> identical++
                                BackupMergePolicy.Decision.NEW -> {
                                    if (writer.permitsIncoming(source, table, row)) {
                                        writer.insert(table, row)
                                        added++
                                    } else conflicts++
                                }
                            }
                            progress(BackupMergeRecords.Counts(added, identical, conflicts, deferred))
                        }
                        checkCancelled()
                        BackupMergeRecords.Counts(added, identical, conflicts, deferred)
                    }
                }
            }
        }
    }

    private fun permitsIncoming(
        source: SupportSQLiteDatabase,
        table: BackupMergePolicy.Table,
        row: Map<String, Any?>,
    ): Boolean {
        val device = row["deviceId"] as? String
        // All SQL fragments and identifiers below come from this class. Only values are bound.
        fun exists(sql: String, vararg args: Any?): Boolean =
            live.query(SimpleSQLiteQuery(sql, args)).use { it.moveToFirst() }

        fun sameParent(name: String, id: Any?): Boolean {
            if (id == null) return false
            val query = SimpleSQLiteQuery("SELECT * FROM `$name` WHERE id = ? AND deviceId = ?", arrayOf(id, device))
            val original = source.query(query).use { if (it.moveToFirst()) readRow(it) else null } ?: return false
            val current = live.query(query).use { if (it.moveToFirst()) readRow(it) else null } ?: return false
            return BackupMergePolicy.classify(original, listOf(current)) == BackupMergePolicy.Decision.DUPLICATE
        }

        val start = row["startTs"]
        val end = row["endTs"]
        val base = device?.removeSuffix("-noop")
        fun overlaps(name: String, extra: String = ""): Boolean =
            exists("SELECT 1 FROM `$name` WHERE deviceId IN (?,?) AND startTs < ? AND endTs > ? $extra LIMIT 1",
                base, "$base-noop", end, start)

        return when (table.name) {
            "dismissedSleep" -> !overlaps("sleepSession")
            "dismissedWorkout" -> !overlaps("workout")
            "sleepSession" -> !overlaps("dismissedSleep") &&
                !overlaps("sleepSession", "AND userEdited = 1")
            "workout" -> (row["sport"] != "detected" || !overlaps("dismissedWorkout")) &&
                !exists("SELECT 1 FROM workout WHERE deviceId = ? AND startTs = ? AND sport <> ?",
                    device, start, row["sport"])
            "liveSession" -> end != null
            "liftProgramItem" -> sameParent("liftProgram", row["programId"]) &&
                !exists("SELECT 1 FROM liftProgramItem WHERE programId = ? AND ord = ?", row["programId"], row["ord"])
            "liftSession" -> (row["programId"] == null || sameParent("liftProgram", row["programId"])) &&
                run {
                    val lookup = SimpleSQLiteQuery(
                        "SELECT * FROM workout WHERE deviceId = ? AND startTs = ? AND sport = ?",
                        arrayOf(device, start, row["sport"]),
                    )
                    val old = source.query(lookup).use { if (it.moveToFirst()) readRow(it) else null }
                    val current = live.query(lookup).use { if (it.moveToFirst()) readRow(it) else null }
                    old != null && current != null &&
                        BackupMergePolicy.classify(old, listOf(current)) == BackupMergePolicy.Decision.DUPLICATE
                }
            "liftSet" -> sameParent("liftSession", row["sessionId"]) &&
                !exists("SELECT 1 FROM liftSet WHERE sessionId = ? AND ord = ?", row["sessionId"], row["ord"])
            "dayOwnership" -> exists("SELECT 1 FROM pairedDevice WHERE id = ?", device)
            "ouraMetSample" -> {
                val time = row["ts"] as Long
                val period = row["epochS"] as Long
                require(period in 1L..Int.MAX_VALUE.toLong() && time in 0L..(Long.MAX_VALUE - period))
                !exists("SELECT 1 FROM ouraMetSample WHERE deviceId = ? AND ts BETWEEN ? AND ? " +
                    "AND abs(ts - ?) * 2 < min(epochS, ?) LIMIT 1", device, time-period, time+period, time, period)
            }
            // Computed scores are regenerated from observations. Do not mix backup provenance
            // into a day already owned by the current store.
            "dailyMetric", "metricSeries" -> device?.endsWith("-noop") == false
            "scoreInputProvenance" -> false
            "journal", "labMarker", "coachMessage", "device", "pairedDevice", "liftExercise", "liftProgram" -> true
            else -> error("No merge policy for ${table.name}")
        }
    }
}
