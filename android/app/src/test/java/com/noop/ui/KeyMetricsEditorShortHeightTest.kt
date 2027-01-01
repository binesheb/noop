package com.noop.ui

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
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

/** The full Key Metrics editor keeps its actions visible when both trend controls are present. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-w420dp-h520dp")
class KeyMetricsEditorShortHeightTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun footerRemainsReachableWhileListScrollsOnShortScreen() {
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())

        var saved: Triple<List<KeyMetric>, Boolean, Int>? = null
        compose.setContent {
            KeyMetricsEditorDialog(
                initial = KeyMetric.defaultOrder,
                initialDetailed = true,
                initialWindowDays = 30,
                onDismiss = {},
                onSave = { cards, detailed, window -> saved = Triple(cards, detailed, window) },
            )
        }

        compose.onNodeWithText("Reset").assertIsDisplayed()
        compose.onNodeWithText("Done").assertIsDisplayed()
        compose.onNodeWithContentDescription("Show Skin Temp").performScrollTo().performClick()
        compose.onNodeWithText("Reset").assertIsDisplayed()
        compose.onNodeWithText("Done").assertIsDisplayed()
        compose.runOnIdle { assertNull(saved) }

        compose.onNodeWithText("Done").performClick()
        compose.runOnIdle {
            assertEquals(Triple(KeyMetric.defaultOrder + KeyMetric.SKIN_TEMP, true, 30), saved)
        }
    }
}
