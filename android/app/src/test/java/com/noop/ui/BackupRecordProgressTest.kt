package com.noop.ui

import com.noop.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRecordProgressTest {
    @Test fun previewAndApprovedMergeHaveDistinctRecordStageLabels() {
        assertEquals(R.string.merge_rows_preview, backupRecordMessageId(false, false))
        assertEquals(R.string.merge_rows_preview_finalizing, backupRecordMessageId(false, true))
        assertEquals(R.string.merge_rows, backupRecordMessageId(true, false))
        assertEquals(R.string.merge_rows_finalizing, backupRecordMessageId(true, true))
    }

    @Test fun elapsedUsesOnlyValidMonotonicAttemptTime() {
        assertNull(backupElapsedSeconds(null, 1000L))
        assertNull(backupElapsedSeconds(-1L, 1000L))
        assertNull(backupElapsedSeconds(2000L, 1000L))
        assertEquals(0L, backupElapsedSeconds(1000L, 1999L))
        assertEquals(1L, backupElapsedSeconds(1000L, 2000L))
        assertEquals(61L, backupElapsedSeconds(1000L, 62000L))
        assertEquals(0L, backupElapsedSeconds(62000L, 62000L))
    }

    @Test fun completedRecordStageStaysIndeterminateUntilResult() {
        val first = BackupRecordProgress().observe(0, 40000, 1000)
        assertEquals(0f, first.recordFraction()!!, 0f)
        assertFalse(first.recordsProcessed)
        val halfway = first.observe(20000, 40000, 4000)
        assertEquals(0.5f, halfway.recordFraction()!!, 0f)
        assertFalse(halfway.recordsProcessed)
        val end = halfway.observe(40000, 40000, 5000)
        assertTrue(end.recordsProcessed)
        assertNull(end.recordFraction())
        assertNull(end.remainingSeconds(5000))
        val empty = BackupRecordProgress().observe(0, 0, 1000)
        assertTrue(empty.recordsProcessed)
        assertNull(empty.recordFraction())
        val unknown = BackupRecordProgress().observe(1024, -1, 1000)
        assertFalse(unknown.recordsProcessed)
        assertNull(unknown.recordFraction())
        val over = first.observe(40001, 40000, 5000)
        assertFalse(over.recordsProcessed)
        assertNull(over.recordFraction())
        val almost = BackupRecordProgress().observe(Long.MAX_VALUE - 1, Long.MAX_VALUE, 1000)
        assertTrue(almost.recordFraction()!! < 1f)
    }

    @Test fun measuredRowRateIsRoundedAndStageScoped() {
        val start = BackupRecordProgress().observe(0, 40000, 1000)
        assertNull(start.observe(512, 40000, 1500).remainingSeconds(1500))
        val sample = start.observe(1000, 40000, 4000)
        assertEquals(120L, sample.remainingSeconds(4000))
        assertEquals(55L, sample.observe(4000, 40000, 7000).remainingSeconds(7000))
    }

    @Test fun measuredFingerprintEstimateIsStageScopedAndNeverFallsBackToPriorRecords() {
        val records = BackupRecordProgress().observe(0, 40000, 1000).observe(10000, 40000, 4000)
        assertEquals(R.string.merge_rows_eta to 10L, backupProgressEstimate(records, null, 4000, true))
        val start = BackupRecordProgress().observe(0, 4_000_000, 1000)
        val warmup = start.observe(250_000, 4_000_000, 1500)
        assertNull(backupProgressEstimate(records, warmup, 1500, true))
        val hashed = warmup.observe(1_000_000, 4_000_000, 4000)
        assertEquals(R.string.merge_fingerprint_eta to 10L, backupProgressEstimate(records, hashed, 4000, true))
        assertNull(backupProgressEstimate(records, hashed, 9000, true))
        assertNull(backupProgressEstimate(records, hashed, 4000, false))
        assertNull(backupProgressEstimate(records, hashed.observe(4_000_000, 4_000_000, 5000), 5000, true))
        assertNull(backupProgressEstimate(records, hashed.observe(4_000_001, 4_000_000, 5000), 5000, true))
        assertNull(backupProgressEstimate(records, hashed.observe(0, 4_000_000, 5000), 5000, true))
        assertNull(backupProgressEstimate(records, null, 9000, true))
        assertNull(backupProgressEstimate(BackupRecordProgress().observe(0, -2L, 5000), null, 5000, true))
    }

    @Test fun duplicateCallbacksCannotRenewStalledEstimate() {
        val sample = BackupRecordProgress().observe(0, 10000, 1000).observe(2000, 10000, 4000)
        assertEquals(15L, sample.remainingSeconds(8999))
        assertNull(sample.remainingSeconds(9000))
        val duplicate = sample.observe(2000, 10000, 8000)
        assertNull(duplicate.remainingSeconds(9000))
        assertNull(sample.observe(3000, 10000, 9000).remainingSeconds(9000))
    }

    @Test fun unknownAndCompletedStagesHaveNoEta() {
        for (total in listOf(-3L, -2L, -1L, 0L)) {
            assertNull(BackupRecordProgress().observe(1024, total, 1000).remainingSeconds(4500))
        }
        val sample = BackupRecordProgress().observe(0, 1000, 1000).observe(500, 1000, 4000)
        assertNull(sample.observe(1000, 1000, 5000).remainingSeconds(5000))
        assertNull(sample.observe(1100, 1000, 5000).remainingSeconds(5000))
    }

    @Test fun retryOrDifferentTotalResetsRate() {
        val sample = BackupRecordProgress().observe(0, 10000, 1000).observe(1000, 10000, 4000)
        assertNull(sample.observe(0, 10000, 5000).remainingSeconds(5000))
        assertNull(sample.observe(2000, 20000, 5000).remainingSeconds(5000))
        assertNull(sample.observe(2000, 10000, 3000).remainingSeconds(3000))
        assertNull(sample.remainingSeconds(3999))
    }

    @Test fun implausiblyLongEstimateIsHiddenAndNearEndIsNotZero() {
        val slow = BackupRecordProgress().observe(0, Long.MAX_VALUE, 1000)
            .observe(1, Long.MAX_VALUE, 4000)
        assertNull(slow.remainingSeconds(4000))
        val almostDone = BackupRecordProgress().observe(0, 10000, 1000)
            .observe(9999, 10000, 4000)
        assertEquals(5L, almostDone.remainingSeconds(4000))
    }
}
