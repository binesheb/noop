package com.noop.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

// Separate sandbox from the SDK 34 Compose backup-state test; exercise both states
// in one composition to avoid rebuilding the host activity and its idling resources.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class MoreSoftwareUpdateCardTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun showsVersionAndInvokesManualCheckOnlyWhenEnabled() {
        var checks = 0
        var enabled by mutableStateOf(true)
        compose.setContent {
            MoreSoftwareUpdateCard("12.1.34-staging", enabled) { checks++ }
        }
        compose.onNodeWithText("NOOP 12.1.34-staging").assertExists()
        compose.onNodeWithText("Check for updates").assertIsEnabled().performClick()
        compose.runOnIdle {
            assertEquals(1, checks)
            enabled = false
        }
        compose.onNodeWithText("Check for updates").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(1, checks) }
    }
}
