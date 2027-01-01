package com.noop.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import com.noop.NoopApplication
import com.noop.R
import com.noop.update.UpdateController
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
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
    fun updaterIndeterminateCuePosesStillAndRetainsProgressAccessibility() {
        var still by mutableStateOf(true)
        compose.setContent { UpdateActivityIndicator(still) }
        val indeterminate = SemanticsMatcher.expectValue(
            SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo.Indeterminate,
        )
        compose.onNode(indeterminate).assertWidthIsEqualTo(Metrics.sparkWidthWide)
            .assertHeightIsEqualTo(Metrics.space2)
        compose.runOnIdle { still = false }
        compose.onNode(indeterminate).assertExists()
        compose.runOnIdle { still = true }
        compose.onNode(indeterminate).assertWidthIsEqualTo(Metrics.sparkWidthWide)
            .assertHeightIsEqualTo(Metrics.space2)
    }

    @Test
    fun collapsedGroupPreviewDisappearsOnExpandAndReturnsOnCollapse() {
        var expanded by mutableStateOf(false)
        var toggles = 0
        val preview = "Devices · Data sources · Backup"
        compose.setContent {
            MoreGroupHeader("Data", 3, expanded, preview) {
                expanded = !expanded
                toggles++
            }
        }
        compose.onNodeWithText(preview).assertExists()
        compose.onNodeWithText("DATA · 3").assertExists()
        compose.onNodeWithContentDescription("Data · 3. $preview").performClick()
        compose.onNodeWithText(preview).assertDoesNotExist()
        compose.onNodeWithText("DATA · 3").assertExists()
        compose.onNodeWithContentDescription("Data · 3").performClick()
        compose.onNodeWithText(preview).assertExists()
        compose.runOnIdle { assertEquals(2, toggles) }
    }

    @Test
    @Config(qualifiers = "de")
    fun groupDisclosureStateUsesLocalizedAccessibilityLabels() {
        var expanded by mutableStateOf(false)
        compose.setContent {
            MoreGroupHeader("Daten", 3, expanded, "") { expanded = !expanded }
        }
        val collapsed = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Reduziert")
        val opened = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Erweitert")
        compose.onNode(hasClickAction()).assert(collapsed).performClick()
        compose.onNode(hasClickAction()).assert(opened)
        compose.onNode(hasClickAction()).performClick()
        compose.onNode(hasClickAction()).assert(collapsed)
    }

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
                if (query.isNotBlank()) {
                    val groups = filterMoreGroups(query, mapOf(
                        R.string.nav_devices to "Devices",
                        R.string.today_workouts_activity to "Activity",
                    ))
                    val updateMatches = moreUpdateShortcutMatches(
                        query,
                        stringResource(R.string.l10n_settings_screen_check_for_updates_736b9062),
                        stringResource(R.string.l10n_whats_new_sheet_noop_appchangelog_current_version_05dae27c, "12.1.34-staging"),
                    )
                    MoreSearchFeedback(groups.sumOf { it.items.size } + if (updateMatches) 1 else 0)
                }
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
        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        compose.onNodeWithText("1 matching feature").assert(polite)
        compose.onNode(hasSetTextAction()).performSemanticsAction(SemanticsActions.SetText) {
            it(AnnotatedString("activity"))
        }
        compose.onNodeWithText("2 matching features").assert(polite)
        compose.onNode(hasSetTextAction()).performSemanticsAction(SemanticsActions.SetText) {
            it(AnnotatedString("updates"))
        }
        compose.onNodeWithText("1 matching feature").assert(polite)
        compose.onNodeWithText("Check for updates").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(1, checks) }
        compose.onNode(hasSetTextAction()).performSemanticsAction(SemanticsActions.SetText) {
            it(AnnotatedString("12.1.34"))
        }
        compose.onNodeWithText("1 matching feature").assert(polite)
        compose.onNode(hasSetTextAction()).performSemanticsAction(SemanticsActions.SetText) {
            it(AnnotatedString("updates 12.1.34"))
        }
        compose.onNodeWithText("1 matching feature").assert(polite)
        compose.onNodeWithText("Check for updates").assertIsNotEnabled()
        compose.onNode(hasSetTextAction()).performSemanticsAction(SemanticsActions.SetText) {
            it(AnnotatedString("updates workouts"))
        }
        compose.onNodeWithText("No matching features").assert(polite)
        compose.onNode(hasSetTextAction()).performSemanticsAction(SemanticsActions.SetText) {
            it(AnnotatedString("no-such-feature"))
        }
        compose.onNodeWithText("No matching features").assert(polite)
        compose.onNodeWithContentDescription("Clear search").performClick()
        compose.onNodeWithText("No matching features").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals("", query)
            assertEquals(1, checks)
        }
    }
}
