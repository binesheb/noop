package com.noop.ui

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS")
class TodayLiveHrReadoutTest {
    @get:Rule val compose = createComposeRule()

    @Test fun readoutShowsFreshBpmAndNeverReplacesStoredHistory() {
        var today by mutableStateOf(true)
        var bpm by mutableStateOf<Int?>(null)
        compose.setContent {
            Column {
                Text("67 bpm")
                TodayLiveHrReadout(today) {
                    check(today) { "Past days must not collect live readings" }
                    bpm
                }
            }
        }
        compose.onNodeWithText("67 bpm").assertExists()
        compose.onNodeWithText("Live HR", useUnmergedTree = true).assertDoesNotExist()
        compose.runOnIdle { bpm = 75 }
        compose.onNodeWithText("Live HR", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("WHOOP", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("75 bpm", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("67 bpm").assertExists()
        compose.runOnIdle { bpm = 83 }
        compose.onNodeWithText("75 bpm", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("83 bpm", useUnmergedTree = true).assertExists()
        compose.runOnIdle { bpm = null }
        compose.onNodeWithText("Live HR", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("83 bpm", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("67 bpm").assertExists()
        compose.runOnIdle { bpm = 91; today = false }
        compose.onNodeWithText("91 bpm", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("67 bpm").assertExists()
        compose.runOnIdle { today = true }
        compose.onNodeWithText("91 bpm", useUnmergedTree = true).assertExists()
    }
}
