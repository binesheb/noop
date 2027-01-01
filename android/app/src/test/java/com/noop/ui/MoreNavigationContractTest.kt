package com.noop.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import com.noop.R
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Pins the Android More-page navigation contract. More is a real NavHost destination, so each row must
 * push its destination onto the current stack. Treating a row like a bottom-tab switch pops More back to
 * Today before opening the destination, which makes Android Back skip More entirely.
 *
 * This source audit is deliberately paired with the existing navigation wiring: it proves every generated
 * [MoreRow] still flows through the shared push callback while the actual bottom bar retains the separate
 * top-level state-save/restore policy. It follows the source-locating pattern used by
 * [ResolvedSeriesCallSiteAuditTest].
 */
class MoreNavigationContractTest {

    /** Locate AppRoot.kt from Gradle, IDE, or repository-root test working directories. */
    private fun appRootSource(): File? {
        val userDir = File(System.getProperty("user.dir") ?: ".")
        return listOf(
            File(userDir, "src/main/java/com/noop/ui/AppRoot.kt"),
            File(userDir, "app/src/main/java/com/noop/ui/AppRoot.kt"),
            File(userDir, "android/app/src/main/java/com/noop/ui/AppRoot.kt"),
        ).firstOrNull { it.isFile }
    }

    @Test
    fun updateShortcutPrecedesBothMenuLayoutsAndUsesExistingController() {
        val sourceFile = appRootSource()
        assumeTrue("AppRoot.kt not reachable", sourceFile != null)
        val more = sourceFile!!.readText().substringAfter("private fun MoreScreen(")
            .substringBefore("internal fun MoreSoftwareUpdateCard(")
        val card = more.indexOf("MoreSoftwareUpdateCard(")
        val split = more.indexOf("if (!adaptive.twoPane)")
        assertTrue(card >= 0 && split > card)
        assertTrue(more.contains("val updater = LocalUpdateController.current"))
        assertTrue(more.contains("installedVersion = com.noop.BuildConfig.VERSION_NAME"))
        assertTrue(more.contains("enabled = updater != null"))
        assertTrue(more.contains("onCheck = { updater?.manual() }"))
    }

    @Test
    fun groupsKeepEveryPriorRouteExactlyOnceAndUseStableKeys() {
        val expected = mapOf(
            "Insights" to listOf("insights_hub", "intelligence", "insights", "explore", "compare"),
            "Body" to listOf("live", "health", "vital_signs", "lab_book", "stress", "breathe", "rhythm"),
            "Activity" to listOf("workouts", "intervals"),
            "Data" to listOf("fused_record", "apple_health", "data_sources", "backup_sync", "devices", "noop_limitations"),
            "App" to listOf("automations", "smart_alarm", "notifications", "test_centre", "power_saving", "settings"),
        )
        assertEquals(expected.keys.toList(), drawerGroups.map { it.header })
        assertEquals(expected, drawerGroups.associate { group -> group.header to group.items.map { it.route } })
        val routes = drawerGroups.flatMap { group -> group.items.map { it.route } }
        assertEquals(routes.size, routes.distinct().size)
        assertEquals(setOf("Insights", "Body", "Activity"), drawerGroups.filter { it.defaultExpanded }.map { it.header }.toSet())
        assertEquals(R.string.nav_health, drawerGroups.single { it.header == "Body" }.headerRes)
        assertEquals(R.string.today_workouts_activity, drawerGroups.single { it.header == "Activity" }.headerRes)

        // Both narrow and two-pane rendering use the same canonical list; no hidden second list.
        val sourceFile = appRootSource()
        assumeTrue("AppRoot.kt not reachable", sourceFile != null)
        val more = sourceFile!!.readText().substringAfter("private fun MoreScreen(")
            .substringBefore("internal fun MoreSoftwareUpdateCard(")
        assertTrue(more.contains("visibleGroups.forEach { group(it) }"))
        assertTrue(more.contains("visibleGroups.withIndex().partition { it.index % 2 == 0 }"))
    }

