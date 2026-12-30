package com.noop.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import java.io.File
import org.junit.Test

/**
 * The oversize restore override (#1807).
 *
 * The cap itself cannot be exercised end-to-end here — proving it needs a >2 GiB fixture — so what is
 * pinned is the decision that governs it, plus the shape of the result the UI keys on. The behaviour
 * these guard is not cosmetic: NOOP wrote archives it then refused to read, and the refusal arrived at
 * the one moment the original was already gone.
 */
class BackupOversizeOverrideTest {
    @get:Rule val tmp = TemporaryFolder()

    /** Default enforces the guard; the override lifts it entirely, for a file the user chose. */
    @Test
    fun `the cap is enforced by default and lifted only on request`() {
        assertEquals(DataBackup.MAX_BACKUP_SQLITE_BYTES, DataBackup.sqliteCap(false))
        assertEquals(Long.MAX_VALUE, DataBackup.sqliteCap(true))
    }

    /** 2 GiB exactly. Pinned because it is `2^31`, so moving it may not be free. */
    @Test
    fun `the ceiling is two gibibytes`() {
        assertEquals(2_147_483_648L, DataBackup.MAX_BACKUP_SQLITE_BYTES)
    }

    /**
     * `TooLarge` is a separate result from `Failed` so the caller can offer a way through rather than
     * ending on a message the user can do nothing about, and it carries the limit so the caller never
     * has to restate the number.
     */
    @Test
    fun `a size refusal is its own result and carries the limit`() {
        val r: DataBackup.ImportResult =
            DataBackup.ImportResult.TooLarge("too large", DataBackup.MAX_BACKUP_SQLITE_BYTES)
        assertTrue("must not be indistinguishable from a generic failure",
            r !is DataBackup.ImportResult.Failed)
        assertEquals(DataBackup.MAX_BACKUP_SQLITE_BYTES, (r as DataBackup.ImportResult.TooLarge).limitBytes)
    }

    /**
     * The export-side decision, at its boundary. The earlier version of this test built an
     * `ExportOutcome` with the comparison already evaluated and then asserted that boolean back — it
     * proved its own arithmetic and nothing about the code. This calls the decision itself.
     *
     * Strictly greater is the correct boundary: a database exactly at the cap still restores, because
     * `copyBounded` refuses only when a write would take it OVER.
     */
    @Test
    fun `only a database past the ceiling is flagged`() {
        val cap = DataBackup.MAX_BACKUP_SQLITE_BYTES
        assertTrue("one byte over must be flagged", DataBackup.overRestoreCeiling(cap + 1))
        assertTrue("exactly at the cap still restores", !DataBackup.overRestoreCeiling(cap))
        assertTrue("well under must not be flagged", !DataBackup.overRestoreCeiling(cap - 1))
        assertTrue("an empty database is not oversize", !DataBackup.overRestoreCeiling(0L))
    }

    @Test
    fun `space budget leaves room for the staged copy replacement rollback and reserve`() {
        val reserve = DataBackup.RESTORE_FREE_SPACE_RESERVE
        val db = 1000L
        val wal = 500L
        assertEquals(2000L, DataBackup.restoreStagingBudget(reserve + db + wal + 4000L, db, wal))
        assertEquals(0L, DataBackup.restoreStagingBudget(reserve + db + wal - 1L, db, wal))
        assertEquals(0L, DataBackup.restoreStagingBudget(0L, Long.MAX_VALUE, Long.MAX_VALUE))
        assertTrue(DataBackup.hasRestoreCopySpace(reserve + db + wal + 2000L, 2000L, db, wal))
        assertFalse(DataBackup.hasRestoreCopySpace(reserve + db + wal + 1999L, 2000L, db, wal))
    }

    private fun fakeSqlite(): File = tmp.newFile().apply {
        writeBytes("SQLite format 3\u0000".toByteArray() + ByteArray(1024) { 42 })
    }

