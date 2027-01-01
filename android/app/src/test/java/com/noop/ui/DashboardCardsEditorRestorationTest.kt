package com.noop.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.noop.NoopApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The real dashboard editor retains its unsaved selection/order and commits only on Done. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h900dp")
class DashboardCardsEditorRestorationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun restoresOpenEditorWithEmptyHiddenListThenReorderedDraft() {
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())

        val initial = DashboardCard.canonicalOrder.filterNot { it == DashboardCard.COACH }
        val restoration = StateRestorationTester(compose)
        var saved: List<DashboardCard>? = null
        restoration.setContent {
            var open by rememberSaveable { mutableStateOf(true) }
            if (open) {
                DashboardCardsEditorDialog(
                    initial = initial,
                    onDismiss = { open = false },
                    onSave = { cards -> saved = cards; open = false },
                )
            }
        }

        compose.onNodeWithContentDescription("Show Coach").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Nothing hidden").assertExists()
        compose.onNodeWithContentDescription("Hide Coach").assertExists()
        compose.runOnIdle { assertNull(saved) }

        compose.onNodeWithContentDescription("Move Coach up").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Hide HRV").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithContentDescription("Show HRV").assertExists()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithText("Done").performClick()
        compose.runOnIdle {
            val expected = (initial.dropLast(1) + DashboardCard.COACH + initial.last())
                .filterNot { it == DashboardCard.HRV }
            assertEquals(expected, saved)
        }
    }
}
