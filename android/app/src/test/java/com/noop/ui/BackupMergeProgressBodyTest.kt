package com.noop.ui

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Exercise the same details used by both backup entry points at a constrained height. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h360dp")
class BackupMergeProgressBodyTest {
    @get:Rule val compose = createComposeRule()

    @Test fun measuredDetailsRemainReachableInConstrainedBody() {
        val message = "Checking backup records.\nReading available records.\n" +
            "Checking saved records.\nProcessing current stage.\nStill working."
        val elapsed = "Elapsed: 00:27"
        val estimate = "Approximately 01:05 remaining"
        compose.setContent {
            Box(Modifier.height(100.dp)) {
                BackupMergeProgressBody(message, elapsed, estimate, inProgress = true, stageFraction = 0.25f)
            }
        }
        compose.onNode(hasScrollAction() and hasAnyDescendant(hasText(estimate))).assertExists()
        compose.onNodeWithText(elapsed).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(estimate).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(message).performScrollTo().assertExists()
    }

    @Test fun olderSnapshotRemainsReachableAndSelectsExactUri() {
        val snapshots = (1..12).map { i ->
            BackupSync.SnapshotDoc("backup-$i.noopbak", Uri.parse("content://synthetic/backup/$i"), 0L)
        }
        val selections = mutableListOf<Pair<String, Uri>>()
        compose.setContent {
            Box(Modifier.height(100.dp)) {
                BackupSnapshotPickerBody(snapshots) { label, uri -> selections.add(label to uri) }
            }
        }
        compose.onNode(hasScrollAction() and hasAnyDescendant(hasText("backup-12.noopbak"))).assertExists()
        compose.onNodeWithText("backup-12.noopbak").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(listOf(snapshots.last().name to snapshots.last().uri), selections)
        }
    }
}