    @Test
    fun `compressed and raw staging report actual database output monotonically`() {
        val db = tmp.newFile("progress.sqlite").apply {
            writeBytes("SQLite format 3\u0000".toByteArray() + ByteArray(800_123) { 42 })
        }
        val archive = tmp.newFile("progress.noopbak")
        DataBackup.writeBackupZip(db, archive, """{"profile.age":30}""")
        assertTrue(archive.length() < db.length() / 10)
        for (source in listOf(db, archive)) {
            val dest = File(tmp.root, "output.sqlite")
            val settings = File(tmp.root, "output.json")
            val copied = mutableListOf<Long>()
            assertEquals(DataBackup.StageResult.OK, DataBackup.stageBackupSqlite(
                source.inputStream(), DataBackup.peekHeader(source), dest, settings,
                storageBudgetBytes = db.length(), databaseCopied = { bytes ->
                    assertEquals(bytes, dest.length())
                    copied.add(bytes)
                },
            ))
            assertEquals(0L, copied.first())
            assertEquals(dest.length(), copied.last())
            assertEquals(db.length(), copied.last())
            assertTrue(copied.size >= 4)
            assertTrue(copied.zipWithNext().all { (old, new) -> old < new })
            assertTrue(db.readBytes().contentEquals(dest.readBytes()))
        }
        val rejected = File(tmp.root, "rejected.sqlite")
        val copied = mutableListOf<Long>()
        assertEquals(DataBackup.StageResult.INSUFFICIENT_SPACE, DataBackup.stageBackupSqlite(
            archive.inputStream(), DataBackup.peekHeader(archive), rejected,
            storageBudgetBytes = 300_000L, databaseCopied = { copied.add(it) },
        ))
        assertFalse(rejected.exists())
        assertTrue(copied.size >= 2)
        assertTrue(copied.all { it <= 300_000L })
        assertTrue(archive.exists())
    }

    @Test
    fun `confirmed ZIP retry still honors storage budget and can retry with space`() {
        val db = fakeSqlite()
        val backup = tmp.newFile("large.noopbak")
        DataBackup.writeBackupZip(db, backup, """{"profile.age":30}""")
        val original = backup.readBytes()
        val dest = File(tmp.root, "staged.sqlite")
        val settings = File(tmp.root, "settings.json")

        assertEquals(DataBackup.StageResult.INSUFFICIENT_SPACE, DataBackup.stageBackupSqlite(
            backup.inputStream(), DataBackup.peekHeader(backup), dest, settings,
            allowOversize = true, storageBudgetBytes = db.length() - 1L,
        ))
        assertFalse(dest.exists())
        assertFalse(settings.exists())
        assertEquals(original.toList(), backup.readBytes().toList())

        assertEquals(DataBackup.StageResult.OK, DataBackup.stageBackupSqlite(
            backup.inputStream(), DataBackup.peekHeader(backup), dest, settings,
            allowOversize = true, storageBudgetBytes = db.length(),
        ))
        assertEquals(db.readBytes().toList(), dest.readBytes().toList())
        assertTrue(settings.exists())
    }

    @Test
    fun `legacy raw SQLite cannot bypass the storage budget with explicit consent`() {
        val backup = fakeSqlite()
        val dest = File(tmp.root, "raw-stage.sqlite")
        assertEquals(DataBackup.StageResult.INSUFFICIENT_SPACE, DataBackup.stageBackupSqlite(
            backup.inputStream(), DataBackup.peekHeader(backup), dest,
            allowOversize = true, storageBudgetBytes = backup.length() - 1L,
        ))
        assertFalse(dest.exists())
        assertTrue(backup.exists())
        assertEquals(DataBackup.StageResult.OK, DataBackup.stageBackupSqlite(
            backup.inputStream(), DataBackup.peekHeader(backup), dest,
            storageBudgetBytes = backup.length(),
        ))
        assertEquals(backup.readBytes().toList(), dest.readBytes().toList())
    }

    @Test
    fun `oversized settings are a distinct refusal even when DB size override is enabled`() {
        val db = fakeSqlite()
        val backup = tmp.newFile("oversized-settings.noopbak")
        DataBackup.writeBackupZip(db, backup, "x".repeat(1_048_577))
        val dest = File(tmp.root, "settings-db.sqlite")
        val settings = File(tmp.root, "large-settings.json")
        assertEquals(DataBackup.StageResult.SETTINGS_TOO_LARGE, DataBackup.stageBackupSqlite(
            backup.inputStream(), DataBackup.peekHeader(backup), dest, settings,
            allowOversize = true, storageBudgetBytes = db.length(),
        ))
        assertFalse(dest.exists())
        assertFalse(settings.exists())
        assertTrue(backup.exists())
    }
}
