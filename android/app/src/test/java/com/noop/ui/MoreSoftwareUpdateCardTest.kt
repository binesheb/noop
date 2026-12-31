package com.noop.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import com.noop.NoopApplication
import com.noop.update.UpdateController
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

// Separate sandbox from the SDK 34 Compose backup-state test; exercise both states
// in one composition to avoid rebuilding the host activity and its idling resources.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class MoreSoftwareUpdateCardTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun showsVersionAndInvokesManualCheckOnlyWhenEnabled() {
        // Attach the real localized-resource context without starting production workers.
        val app = NoopApplication()
        NoopApplication::class.java.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
            .invoke(app, RuntimeEnvironment.getApplication())
        val connectivity = app.getSystemService(ConnectivityManager::class.java)!!
        shadowOf(connectivity).setDefaultNetworkActive(false)
        assertNull(connectivity.activeNetwork)
        val controller = UpdateController(app)
        var checks = 0
        var enabled by mutableStateOf(true)
        var query by mutableStateOf("")
        compose.setContent {
            Column {
                MoreSoftwareUpdateCard("12.1.34-staging", enabled) {
                    checks++
                    controller.manual()
                }
                MoreFeatureSearchField(query) { query = it }
            }
        }
        compose.onNodeWithText("NOOP 12.1.34-staging").assertExists()
        compose.onNodeWithText("Check for updates").assertIsEnabled().performClick()
        compose.runOnIdle {
            assertEquals(1, checks)
            assertEquals(UpdateController.State.Offline, controller.state)
            enabled = false
        }
        compose.onNodeWithText("Check for updates").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(1, checks) }

        compose.onNodeWithText("Search features").assertExists()
        compose.onNode(hasSetTextAction()).performSemanticsAction(SemanticsActions.SetText) {
            it(AnnotatedString("devices"))
        }
        compose.runOnIdle { assertEquals("devices", query) }
        compose.onNodeWithContentDescription("Clear search").performClick()
        compose.runOnIdle {
            assertEquals("", query)
            assertEquals(1, checks)
        }
    }
}
