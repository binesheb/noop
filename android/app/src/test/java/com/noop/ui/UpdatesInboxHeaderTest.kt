package com.noop.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import com.noop.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.robolectric.RuntimeEnvironment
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
    @Config(qualifiers = "en-rUS-w420dp-h360dp")
    fun narrowInboxActionsWrapAndKeepDistinctEnabledStates() {
        var hasItems by mutableStateOf(true)
        var unread by mutableStateOf(2)
        val app = RuntimeEnvironment.getApplication()
        val clear = app.getString(R.string.l10n_updates_inbox_screen_clear_all_c043160a)
        val mark = app.getString(R.string.l10n_updates_inbox_screen_mark_all_read_8958e22c)
        val actions = mutableListOf<String>()
        compose.setContent {
            // Keep below the combined minimum button widths even with Robolectric fonts.
            Box(Modifier.width(100.dp)) {
                UpdatesInboxActions(hasItems, unread,
                    onClear = { actions.add("clear"); hasItems = false },
                    onMarkRead = { actions.add("read"); unread = 0 })
            }
        }
        val clearNode = compose.onNodeWithText(clear).assertIsDisplayed()
        val markNode = compose.onNodeWithText(mark).assertIsDisplayed()
        assertTrue(markNode.fetchSemanticsNode().boundsInRoot.top > clearNode.fetchSemanticsNode().boundsInRoot.top)
        markNode.performClick()
        markNode.assertIsNotEnabled()
        clearNode.performClick()
        clearNode.assertIsNotEnabled()
        compose.runOnIdle { assertEquals(listOf("read", "clear"), actions) }
    }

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