    @Test
    fun searchUsesMatchingGroupsWithoutPersistingExpansion() {
        val sourceFile = appRootSource()
        assumeTrue("AppRoot.kt not reachable", sourceFile != null)
        val more = sourceFile!!.readText().substringAfter("private fun MoreScreen(")
            .substringBefore("internal fun filterMoreGroups(")
        assertTrue(more.contains("filterMoreGroups(query, labels)"))
        assertTrue(more.contains("val isOpen = searching || (expanded[group.header] ?: group.defaultExpanded)"))
        assertTrue(more.contains("MoreSearchFeedback(visibleGroups.sumOf { it.items.size } + if (updateMatches) 1 else 0)"))
        assertTrue(more.contains("val updateMatches = moreUpdateShortcutMatches("))
        assertTrue(more.contains("R.string.l10n_settings_screen_check_for_updates_736b9062"))
        assertTrue(more.contains("R.string.l10n_whats_new_sheet_noop_appchangelog_current_version_05dae27c"))
        assertTrue(more.contains("if (visibleGroups.isEmpty()) return@ScreenScaffold"))
        assertTrue(more.contains("R.string.more_search_no_results"))
        val searchField = more.indexOf("MoreFeatureSearchField(query = query")
        assertTrue(searchField > more.indexOf("MoreSoftwareUpdateCard("))
        assertTrue(searchField < more.indexOf("if (!adaptive.twoPane)"))
        val searchHeader = more.substringAfter("if (searching) {\n                    Overline(")
            .substringBefore("} else {")
        assertFalse(searchHeader.contains("MoreSectionPrefs.write"))
        assertTrue(more.contains("} else {\n                    MoreGroupHeader("))
    }

    @Test
    fun collapsedGroupPreviewsUseCanonicalLocalizedTitlesWithoutAddingDestinations() {
        val sourceFile = appRootSource()
        assumeTrue("AppRoot.kt not reachable", sourceFile != null)
        val more = sourceFile!!.readText().substringAfter("private fun MoreScreen(")
            .substringBefore("internal fun MoreSoftwareUpdateCard(")
        assertTrue(more.contains("destinationCount = group.items.size"))
        assertTrue(more.contains("preview = if (isOpen) \"\" else group.items.map {"))
        assertTrue(more.contains("stringResource(it.titleRes)"))
        assertTrue(more.contains("MoreRow(dest = dest, onClick = { onNavigate(dest.route) })"))
        assertTrue(more.contains("if (searching) {\n                    Overline("))
        val header = sourceFile.readText().substringAfter("internal fun MoreGroupHeader(")
            .substringBefore("private fun MoreRow(")
        assertTrue(header.contains("if (!expanded && preview.isNotEmpty())"))
        assertTrue(header.contains("maxLines = 2"))
        assertTrue(header.contains("overflow = TextOverflow.Ellipsis"))
    }

    @Test
    fun moreRowsPushWhileBottomTabsRemainTopLevel() {
        val sourceFile = appRootSource()
        assumeTrue("AppRoot.kt not reachable from ${System.getProperty("user.dir")}", sourceFile != null)
        val source = sourceFile!!.readText().replace(Regex("\\s+"), " ")

        assertTrue(
            "More destinations must be pushed so Back returns to More",
            source.contains("MoreScreen(onNavigate = { nav.navigate(it) })"),
        )
        assertFalse(
            "More destinations must not clear the stack through navigateTopLevel",
            source.contains("MoreScreen(onNavigate = { nav.navigateTopLevel(it) })"),
        )
        assertTrue(
            "Every generated More row must keep using the shared navigation callback",
            source.contains("MoreRow(dest = dest, onClick = { onNavigate(dest.route) })"),
        )
        assertTrue(
            "Bottom-tab selections must retain top-level state save/restore",
            source.contains("if (dest.route != currentRoute) nav.navigateTopLevel(dest.route)"),
        )
    }
}
