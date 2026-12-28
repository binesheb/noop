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

    companion object {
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
            require(table in BackupMergePolicy.tables && table.role == BackupMergePolicy.Role.OBSERVATION)
            val sql = "SELECT * FROM `${table.name}`"
            val liveColumns = live.query("$sql LIMIT 0").use { it.columnNames.toSet() }
            return source.query(sql).use { cursor ->
                require(cursor.columnNames.toSet() == liveColumns) { "Schema mismatch: ${table.name}" }
                val rows = generateSequence { if (cursor.moveToNext()) readRow(cursor) else null }
                BackupMergeRecords.mergeObservations(table, rows, BackupMergeRoomWriter(live), checkCancelled, progress)
            }
        }
    }
}
