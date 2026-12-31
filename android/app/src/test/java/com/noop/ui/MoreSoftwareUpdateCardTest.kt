package com.noop.ui

import android.app.Application
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "en-rUS-w360dp-h800dp")
class MoreSoftwareUpdateCardTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun narrowLayoutShowsVersionAndInvokesManualCheck() {
        var checks = 0
        compose.setContent {
            NoopTheme {
                MoreSoftwareUpdateCard("12.1.34-staging", true) { checks++ }
            }
        }
        compose.onNodeWithText("NOOP 12.1.34-staging").assertExists()
        compose.onNodeWithText("Check for updates").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, checks) }
    }

    @Test
    @Config(qualifiers = "en-rUS-w840dp-h800dp")
    fun expandedLayoutShowsVersionAndDisabledActionWithoutController() {
        var checks = 0
        compose.setContent {
            NoopTheme {
                MoreSoftwareUpdateCard("12.1.34-staging", false) { checks++ }
            }
        }
        compose.onNodeWithText("NOOP 12.1.34-staging").assertExists()
        compose.onNodeWithText("Check for updates").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(0, checks) }
    }
}
