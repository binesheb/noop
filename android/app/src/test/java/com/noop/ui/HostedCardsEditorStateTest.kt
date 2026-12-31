package com.noop.ui

import android.app.Application
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Exercise the editor's actual rememberSaveable state through Compose state restoration. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class HostedCardsEditorStateTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun restoresReorderedDraftAndExplicitEmptySelectionWithoutSavingPreferences() {
        val initial = listOf(HostedCard.SLEEP_MARKS, HostedCard.TREND_HRV)
        val restoration = StateRestorationTester(compose)
        lateinit var shown: SnapshotStateList<HostedCard>
        lateinit var hidden: SnapshotStateList<HostedCard>
        restoration.setContent {
            val lists = rememberHostedCardsEditorLists(initial)
            shown = lists.first
            hidden = lists.second
        }
        val draftShown = listOf(HostedCard.TREND_HRV, HostedCard.STRESS_TODAY)
        val draftHidden = HostedCard.canonicalOrder.filter { it !in draftShown }.reversed()
        compose.runOnIdle {
            shown.clear()
            shown.addAll(draftShown)
            hidden.clear()
            hidden.addAll(draftHidden)
        }
        restoration.emulateSavedInstanceStateRestore()
        compose.runOnIdle {
            assertEquals(draftShown, shown.toList())
            assertEquals(draftHidden, hidden.toList())
            hidden.addAll(shown)
            shown.clear()
        }
        restoration.emulateSavedInstanceStateRestore()
        compose.runOnIdle {
            assertEquals(emptyList<HostedCard>(), shown.toList())
            assertEquals(draftHidden + draftShown, hidden.toList())
            assertEquals(listOf(HostedCard.SLEEP_MARKS, HostedCard.TREND_HRV), initial)
        }
    }
}
