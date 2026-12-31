package com.noop.ui

import android.app.Application
import android.content.Context
import com.noop.NoopApplication
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Exercise the actual Key Metrics editor: an opt-in tile must never disappear after reset. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w411dp-h891dp")
class KeyMetricsEditorOptionsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun skinTempCanBeSelectedFromDefaultsAndAfterReset() {
        // Attach the real localized resource context without starting production workers.
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())
        var saved: List<KeyMetric>? = null
        compose.setContent {
            KeyMetricsEditorDialog(
                initial = KeyMetric.defaultOrder,
                onDismiss = {},
                onSave = { metrics, _, _ -> saved = metrics },
            )
        }

        compose.onNodeWithContentDescription("Show Skin Temp").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Hide Skin Temp").assertExists()
        compose.onNodeWithText("Reset").performClick()
        compose.onNodeWithContentDescription("Show Skin Temp").assertExists()
        compose.runOnIdle { assertNull(saved) }

        compose.onNodeWithContentDescription("Show Skin Temp").performScrollTo().performClick()
        compose.onNodeWithText("Done").performClick()
        compose.runOnIdle {
            assertEquals(KeyMetric.defaultOrder + KeyMetric.SKIN_TEMP, saved)
        }
    }

    @Test
    fun hiddenOptionsAreExactComplementAndDefaultStillExcludesSkinTemperature() {
        assertEquals(listOf(KeyMetric.SKIN_TEMP), KeyMetric.hiddenOptions(KeyMetric.defaultOrder))
        val shown = listOf(KeyMetric.SKIN_TEMP, KeyMetric.HRV)
        assertEquals(KeyMetric.entries.filterNot { it in shown }, KeyMetric.hiddenOptions(shown))
        assertEquals(emptyList<KeyMetric>(), KeyMetric.hiddenOptions(KeyMetric.entries))
        assertEquals(KeyMetric.defaultOrder, KeyMetricPrefs.decodeEnabled(""))
    }
}
