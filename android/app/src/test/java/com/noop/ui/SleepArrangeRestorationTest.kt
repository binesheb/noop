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

/** The actual Sleep arrangement dialog restores an unfinished draft without saving preferences. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h900dp")
class SleepArrangeRestorationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun restoresOpenEditorWithEmptyHiddenListThenReorderedDraft() {
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())

        val initial = SleepSection.defaultOrder
        val restoration = StateRestorationTester(compose)
        var saved: Pair<List<SleepSection>, List<SleepSection>>? = null
        restoration.setContent {
            var open by rememberSaveable { mutableStateOf(true) }
            if (open) {
                SleepArrangeSheet(
                    initialOrder = initial,
                    initialHidden = listOf(SleepSection.SLEEP_MARKS),
                    onDismiss = { open = false },
                    onSave = { order, hidden -> saved = order to hidden; open = false },
                )
            }
        }

        compose.onNodeWithContentDescription("Show Sleep marks").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Nothing hidden").assertExists()
        compose.onNodeWithContentDescription("Hide Sleep marks").assertExists()
        compose.runOnIdle { assertNull(saved) }

        compose.onNodeWithContentDescription("Move Sleep marks up").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Hide Stages").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithContentDescription("Show Stages").assertExists()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithText("Done").performClick()
        compose.runOnIdle {
            val expected = initial.toMutableList().apply {
                remove(SleepSection.SLEEP_MARKS)
                add(size - 1, SleepSection.SLEEP_MARKS)
                remove(SleepSection.STAGES)
                add(SleepSection.STAGES)
            }
            assertEquals(expected to listOf(SleepSection.STAGES), saved)
        }
    }
}
