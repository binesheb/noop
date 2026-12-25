package com.noop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val PHONE = "w411dp-h914dp-port-mdpi"
private const val FOLD_COVER = "w555dp-h876dp-port-mdpi"
private const val FOLD_COVER_SIDEWAYS = "w876dp-h555dp-land-mdpi"
private const val FOLD_INNER_VERTICAL = "w821dp-h1088dp-port-mdpi"
private const val FOLD_INNER_HORIZONTAL = "w1088dp-h821dp-land-mdpi"

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdaptiveLayoutRenderTest {

    @get:Rule
    val compose = createComposeRule()

    private fun bounds(tag: String): DpRect = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun showPanes() = compose.setContent {
        val adaptive = currentAdaptiveLayout()
        Box(Modifier.padding(start = adaptive.railWidth)) {
            LazyScreenScaffold(title = null, contentMaxWidth = adaptive.contentMaxWidth) {
                item { Box(Modifier.fillMaxWidth().height(20.dp).testTag("header")) }
                val panes = PaneListScope(this, adaptive.twoPane)
                panes.item(Pane.LEFT, key = "a") { Box(Modifier.fillMaxWidth().height(60.dp).testTag("left")) }
                panes.item(Pane.RIGHT, key = "b") { Box(Modifier.fillMaxWidth().height(60.dp).testTag("right")) }
                panes.flush()
            }
        }
    }

    private fun assertOneColumn(expectedWidth: Int) {
        showPanes()
        val left = bounds("left")
        val right = bounds("right")
        assertEquals(left.left, right.left)
        assertTrue("cards must stack", right.top >= left.bottom)
        assertEquals(expectedWidth.toFloat(), left.width.value, 1f)
        assertEquals(expectedWidth.toFloat(), right.width.value, 1f)
    }

    @Test
    @Config(qualifiers = PHONE)
    fun phoneKeepsOneFullWidthColumn() = assertOneColumn(expectedWidth = 355)

    @Test
    @Config(qualifiers = FOLD_COVER)
    fun coverScreenKeepsOneFullWidthColumn() = assertOneColumn(expectedWidth = 499)

    @Test
    @Config(qualifiers = FOLD_COVER_SIDEWAYS)
    fun sidewaysCoverKeepsOneCappedColumn() = assertOneColumn(expectedWidth = 664)

    @Test
    @Config(qualifiers = FOLD_INNER_VERTICAL)
    fun innerVerticalKeepsOneCappedColumn() = assertOneColumn(expectedWidth = 664)

    @Test
    @Config(qualifiers = FOLD_INNER_HORIZONTAL)
    fun innerHorizontalPutsTheGapOnTheCrease() {
        showPanes()
        val left = bounds("left")
        val right = bounds("right")
        assertEquals("columns must start level", left.top, right.top)
        val crease = 1088.dp / 2
        assertTrue("crease crosses the left column", left.right < crease)
        assertTrue("crease crosses the right column", right.left > crease)
        assertTrue("header must span both columns", bounds("header").width > left.width + right.width)
    }

    @Test
    @Config(qualifiers = FOLD_INNER_HORIZONTAL)
    fun onePaneAloneFallsBackToTheFullList() {
        compose.setContent {
            LazyScreenScaffold(title = null) {
                val panes = PaneListScope(this, twoPane = true)
                panes.item(Pane.LEFT, key = "a") { Box(Modifier.fillMaxWidth().height(60.dp).testTag("left")) }
                panes.flush()
            }
        }
        assertEquals(664.dp, bounds("left").width)
    }

    @Test
    @Config(qualifiers = FOLD_INNER_HORIZONTAL)
    fun plainScreenIsCappedAndCentred() {
        compose.setContent {
            ScreenScaffold(title = null) { Box(Modifier.fillMaxWidth().height(20.dp).testTag("body")) }
        }
        val body = bounds("body")
        assertEquals(664.dp, body.width)
        assertEquals(1088.dp - body.right, body.left)
    }

    private fun assertRailShowsEverything() {
        var selected: Destination? = null
        compose.setContent {
            SideNavigationRail(current = Destination.Today, onTabSelected = { selected = it }) {
                Box(Modifier.size(180.dp).testTag("actions"))
            }
        }
        listOf("Today", "Trends", "Sleep", "Coach", "More").forEach {
            compose.onNodeWithContentDescription(it).assertIsDisplayed()
        }
        compose.onNodeWithTag("actions").assertIsDisplayed()
        val lastTab = compose.onNodeWithContentDescription("More").getUnclippedBoundsInRoot()
        assertTrue("actions overlap the tabs", bounds("actions").top >= lastTab.bottom)
        compose.onNodeWithContentDescription("Sleep").performClick()
        assertEquals(Destination.Sleep, selected)
    }

    @Test
    @Config(qualifiers = FOLD_INNER_HORIZONTAL)
    fun railFitsTabsAndActionsHorizontally() = assertRailShowsEverything()

    @Test
    @Config(qualifiers = FOLD_INNER_VERTICAL)
    fun railFitsTabsAndActionsVertically() = assertRailShowsEverything()
}
