package com.noop.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupRecordProgressTest {
    @Test fun measuredRowRateIsRoundedAndStageScoped() {
        val start = BackupRecordProgress().observe(0, 40000, 1000)
        assertNull(start.observe(512, 40000, 1500).remainingSeconds(1500))
        val sample = start.observe(1000, 40000, 4000)
        assertEquals(120L, sample.remainingSeconds(4000))
        assertEquals(55L, sample.observe(4000, 40000, 7000).remainingSeconds(7000))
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
