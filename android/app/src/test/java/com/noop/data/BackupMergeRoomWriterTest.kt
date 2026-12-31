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
    fun safetyCopyProgressStartsImmediatelyBeforeSnapshotOnlyOnApply() {
        database().withDb { live ->
            database().withDb { source ->
                val staged = source.openHelper.writableDatabase
                staged.execSQL("INSERT INTO hrSample VALUES ('strap',1,71,0),('strap',2,72,0)")
                val countEvents = (0..BackupMergePolicy.tables.size).map { it.toLong() to -6L }
                val previewEvents = mutableListOf<Pair<Long, Long>>()
                val plan = BackupMergeRoomWriter.previewObservations(staged, live,
                    progress = { done, total ->
                        if (total == -6L) check(!live.inTransaction())
                        previewEvents.add(done to total)
                    })
                assertEquals(countEvents, previewEvents.take(countEvents.size))
                check(previewEvents.drop(countEvents.size).all { it.second >= 0L })
                val expected = plan.counts.processed + plan.deferred
                val cancelledEvents = mutableListOf<Pair<Long, Long>>()
                var cancel = false
                try {
                    BackupMergeRoomWriter.previewObservations(staged, live, plan,
                        snapshot = { fail("Cancellation before counting finishes must not reach the writer") },
                        checkCancelled = { if (cancel) throw java.util.concurrent.CancellationException() },
                        progress = { done, total ->
                            cancelledEvents.add(done to total)
                            if (done == 1L && total == -6L) cancel = true
                        })
                    fail("Expected cancellation before writer transaction")
                } catch (_: java.util.concurrent.CancellationException) {
                    assertEquals(countEvents.take(2), cancelledEvents)
                    check(!live.inTransaction())
                }

                val failedEvents = mutableListOf<Pair<Long, Long>>()
                try {
                    BackupMergeRoomWriter.previewObservations(staged, live, plan,
                        snapshot = { throw IllegalStateException("test snapshot failure") },
                        progress = { done, total -> failedEvents.add(done to total) })
                    fail("Expected snapshot failure")
                } catch (e: IllegalStateException) {
                    assertEquals("test snapshot failure", e.message)
                }
                assertEquals(countEvents + (0L to -3L), failedEvents)
                live.openHelper.writableDatabase.query("SELECT * FROM hrSample").use {
                    assertEquals(0, it.count)
                }

                val applyEvents = mutableListOf<Pair<Long, Long>>()
                val result = BackupMergeRoomWriter.previewObservations(staged, live, plan,
                    snapshot = { assertEquals(countEvents + (0L to -3L), applyEvents) },
                    progress = { done, total ->
                        if (total == -5L) {
                            check(live.inTransaction())
                            assertEquals(expected, done)
                            assertEquals(expected to expected, applyEvents.last())
                        }
                        applyEvents.add(done to total)
                    })
                assertEquals(plan, result)
                assertEquals(countEvents, applyEvents.take(countEvents.size))
                assertEquals(0L to -3L, applyEvents[countEvents.size])
                assertEquals(0L to expected, applyEvents[countEvents.size + 1])
                assertEquals(expected to -5L, applyEvents.last())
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
                val events = mutableListOf<Pair<Long, Long>>()
                try {
                    BackupMergeRoomWriter.previewObservations(staged, live, preview, {},
                        progress = { done, total -> events.add(done to total) })
                    fail("Stale preview must roll back")
                } catch (e: IllegalStateException) {
                    check(e.message.orEmpty().contains("records changed"))
                }
                check(events.none { it.second == -5L })
                target.query("SELECT bpm FROM hrSample").use {
                    assertEquals(1, it.count)
                    check(it.moveToFirst())
                    assertEquals(82, it.getInt(0))
                }
            }
        }
    }

    @Test
    fun conflictingWorkoutCannotAdoptBackupLiftSessionOrSets() {
        database().withDb { live ->
            database().withDb { source ->
                val target = live.openHelper.writableDatabase
                val staged = source.openHelper.writableDatabase
                val prefix = "INSERT INTO workout(deviceId,startTs,endTs,sport,source) VALUES "
                target.execSQL(prefix + "('a',1,9,'lift','manual')")
                staged.execSQL(prefix + "('a',1,8,'lift','manual'),('a',10,20,'lift','manual')")
                staged.execSQL("INSERT INTO liftSession(id,deviceId,startTs,endTs,sport) VALUES ('bad','a',1,8,'lift'),('good','a',10,20,'lift')")
                staged.execSQL("INSERT INTO liftSet(id,deviceId,sessionId,ord,exercise,setIndex,isWarmup) VALUES ('1','a','bad',0,'press',0,0),('2','a','good',0,'press',0,0)")
                val plan = BackupMergeRoomWriter.previewObservations(staged, live)
                assertEquals(BackupMergeRecords.Counts(3,0,3), plan.counts)
                BackupMergeRoomWriter.previewObservations(staged, live, plan, {})
                target.query("SELECT sessionId FROM liftSet").use {
                    assertEquals(1, it.count)
                    check(it.moveToFirst())
                    assertEquals("good", it.getString(0))
                }
            }
        }
    }

    @Test
    fun fileImportSnapshotsCurrentDataKeepsLiveHandleAndQueuesScoring() {
        val app = RuntimeEnvironment.getApplication()
        val executor = java.util.concurrent.Executors.newSingleThreadExecutor()
        try {
            executor.submit(Runnable {
                val name = "old-history.sqlite"
                val archive = app.getDatabasePath(name)
                try {
                    Room.databaseBuilder(app, WhoopDatabase::class.java, name).build().withDb { source ->
                        source.openHelper.writableDatabase.execSQL("INSERT INTO hrSample VALUES ('a',1,71,0)")
                    }
                    // Recreate the last pre-Oura schema on disk. Migration must run only on the copy.
                    android.database.sqlite.SQLiteDatabase.openDatabase(archive.path, null,
                        android.database.sqlite.SQLiteDatabase.OPEN_READWRITE).use { old ->
                        old.execSQL("DROP TABLE ouraMetSample")
                        old.version = 42
                    }
                    val zip = java.io.File(app.cacheDir, "old.noopbak")
                    java.util.zip.ZipOutputStream(zip.outputStream()).use { out ->
                        out.putNextEntry(java.util.zip.ZipEntry("noop-backup.sqlite"))
                        archive.inputStream().use { it.copyTo(out) }
                        out.closeEntry()
                        out.putNextEntry(java.util.zip.ZipEntry("settings.json"))
                        out.write("""{"units.system":"imperial"}""".toByteArray())
                        out.closeEntry()
                    }
                    val uri = android.net.Uri.fromFile(zip)
                    val prefs = com.noop.ui.NoopPrefs.of(app)
                    check(prefs.edit().putString(com.noop.ui.NoopPrefs.KEY_UNIT_SYSTEM, "metric").commit())
                    val live = WhoopDatabase.get(app)
                    val db = live.openHelper.writableDatabase
                    db.execSQL("INSERT INTO hrSample VALUES ('a',2,72,0)")
                    val hashed = mutableListOf<Pair<Long, Long>>()
                    val plan = DataBackup.importFrom(app, uri, fingerprintProgress = { done, total ->
                        assertEquals(archive.length(), total)
                        hashed.add(done to total)
                    })
                    check(plan is DataBackup.ImportResult.MergePreview) { plan.toString() }
                    assertEquals(0L to archive.length(), hashed.first())
                    assertEquals(archive.length() to archive.length(), hashed.last())
                    check(hashed.size >= 2 && hashed.zipWithNext().all { (a, b) -> a.first < b.first })
                    check(hashed.all { (done, total) -> done in 0L..total })
                    assertEquals(1L, plan.report.counts.inserted)
                    db.query("SELECT * FROM hrSample").use { assertEquals(1, it.count) }
                    val snapshotBytes = mutableListOf<Long>()
                    val applied = DataBackup.importFrom(app, uri, approval = plan,
                        progress = { done, total -> if (total == -3L) snapshotBytes.add(done) })
                    check(applied is DataBackup.ImportResult.Merged) { applied.toString() }
                    check(live === WhoopDatabase.get(app))
                    assertEquals("metric", prefs.getString(com.noop.ui.NoopPrefs.KEY_UNIT_SYSTEM, null))
                    val replay = DataBackup.importFrom(app, android.net.Uri.fromFile(archive))
                    check(replay is DataBackup.ImportResult.MergePreview) { replay.toString() }
                    assertEquals(0L, replay.report.counts.inserted)
                    assertEquals(1L, replay.report.counts.duplicates)
                    db.query("SELECT * FROM hrSample").use { assertEquals(2, it.count) }
                    val snapshot = java.io.File(app.noBackupFilesDir, "before-merge.sqlite")
                    assertEquals(0L, snapshotBytes.first())
                    check(snapshotBytes.size >= 2 && snapshotBytes.zipWithNext().all { (before, after) -> after > before })
                    assertEquals(snapshot.length(), snapshotBytes.last())
                    android.database.sqlite.SQLiteDatabase.openDatabase(snapshot.path, null,
                        android.database.sqlite.SQLiteDatabase.OPEN_READONLY).use { saved ->
                        saved.rawQuery("SELECT bpm FROM hrSample", null).use {
                            assertEquals(1, it.count)
                            check(it.moveToFirst())
                            assertEquals(72, it.getInt(0))
                        }
                    }
                    check(app.noBackupFilesDir.listFiles().orEmpty().any { it.name.startsWith("merge-rescore-") })
                    check(!java.io.File(app.cacheDir, "import-extract.sqlite").exists())
                } finally {
                    WhoopDatabase.close()
                    app.deleteDatabase(name)
                    app.deleteDatabase(WhoopDatabase.DB_NAME)
                }
            }).get(60, java.util.concurrent.TimeUnit.SECONDS)
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun cancellingCompressedStagingStopsAtCopiedCheckpointAndLeavesLiveDataUntouched() {
        val app = RuntimeEnvironment.getApplication()
        val executor = java.util.concurrent.Executors.newSingleThreadExecutor()
        try {
            executor.submit(Runnable {
                val archive = java.io.File(app.cacheDir, "cancel-stage.noopbak")
                val staged = java.io.File(app.cacheDir, "import-extract.sqlite")
                val settings = java.io.File(app.cacheDir, "import-settings.json")
                try {
                    // A highly compressible synthetic payload: cancellation must precede validation.
                    val body = "SQLite format 3\u0000".toByteArray() + ByteArray(2_000_000) { 42 }
                    java.util.zip.ZipOutputStream(archive.outputStream()).use { out ->
                        out.putNextEntry(java.util.zip.ZipEntry("noop-backup.sqlite"))
                        out.write(body)
                        out.closeEntry()
                    }
                    val original = archive.readBytes()
                    check(original.size < body.size / 100)
                    val live = WhoopDatabase.get(app)
                    val db = live.openHelper.writableDatabase
                    db.execSQL("INSERT INTO hrSample VALUES ('stage-cancel',7,77,0)")
                    var cancelAt: Long? = null
                    val stages = mutableListOf<Pair<Long, Long>>()
                    try {
                        DataBackup.importFrom(app, android.net.Uri.fromFile(archive),
                            checkCancelled = {
                                cancelAt?.let {
                                    assertEquals(it, staged.length())
                                    throw java.util.concurrent.CancellationException()
                                }
                            },
                            progress = { done, total ->
                                stages.add(done to total)
                                if (total == -4L && done > 0L && cancelAt == null) cancelAt = done
                            },
                        )
                        fail("Expected cancellation during staging, before validation")
                    } catch (_: java.util.concurrent.CancellationException) {
                        val checkpoint = checkNotNull(cancelAt)
                        check(checkpoint in 262144L until body.size.toLong())
                        assertEquals(checkpoint to -4L, stages.last())
                        check(stages.none { (_, total) -> total != -1L && total != -4L })
                    }
                    check(!staged.exists() && !settings.exists())
                    check(original.contentEquals(archive.readBytes()))
                    db.query("SELECT bpm FROM hrSample WHERE deviceId = 'stage-cancel'").use {
                        assertEquals(1, it.count)
                        check(it.moveToFirst())
                        assertEquals(77, it.getInt(0))
                    }
                } finally {
                    WhoopDatabase.close()
                    app.deleteDatabase(WhoopDatabase.DB_NAME)
                    archive.delete()
                }
            }).get(60, java.util.concurrent.TimeUnit.SECONDS)
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun interruptedApplyRollsBackOnReopenAndWaitingSyncKeepsItsWrite() {
        val app = RuntimeEnvironment.getApplication()
        val name = "interrupted-merge.sqlite"
        val sync = java.util.concurrent.Executors.newSingleThreadExecutor()
        val started = java.util.concurrent.CountDownLatch(1)
        try {
            database().withDb { source ->
                val staged = source.openHelper.writableDatabase
                staged.execSQL("INSERT INTO hrSample VALUES ('a',1,71,0),('a',2,72,0)")
                Room.databaseBuilder(app, WhoopDatabase::class.java, name)
                    .allowMainThreadQueries().build().withDb { live ->
                        val target = live.openHelper.writableDatabase
                        target.execSQL("INSERT INTO hrSample VALUES ('a',3,73,0)")
                        val plan = BackupMergeRoomWriter.previewObservations(staged, live)
                        var pending: java.util.concurrent.Future<*>? = null
                        try {
                            BackupMergeRoomWriter.previewObservations(staged, live, plan, {}, progress = { n, total ->
                                if (total >= 0L && n == 1L) {
                                    pending = sync.submit(Runnable {
                                        started.countDown()
                                        target.execSQL("INSERT INTO hrSample VALUES ('a',4,74,0)")
                                    })
                                    check(started.await(5, java.util.concurrent.TimeUnit.SECONDS))
                                    throw java.util.concurrent.CancellationException()
                                }
                            })
                            fail("Expected interruption after a provisional insert")
                        } catch (_: java.util.concurrent.CancellationException) {
                            checkNotNull(pending).get(10, java.util.concurrent.TimeUnit.SECONDS)
                        }
                    }
                Room.databaseBuilder(app, WhoopDatabase::class.java, name)
                    .allowMainThreadQueries().build().withDb { reopened ->
                        reopened.openHelper.writableDatabase.query("SELECT bpm FROM hrSample ORDER BY ts").use {
                            assertEquals(2, it.count)
                            check(it.moveToFirst())
                            assertEquals(73, it.getInt(0))
                            check(it.moveToNext())
                            assertEquals(74, it.getInt(0))
                        }
                    }
            }
        } finally {
            sync.shutdownNow()
            app.deleteDatabase(name)
        }
    }
}
