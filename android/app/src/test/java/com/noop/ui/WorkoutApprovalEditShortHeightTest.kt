package com.noop.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Exercise the actual edit fields inside a height smaller than the form's content. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h360dp")
class WorkoutApprovalEditShortHeightTest {
    @get:Rule val compose = createComposeRule()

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
