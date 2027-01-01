package com.noop.ui

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.noop.NoopApplication
import com.noop.analytics.AutoWorkoutDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h360dp")
class WorkoutApprovalEditShortHeightTest {
    @get:Rule val compose = createComposeRule()

    @Test fun scrollableDetailsKeepApprovalActionsReachable() {
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())

        val start = 1_700_000_013L
        val end = start + 1_813L
        val entry = WorkoutApproval(
            "synthetic", AutoWorkoutDetector.DetectedWorkout(start, end, 140, 160, 30),
        )
        var approved: Triple<String, Long, Long>? = null
        val errorText = "Could not complete the action. Check the details and try again."
        compose.setContent {
            EditApproval(entry, busy = false, error = true, dismiss = {}) { sport, s, e ->
                approved = Triple(sport, s, e)
            }
        }

        compose.onNode(hasScrollAction() and hasAnyDescendant(hasText(errorText))).assertExists()
        compose.onNodeWithText("End (YYYY-MM-DD HH:MM)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(errorText).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Approve").assertIsDisplayed()
        compose.onNodeWithText("Cancel").assertIsDisplayed()
        compose.runOnIdle { assertNull(approved) }

        compose.onNodeWithText("Approve").performClick()
        compose.runOnIdle {
            assertEquals(Triple(GENERIC_APPROVAL_SPORT, start, end), approved)
        }
    }
}
