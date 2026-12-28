package com.noop.data

import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.sql.Connection
import java.sql.DriverManager

class BackupMergeRecordsTest {
    private val table = BackupMergePolicy.tables.single { it.name == "hrSample" }

    private fun row(ts: Long, bpm: Long): Map<String, Any?> =
        mapOf("deviceId" to "strap-a", "ts" to ts, "bpm" to bpm)

    private fun Connection.writer() = object : BackupMergeRecords.Writer {
        override fun find(lookup: BackupMergePolicy.Lookup): List<Map<String, Any?>> =
            prepareStatement(lookup.sql).use { stmt ->
                lookup.args.forEachIndexed { i, arg -> stmt.setObject(i + 1, arg) }
                stmt.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) add(row(rs.getLong("ts"), rs.getLong("bpm")))
                    }
                }
            }

        override fun insert(table: BackupMergePolicy.Table, row: Map<String, Any?>) {
            check(table.name == "hrSample")
            prepareStatement("INSERT INTO hrSample(deviceId, ts, bpm) VALUES (?, ?, ?)").use { stmt ->
                listOf("deviceId", "ts", "bpm").forEachIndexed { i, col ->
                    stmt.setObject(i + 1, row[col])
                }
                check(stmt.executeUpdate() == 1)
            }
        }
    }

    private fun Connection.readAll(): List<Pair<Long, Long>> =
        createStatement().use { stmt ->
            stmt.executeQuery("SELECT ts,bpm FROM hrSample ORDER BY ts").use { rs ->
                buildList { while (rs.next()) add(rs.getLong(1) to rs.getLong(2)) }
            }
        }

    private fun Connection.seed() {
        createStatement().use {
            it.execute("CREATE TABLE hrSample (deviceId TEXT NOT NULL, ts INTEGER NOT NULL, bpm INTEGER NOT NULL, PRIMARY KEY(deviceId,ts))")
            it.execute("INSERT INTO hrSample VALUES ('strap-a', 2, 72), ('strap-a', 3, 73), ('strap-a', 4, 74)")
        }
        autoCommit = false
    }

    @Test
    fun oldHistoryMergesAndCurrentConflictSurvivesRepeatImport() {
        DriverManager.getConnection("jdbc:sqlite::memory:").use { db ->
            db.seed()
            val backup = listOf(row(1, 71), row(2, 72), row(3, 99))
            val progress = mutableListOf<Long>()
            val first = BackupMergeRecords.mergeObservations(table, backup.asSequence(), db.writer(),
                progress = { progress += it.processed })
            assertEquals(BackupMergeRecords.Counts(1, 1, 1), first)
            assertEquals(listOf(1L, 2L, 3L), progress)
            db.commit()
            val second = BackupMergeRecords.mergeObservations(table, backup.asSequence(), db.writer())
            assertEquals(BackupMergeRecords.Counts(0, 2, 1), second)
            db.commit()
            assertEquals(listOf(1L to 71L, 2L to 72L, 3L to 73L, 4L to 74L), db.readAll())
        }
    }

    @Test
    fun cancellationAllowsTransactionRollbackWithoutLosingCurrentRows() {
        DriverManager.getConnection("jdbc:sqlite::memory:").use { db ->
            db.seed()
            var count = 0
            try {
                BackupMergeRecords.mergeObservations(table, sequenceOf(row(1, 71), row(5, 75)), db.writer(),
                    checkCancelled = { if (++count == 2) throw IllegalStateException("cancelled") })
                fail("Expected cancellation")
            } catch (_: IllegalStateException) {
                db.rollback()
            }
            assertEquals(listOf(2L to 72L, 3L to 73L, 4L to 74L), db.readAll())
        }
    }

    @Test
    fun specializedTablesCannotUseObservationMerge() {
        DriverManager.getConnection("jdbc:sqlite::memory:").use { db ->
            val tombstone = BackupMergePolicy.tables.single { it.name == "dismissedSleep" }
            try {
                BackupMergeRecords.mergeObservations(tombstone, emptySequence(), db.writer())
                fail("A tombstone needs its dedicated policy")
            } catch (_: IllegalArgumentException) {
                // expected
            }
        }
    }
    @Test
    fun labMarkerNaturalCollisionPreservesCurrentAndRepeatSkipsNew() {
        val lab = BackupMergePolicy.tables.single { it.name == "labMarker" }
        fun marker(id: Long, time: Long, value: Double): Map<String, Any?> =
            mapOf("id" to id, "deviceId" to "strap-a", "markerKey" to "iron",
                "takenAt" to time, "source" to "manual", "value" to value)
        val current = marker(1, 100, 20.0)
        val rows = mutableListOf(current)
        val writer = object : BackupMergeRecords.Writer {
            override fun find(lookup: BackupMergePolicy.Lookup): List<Map<String, Any?>> =
                rows.filter { row ->
                    row["id"] == lookup.args[0] ||
                        listOf("deviceId", "markerKey", "takenAt", "source").map { row[it] } ==
                        lookup.args.drop(1)
                }
            override fun insert(table: BackupMergePolicy.Table, row: Map<String, Any?>) {
                rows.add(row)
            }
        }
        val backup = listOf(marker(2, 100, 99.0), marker(3, 200, 30.0))
        assertEquals(BackupMergeRecords.Counts(1, 0, 1),
            BackupMergeRecords.mergeLabMarkers(lab, backup.asSequence(), writer))
        assertEquals(BackupMergeRecords.Counts(0, 1, 1),
            BackupMergeRecords.mergeLabMarkers(lab, backup.asSequence(), writer))
        assertEquals(listOf(current, backup[1]), rows)
    }
}
