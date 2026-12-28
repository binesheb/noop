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
                assertEquals(BackupMergeRecords.Counts(2,0,1), preview.counts)
                assertEquals(0L, preview.deferred)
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

    @Test
    fun confirmedMergeProtectsEditedSleepAndPairsAndIsIdempotent() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                target.execSQL("INSERT INTO dismissedSleep VALUES ('a-noop',100,200,0)")
                staged.execSQL("INSERT INTO sleepSession(deviceId,startTs,endTs,userEdited) VALUES ('a',101,201,0)")
                staged.execSQL("INSERT INTO pairedDevice(id,brand,model,sourceKind,capabilities,status,addedAt,lastSeenAt,peripheralId) VALUES ('b','WHOOP','4.0','liveBLE','hr','active',1,2,'old')")
                staged.execSQL("INSERT INTO hrSample VALUES ('b',7,75,0)")
                staged.execSQL("INSERT INTO ouraMetSample VALUES ('ring',60,1.0,0,60),('ring',62,1.0,0,60),('ring',119,1.0,0,60)")
                val plan = BackupMergeRoomWriter.previewObservations(staged, live)
                assertEquals(BackupMergeRecords.Counts(4,0,2), plan.counts)
                var snapshots = 0
                val result = BackupMergeRoomWriter.previewObservations(staged, live, plan, { snapshots++ })
                assertEquals(1, snapshots)
                assertEquals(plan, result)
                target.query("SELECT status,peripheralId FROM pairedDevice WHERE id='b'").use {
                    check(it.moveToFirst())
                    assertEquals("archived", it.getString(0))
                    check(it.isNull(1))
                }
                target.query("SELECT * FROM sleepSession").use { assertEquals(0, it.count) }
                assertEquals(0L, BackupMergeRoomWriter.previewObservations(staged, live).counts.inserted)
            }
        }
    }

    @Test
    fun changedLiveRowsForceNewPreviewAndRollback() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                staged.execSQL("INSERT INTO hrSample VALUES ('a',1,71,0),('a',2,72,0)")
                val preview = BackupMergeRoomWriter.previewObservations(staged, live)
                target.execSQL("INSERT INTO hrSample VALUES ('a',2,82,0)")
                try {
                    BackupMergeRoomWriter.previewObservations(staged, live, preview, {})
                    fail("Stale preview must roll back")
                } catch (e: IllegalStateException) {
                    check(e.message.orEmpty().contains("records changed"))
                }
                target.query("SELECT bpm FROM hrSample").use {
                    assertEquals(1, it.count)
                    check(it.moveToFirst())
                    assertEquals(82, it.getInt(0))
                }
            }
        }
    }
}
