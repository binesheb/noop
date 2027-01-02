package com.noop.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.performClick
import com.noop.R
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Exercise the actual edit fields inside a height smaller than the form's content. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h360dp")
class WorkoutApprovalEditShortHeightTest {
    @get:Rule val compose = createComposeRule()

    @Test fun secondaryActionsWrapAndRetainTheirDistinctCallbacks() {
        val enabled = mutableStateOf(true)
        val app = RuntimeEnvironment.getApplication()
        val reject = app.getString(R.string.workout_approval_reject)
        val later = app.getString(R.string.workout_approval_later)
        val decisions = mutableListOf<String>()
        compose.setContent {
            Box(Modifier.width(100.dp)) {
                WorkoutApprovalSecondaryActions(enabled.value,
                    onReject = { decisions.add("reject") }, onLater = { decisions.add("later") })
            }
        }
        val rejectNode = compose.onNodeWithText(reject).assertIsDisplayed()
        val laterNode = compose.onNodeWithText(later).assertIsDisplayed()
        assertTrue(laterNode.fetchSemanticsNode().boundsInRoot.top > rejectNode.fetchSemanticsNode().boundsInRoot.top)
        laterNode.performClick()
        rejectNode.performClick()
        compose.runOnIdle {
            assertEquals(listOf("later", "reject"), decisions)
            enabled.value = false
        }
        rejectNode.assertIsNotEnabled()
        laterNode.assertIsNotEnabled()
    }

    @Test fun scrollableDetailsPreserveDraftWhileErrorAndAllFieldsRemainReachable() {
        val sport = mutableStateOf("Cycling")
        val start = mutableStateOf("2026-12-30 14:00")
        val end = mutableStateOf("2026-12-30 14:30")
        val errorText = "Could not complete the action. Check the details and try again."
        compose.setContent {
            Box(Modifier.height(170.dp)) {
                WorkoutApprovalEditFields(
                    sport.value, { sport.value = it },
                    start.value, { start.value = it },
                    end.value, { end.value = it }, showError = true,
                )
            }
        }

        compose.onNode(hasScrollAction() and hasAnyDescendant(hasText(errorText))).assertExists()
        compose.onNodeWithText("End (YYYY-MM-DD HH:MM)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(errorText).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Start (YYYY-MM-DD HH:MM)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Workout type").performScrollTo().assertIsDisplayed()
        compose.runOnIdle {
            assertEquals("Cycling", sport.value)
            assertEquals("2026-12-30 14:00", start.value)
            assertEquals("2026-12-30 14:30", end.value)
        }
    }
}
