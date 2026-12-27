package com.noop.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class FoldableWiringContractTest {

    private val uiDir: File? = run {
        val userDir = File(System.getProperty("user.dir") ?: ".")
        listOf("src", "app/src", "android/app/src")
            .map { File(userDir, "$it/main/java/com/noop/ui") }
            .firstOrNull { it.isDirectory }
    }

    private fun source(name: String): String {
        assumeTrue("ui sources not reachable", uiDir != null)
        return File(uiDir, name).readText().replace(Regex("\\s+"), " ")
    }

    private fun assertContains(file: String, snippet: String, why: String) =
        assertTrue("$file: $why", source(file).contains(snippet))

    @Test
    fun twoColumnScreensStayWired() {
        listOf(
            "TodayScreen.kt", "TrendsScreen.kt", "SleepScreen.kt", "HealthScreen.kt",
            "WorkoutsScreen.kt", "StressScreen.kt", "InsightsScreen.kt",
        ).forEach { file ->
            val text = source(file)
            assertContains(file, "contentMaxWidth = adaptive.contentMaxWidth", "must widen for two columns")
            assertTrue("$file: must build its cards through PaneListScope", text.contains("PaneListScope(this,"))
            assertEquals(
                "$file: every PaneListScope needs a flush(), or its cards vanish on a foldable",
                Regex("PaneListScope\\(this,").findAll(text).count(),
                Regex("panes\\.flush\\(\\)").findAll(text).count(),
            )
            assertTrue("$file: needs a left column", text.contains("Pane.LEFT") || text.contains("section.pane"))
            assertTrue("$file: needs a right column", text.contains("Pane.RIGHT") || text.contains("section.pane"))
        }
    }

    @Test
    fun railReplacesBothBottomBars() {
        val file = "AppRoot.kt"
        assertContains(file, "if (!BottomBarStyleStore.overlay && !useRail)", "docked bar must hide beside the rail")
        assertContains(file, "BottomBarStyleStore.overlay && barPresent && !useRail", "floating bar must hide beside the rail")
        assertContains(file, "if (useRail) SideNavigationRail(", "wide windows need the rail")
        assertContains(file, "if (useRail) railStart + Metrics.navRailWidth", "content must start after the rail")
        assertContains(file, "if (adaptive.railActions) RailActions(", "tall rails host the header controls")
    }

    @Test
    fun headerControlsLiveInExactlyOnePlace() =
        assertContains("TodayScreen.kt", "showActions = !adaptive.railActions", "header and rail must not both show them")

    @Test
    fun foldingKeepsWhatTheUserWasDoing() {
        mapOf(
            "TodayScreen.kt" to listOf("selectedDayOffset", "synthesisExpanded", "metricsExpanded", "sourcesExpanded", "showGuide", "showChargeBreakdown"),
            "TrendsScreen.kt" to listOf("range", "weekOffset"),
            "SleepScreen.kt" to listOf("nightOffset"),
            "WorkoutsScreen.kt" to listOf("range", "sportFilter", "sourceFilter", "searchText"),
        ).forEach { (file, names) ->
            names.forEach { assertContains(file, "var $it by rememberSaveable", "$it must survive a fold") }
        }
    }

    @Test
    fun layoutDecisionsComeFromOnePlace() {
        assumeTrue("ui sources not reachable", uiDir != null)
        val allowed = setOf("AdaptiveLayout.kt", "SleepStageBreakdownUi.kt")
        val offenders = uiDir!!.walk()
            .filter { it.extension == "kt" && it.name !in allowed }
            .filter { it.readText().contains(Regex("\\bscreen(Width|Height)Dp\\b")) }
            .map { it.name }
            .toList()
        assertEquals("use currentAdaptiveLayout() instead of raw screen sizes", emptyList<String>(), offenders)
    }
}
