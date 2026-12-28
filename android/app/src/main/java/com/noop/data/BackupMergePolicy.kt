package com.noop.data

/**
 * Explicit Android backup-merge identity contract. No writable table may be inferred from a
 * backup's sqlite_master. A new Room entity requires a reviewed policy before it can be merged.
 *
 * This is the record-level policy, not the transaction/orchestration layer. All lookups and
 * inserts must run in one writer transaction against the live store, with a validated and
 * migrated staged source. Current records win; no UPDATE, REPLACE or DELETE is generated.
 */
internal object BackupMergePolicy {
    enum class Role { OBSERVATION, USER, REGISTRY, TOMBSTONE, DERIVED, LINKED, FUZZY }

    data class Table(
        val name: String,
        val primary: List<String>,
        val role: Role,
        val alternate: List<String> = emptyList(),
    )

    private val deviceTime = listOf("deviceId", "ts")
    private val deviceDay = listOf("deviceId", "day")
    private val deviceStart = listOf("deviceId", "startTs")
    private val id = listOf("id")

    // Registry before dependent records; tombstones before incoming sessions; parent before child.
    // The role is deliberately explicit: callers must dispatch DERIVED, TOMBSTONE, LINKED and
    // FUZZY to specialized handling before allowing an insert.
    val tables = listOf(
        Table("device", id, Role.REGISTRY),
        Table("pairedDevice", id, Role.REGISTRY),
        Table("dayOwnership", listOf("day"), Role.REGISTRY),
        Table("dismissedWorkout", deviceStart, Role.TOMBSTONE),
        Table("dismissedSleep", deviceStart, Role.TOMBSTONE),
        Table("hrSample", deviceTime, Role.OBSERVATION),
        Table("rrInterval", listOf("deviceId", "ts", "rrMs", "seq"), Role.OBSERVATION),
        Table("event", listOf("deviceId", "ts", "kind"), Role.OBSERVATION),
        Table("battery", deviceTime, Role.OBSERVATION),
        Table("spo2Sample", deviceTime, Role.OBSERVATION),
        Table("skinTempSample", deviceTime, Role.OBSERVATION),
        Table("stepSample", deviceTime, Role.OBSERVATION),
        Table("sleepStateSample", deviceTime, Role.OBSERVATION),
        Table("respSample", deviceTime, Role.OBSERVATION),
        Table("gravitySample", deviceTime, Role.OBSERVATION),
        Table("ppgHrSample", deviceTime, Role.OBSERVATION),
        Table("ppgWaveformSample", deviceTime, Role.OBSERVATION),
        Table("ecgWaveformSample", listOf("deviceId", "ts", "sequence"), Role.OBSERVATION),
        Table("v18AuxSample", deviceTime, Role.OBSERVATION),
        Table("ouraMetSample", deviceTime, Role.FUZZY),
        Table("dailyMetric", deviceDay, Role.DERIVED),
        Table("metricSeries", listOf("deviceId", "day", "key"), Role.DERIVED),
        Table("scoreInputProvenance", listOf("deviceId", "day", "key"), Role.DERIVED),
        Table("appleDaily", deviceDay, Role.OBSERVATION),
        Table("appleStepHour", deviceTime, Role.OBSERVATION),
        Table("sleepSession", deviceStart, Role.USER),
        Table("workout", listOf("deviceId", "startTs", "sport"), Role.USER),
        Table("journal", listOf("deviceId", "day", "question"), Role.USER),
        Table("labMarker", id, Role.USER, listOf("deviceId", "markerKey", "takenAt", "source")),
        Table("liveSession", deviceStart, Role.USER),
        Table("coachMessage", id, Role.USER),
        Table("liftExercise", id, Role.USER, listOf("deviceId", "name")),
        Table("liftProgram", id, Role.USER),
        Table("liftProgramItem", id, Role.LINKED),
        Table("liftSession", id, Role.LINKED, listOf("deviceId", "startTs", "sport")),
        Table("liftSet", id, Role.LINKED),
    )

    enum class Decision { NEW, DUPLICATE, CONFLICT }

    // A row is a map of column name to SQLite storage value. In particular, blobs compare by
    // contents (ByteArray equality would otherwise be referential), and NULL is not numeric zero.
    private fun sameValue(a: Any?, b: Any?): Boolean = when {
        a is ByteArray && b is ByteArray -> a.contentEquals(b)
        else -> a == b
    }

    /**
     * The caller must supply all matching live rows (primary OR natural unique key).
     * A natural-key collision with a different surrogate ID is a conflict, never a duplicate:
     * linked records would otherwise point at an unrelated or absent parent.
     */
    fun classify(incoming: Map<String, Any?>, matches: List<Map<String, Any?>>): Decision {
        if (matches.isEmpty()) return Decision.NEW
        if (matches.size != 1) return Decision.CONFLICT
        val existing = matches.single()
        return if (incoming.keys == existing.keys &&
            incoming.all { (column, value) -> sameValue(value, existing[column]) }
        ) Decision.DUPLICATE else Decision.CONFLICT
    }

    data class Lookup(val sql: String, val args: List<Any?>)

    // Names come exclusively from the registry above, never from an archive.
    fun identityLookup(table: Table, row: Map<String, Any?>): Lookup {
        require(table in tables)
        val keys = listOf(table.primary, table.alternate).filter { it.isNotEmpty() }
        val columns = keys.flatten()
        require(columns.all { row.containsKey(it) && row[it] != null }) {
            "Missing or null identity in ${table.name}"
        }
        val predicate = keys.joinToString(" OR ") { key ->
            key.joinToString(" AND ", prefix = "(", postfix = ")") { "`$it` = ?" }
        }
        return Lookup("SELECT * FROM `${table.name}` WHERE $predicate", columns.map { row[it] })
    }
}
