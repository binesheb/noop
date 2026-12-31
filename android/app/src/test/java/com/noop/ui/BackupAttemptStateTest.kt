package com.noop.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import com.noop.data.BackupMergeRecords
import com.noop.data.BackupMergeRoomWriter
import com.noop.data.DataBackup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class BackupAttemptStateTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun retriesAndApprovedMergesGetFreshStateBeforeEffectsRun() {
        var uri by mutableStateOf(Uri.parse("content://test/backup"))
        var oversize by mutableStateOf(false)
        var approval by mutableStateOf<DataBackup.ImportResult.MergePreview?>(null)
        lateinit var current: BackupAttemptState
        lateinit var preview: BackupAttemptState
        lateinit var retry: BackupAttemptState
        lateinit var apply: BackupAttemptState
        val consent = DataBackup.ImportResult.MergePreview(
            "synthetic-digest",
            BackupMergeRoomWriter.Preview(BackupMergeRecords.Counts(1, 0, 0), 0L),
        )
        fun assertFresh(state: BackupAttemptState) {
            assertNull(state.result.value)
            assertEquals(BackupRecordProgress(), state.progress.value)
            assertNull(state.progress.value.remainingSeconds(4000L))
            assertNull(state.progress.value.recordFraction())
            assertNull(state.startedMs.value)
            assertNull(state.fingerprint.value)
            assertFalse(state.cancel.get())
            assertFalse(state.stopping.value)
        }
        compose.setContent {
            val state = rememberBackupAttemptState(uri, oversize, approval)
            SideEffect { current = state }
        }
        compose.runOnIdle {
            preview = current
            assertFresh(preview)
            preview.progress.value = BackupRecordProgress().observe(0, 40000, 1000)
                .observe(10000, 40000, 4000)
            preview.result.value = DataBackup.ImportResult.TooLarge("synthetic limit", 1L)
            preview.startedMs.value = 1000L
            preview.cancel.set(true)
            preview.stopping.value = true
            oversize = true
        }
        compose.runOnIdle {
            retry = current
            assertNotSame(preview, retry)
            assertFresh(retry)
            // A late callback captures the prior attempt, not this one.
            preview.progress.value = preview.progress.value.observe(20000, 40000, 5000)
            assertFresh(retry)
            retry.fingerprint.value = BackupRecordProgress(done = 256L, total = 1024L)
            retry.result.value = consent
            retry.progress.value = BackupRecordProgress().observe(40000, 40000, 5000)
            approval = consent
        }
        compose.runOnIdle {
            apply = current
            assertNotSame(retry, apply)
            assertFresh(apply)
            retry.progress.value = BackupRecordProgress().observe(1234, -4L, 6000)
            assertFresh(apply)
            apply.progress.value = BackupRecordProgress().observe(123, -4L, 6000)
            uri = Uri.parse("content://test/another-backup")
        }
        compose.runOnIdle {
            assertNotSame(apply, current)
            assertFresh(current)
        }
    }
}
