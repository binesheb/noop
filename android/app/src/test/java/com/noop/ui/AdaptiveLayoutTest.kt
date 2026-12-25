package com.noop.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptiveLayoutTest {
    @Test
    fun railStartsAt600() {
        assertEquals(AdaptiveLayout(useRail = false, twoPane = false, railActions = false), adaptiveLayoutFor(599, 1000))
        assertEquals(AdaptiveLayout(useRail = true, twoPane = false, railActions = true), adaptiveLayoutFor(600, 1000))
    }

    @Test
    fun twoPaneNeedsWidthAndHeight() {
        assertEquals(false, adaptiveLayoutFor(839, 1000).twoPane)
        assertEquals(true, adaptiveLayoutFor(840, 600).twoPane)
        assertEquals(false, adaptiveLayoutFor(840, 599).twoPane)
    }

    @Test
    fun fold8Positions() {
        assertEquals(AdaptiveLayout(useRail = false, twoPane = false, railActions = false), adaptiveLayoutFor(555, 876))
        assertEquals(AdaptiveLayout(useRail = true, twoPane = false, railActions = false), adaptiveLayoutFor(876, 555))
        assertEquals(AdaptiveLayout(useRail = true, twoPane = false, railActions = true), adaptiveLayoutFor(821, 1088))
        assertEquals(AdaptiveLayout(useRail = true, twoPane = true, railActions = true), adaptiveLayoutFor(1088, 821))
    }

    @Test
    fun contentInsetKeepsPhonePaddingAndCentresWideContent() {
        assertEquals(28.dp, centredContentInset(555.dp, 720.dp))
        assertEquals(28.dp, centredContentInset(720.dp, 720.dp))
        assertEquals(168.dp, centredContentInset(1000.dp, 720.dp))
    }

    @Test
    fun leftPaneEndsAtCreaseWhenWideEnough() {
        assertEquals(424.dp, leftPaneWidth(952.dp, 24.dp, 80.dp))
        assertEquals(340.5.dp, leftPaneWidth(705.dp, 24.dp, 80.dp))
    }

    @Test
    fun everyScreenFillsBothPanes() {
        assertEquals(Pane.entries.toSet(), TodaySection.entries.map { it.pane }.toSet())
        assertEquals(Pane.entries.toSet(), SleepSection.entries.map { it.pane }.toSet())
    }
}
