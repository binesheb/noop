package com.noop.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS")
class SyncStatusChipClockTest {
    @get:Rule val compose = createComposeRule()

    @Test fun chipAgesWithoutNewWearableDataAndResetsOnRealSync() {
        val now = 1_700_000_000L
        val clock = MutableStateFlow(now)
        var lastSyncAt by mutableStateOf<Long?>(now - 45L)
        var backfilling by mutableStateOf(false)
        var taps = 0
        compose.setContent {
            SyncStatusChip(backfilling, 3, lastSyncAt, false, onRescan = { taps++ }, clock = clock)
        }
        compose.onNodeWithText("<1m").assertExists()
        compose.runOnIdle { clock.value = now + 30L }
        compose.onNodeWithText("1m").assertExists()
        compose.onNodeWithContentDescription("Strap history synced 1m ago").performClick()
        compose.runOnIdle {
            assertEquals(1, taps)
            backfilling = true
        }
        compose.onNodeWithText("3").assertExists()
        compose.onNodeWithText("1m").assertDoesNotExist()
        compose.runOnIdle {
            lastSyncAt = now + 30L
            backfilling = false
        }
        compose.onNodeWithText("<1m").assertExists()
        compose.onNodeWithContentDescription("Strap history synced <1m ago").assertExists()
    }
}
