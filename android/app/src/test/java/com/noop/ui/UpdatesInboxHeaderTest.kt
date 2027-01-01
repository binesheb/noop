package com.noop.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "de")
class UpdatesInboxHeaderTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun localizedSummaryFollowsActualInboxState() {
        var hasItems by mutableStateOf(false)
        var unread by mutableStateOf(0)
        compose.setContent { UpdatesInboxHeader(hasItems, unread) }
        compose.onNodeWithText("POSTEINGANG").assertExists()
        compose.onNodeWithText("Neues in der App und deinen Daten").assertExists()
        compose.runOnIdle { hasItems = true; unread = 2 }
        compose.onNodeWithText("Ungelesen: 2").assertExists()
        compose.onNodeWithText("Neues in der App und deinen Daten").assertDoesNotExist()
        compose.runOnIdle { unread = 0 }
        compose.onNodeWithText("Alles gelesen").assertExists()
        compose.onNodeWithText("Ungelesen: 2").assertDoesNotExist()
        compose.runOnIdle { hasItems = false }
        compose.onNodeWithText("Neues in der App und deinen Daten").assertExists()
    }
    @Test
    fun localizedUnreadRowDescriptionChangesWhenRead() {
        var item by mutableStateOf(UpdateItem(kind = UpdateKind.STRAP_ALERT,
            title = "Test", message = "Details", date = 1_700_000_000_000L))
        var tapped = 0
        compose.setContent {
            UpdateRow(item, onTap = { tapped++; item = item.copy(read = true) }, onRestore = {})
        }
        compose.onNodeWithContentDescription("Ungelesen. Test. Details").performClick()
        compose.onNodeWithContentDescription("Ungelesen. Test. Details").assertDoesNotExist()
        compose.onNodeWithContentDescription("Test. Details").assertExists()
        compose.runOnIdle { org.junit.Assert.assertEquals(1, tapped) }
    }
}
