package com.noop.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Exercise the actual shared visibility editor with an unsaved, synthetic card list. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS")
class EditableVisibilityRowsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun headingsTrackDraftMovesAndZeroCounts() {
        val shown = mutableStateListOf("Alpha", "Beta")
        val hidden = mutableStateListOf("Gamma")
        compose.setContent {
            EditableVisibilityRows(
                shown = shown,
                hidden = hidden,
                itemTitle = { it },
                allowEmpty = true,
            )
        }
        compose.onNodeWithText("SHOWN · 2").assertExists()
        compose.onNodeWithText("HIDDEN · 1").assertExists()
        compose.onNodeWithContentDescription("Hide Alpha").performScrollTo().performClick()
        compose.onNodeWithText("SHOWN · 1").assertExists()
        compose.onNodeWithText("HIDDEN · 2").assertExists()
        compose.onNodeWithContentDescription("Hide Beta").performScrollTo().performClick()
        compose.onNodeWithText("SHOWN · 0").assertExists()
        compose.onNodeWithText("HIDDEN · 3").assertExists()

        for (name in listOf("Alpha", "Beta", "Gamma")) {
            compose.onNodeWithContentDescription("Show $name").performScrollTo().performClick()
        }
        compose.onNodeWithText("SHOWN · 3").assertExists()
        compose.onNodeWithText("HIDDEN · 0").assertExists()
        compose.onNodeWithText("Nothing hidden").assertExists()
        compose.runOnIdle {
            assertEquals(listOf("Alpha", "Beta", "Gamma"), shown.toList())
            assertEquals(emptyList<String>(), hidden.toList())
        }
    }
}
