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

/** The real editor's in-progress changes survive saved-instance-state restoration, not a preference write. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h900dp")
class KeyMetricsEditorRestorationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun restoresOpenEditorTileOrderEmptyHiddenAndTrendPreferences() {
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())

        val restoration = StateRestorationTester(compose)
        var saved: Triple<List<KeyMetric>, Boolean, Int>? = null
        restoration.setContent {
            var open by rememberSaveable { mutableStateOf(true) }
            if (open) {
                KeyMetricsEditorDialog(
                    initial = KeyMetric.defaultOrder,
                    initialDetailed = false,
                    initialWindowDays = 14,
                    onDismiss = { open = false },
                    onSave = { metrics, detailed, window -> saved = Triple(metrics, detailed, window); open = false },
                )
            }
        }

        compose.onNodeWithContentDescription("Show Skin Temp").performScrollTo().performClick()
        compose.onNodeWithText("Trends").performClick()
        compose.onNodeWithText("1 month").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Nothing hidden").assertExists()
        compose.onNodeWithContentDescription("Hide Skin Temp").assertExists()
        compose.onNodeWithText("1 month").assertExists()
        compose.runOnIdle { assertNull(saved) }

        compose.onNodeWithContentDescription("Move Skin Temp up").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Hide HRV").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithContentDescription("Show HRV").assertExists()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithText("Done").performClick()
        compose.runOnIdle {
            val expected = (KeyMetric.defaultOrder.dropLast(1) + KeyMetric.SKIN_TEMP + KeyMetric.CALORIES)
                .filterNot { it == KeyMetric.HRV }
            assertEquals(Triple(expected, true, 30), saved)
        }
    }
}
