package com.noop.data

import android.app.Application
import androidx.room.Room
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class BackupMergeRoomWriterTest {
    private fun database() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(), WhoopDatabase::class.java,
    ).allowMainThreadQueries().build()

    private inline fun WhoopDatabase.withDb(block: (WhoopDatabase) -> Unit) {
        try { block(this) } finally { close() }
    }

    private val table = BackupMergePolicy.tables.single { it.name == "hrSample" }

    @Test
    fun roomTransactionPreservesNewerRowsAndRunsAgainstSameOpenHandle() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                target.execSQL("INSERT INTO hrSample VALUES ('strap',2,72,0),('strap',3,73,0)")
                staged.execSQL("INSERT INTO hrSample VALUES ('strap',1,71,0),('strap',2,99,0)")
                live.runInTransaction {
                    assertEquals(BackupMergeRecords.Counts(1,0,1), BackupMergeRoomWriter.mergeTable(staged, target, table))
                }
                live.runInTransaction {
                    assertEquals(BackupMergeRecords.Counts(0,1,1), BackupMergeRoomWriter.mergeTable(staged, target, table))
                }
                target.query("SELECT ts,bpm FROM hrSample ORDER BY ts").use { cursor ->
                    val actual = buildList {
                        while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getInt(1))
                    }
                    assertEquals(listOf(1L to 71, 2L to 72, 3L to 73), actual)
                }
            }
        }
    }

    @Test
    fun observationPreviewRollsBackSuccessfulSimulation() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                target.execSQL("INSERT INTO hrSample VALUES ('strap',2,72,0)")
                staged.execSQL("INSERT INTO hrSample VALUES ('strap',1,71,0),('strap',2,99,0)")
                staged.execSQL("INSERT INTO device(id) VALUES ('old-strap')")
                val preview = BackupMergeRoomWriter.previewObservations(staged, live)
                assertEquals(BackupMergeRecords.Counts(1,0,1), preview.counts)
                assertEquals(1L, preview.deferred)
                target.query("SELECT ts,bpm FROM hrSample").use { rows ->
                    assertEquals(1, rows.count)
                    check(rows.moveToFirst())
                    assertEquals(2L, rows.getLong(0))
                    assertEquals(72, rows.getInt(1))
                }
            }
        }
    }

    @Test
    fun cancellingThrowsOutOfRoomTransactionAndRollsBackAllInserts() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                target.execSQL("INSERT INTO hrSample VALUES ('strap',3,73,0)")
                staged.execSQL("INSERT INTO hrSample VALUES ('strap',1,71,0),('strap',2,72,0)")
                var checks = 0
                try {
                    live.runInTransaction {
                        BackupMergeRoomWriter.mergeTable(staged, target, table,
                            checkCancelled = { if (++checks == 2) throw IllegalStateException("cancelled") })
                    }
                    fail("Expected cancellation")
                } catch (_: IllegalStateException) {
                    // Room must roll back the transaction, including the first newly inserted row.
                }
                target.query("SELECT ts FROM hrSample").use { cursor ->
                    assertEquals(1, cursor.count)
                    check(cursor.moveToFirst())
                    assertEquals(3L, cursor.getLong(0))
                }
            }
        }
    }

    @Test
    fun repeatedPreviewKeepsDeviceIdentitiesSeparateAndNeverChangesLiveHistory() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                target.execSQL("INSERT INTO hrSample VALUES ('strap-a',2,72,0),('strap-b',2,82,0)")
                staged.execSQL("INSERT INTO hrSample VALUES ('strap-a',2,72,0),('strap-b',2,99,0),('strap-c',2,92,0)")
                repeat(2) {
                    val preview = BackupMergeRoomWriter.previewObservations(staged, live)
                    assertEquals(BackupMergeRecords.Counts(1,1,1), preview.counts)
                    assertEquals(0L, preview.deferred)
                    target.query("SELECT deviceId,bpm FROM hrSample ORDER BY deviceId").use { rows ->
                        val actual = buildList {
                            while (rows.moveToNext()) add(rows.getString(0) to rows.getInt(1))
                        }
                        assertEquals(listOf("strap-a" to 72, "strap-b" to 82), actual)
                    }
                }
            }
        }
    }

    @Test
    fun previewIncludesBothLabIdentitiesAndRollsBack() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                val sql = "INSERT INTO labMarker(id,deviceId,markerKey,category,day,takenAt,value,unit,source) " +
                    "VALUES (?, 'strap', 'test', 'lab', '2026-12-01', ?, ?, 'unit', 'manual')"
                target.execSQL(sql, arrayOf("current", 1L, 10.0))
                target.execSQL(sql, arrayOf("same", 2L, 20.0))
                staged.execSQL(sql, arrayOf("old", 1L, 99.0))
                staged.execSQL(sql, arrayOf("same", 2L, 20.0))
                staged.execSQL(sql, arrayOf("new", 3L, 30.0))
                repeat(2) {
                    val preview = BackupMergeRoomWriter.previewObservations(staged, live)
                    assertEquals(BackupMergeRecords.Counts(1, 1, 1), preview.counts)
                    assertEquals(0L, preview.deferred)
                    target.query("SELECT id,value FROM labMarker ORDER BY takenAt").use { rows ->
                        assertEquals(2, rows.count)
                        check(rows.moveToFirst())
                        assertEquals("current", rows.getString(0))
                        assertEquals(10.0, rows.getDouble(1), 0.0)
                    }
                }
            }
        }
    }
}
