package com.noop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset

internal data class AdaptiveLayout(val useRail: Boolean, val twoPane: Boolean, val railActions: Boolean) {
    val contentMaxWidth: Dp get() = if (twoPane) Metrics.twoPaneMaxWidth else Metrics.contentMaxWidth
    val railWidth: Dp get() = if (useRail) Metrics.navRailWidth else 0.dp
}

internal fun adaptiveLayoutFor(widthDp: Int, heightDp: Int): AdaptiveLayout {
    val useRail = widthDp.dp >= Metrics.railMinWidth
    val isTall = heightDp.dp >= Metrics.tallMinHeight
    return AdaptiveLayout(
        useRail = useRail,
        twoPane = isTall && widthDp.dp >= Metrics.twoPaneMinWidth,
        railActions = isTall && useRail,
    )
}

@Composable
internal fun currentAdaptiveLayout(): AdaptiveLayout {
    val configuration = LocalConfiguration.current
    return adaptiveLayoutFor(configuration.screenWidthDp, configuration.screenHeightDp)
}

internal fun centredContentInset(available: Dp, contentMaxWidth: Dp, minimum: Dp = Metrics.scaffoldInset): Dp =
    maxOf(minimum, (available - contentMaxWidth) / 2 + minimum)

internal fun leftPaneWidth(available: Dp, gap: Dp, railWidth: Dp): Dp {
    val creaseAligned = (available - railWidth - gap) / 2
    if (creaseAligned >= Metrics.creasePaneMinWidth) return creaseAligned
    return (available - gap) / 2
}

internal fun Modifier.bleedStart(amount: Dp): Modifier {
    if (amount == 0.dp) return this
    return layout { measurable, constraints ->
        val extra = amount.roundToPx()
        val placeable = measurable.measure(constraints.offset(horizontal = extra))
        layout(placeable.width - extra, placeable.height) { placeable.placeRelative(-extra, 0) }
    }
}

internal enum class Pane { LEFT, RIGHT }

internal val TodaySection.pane: Pane
    get() = when (this) {
        TodaySection.KEY_METRICS,
        TodaySection.WORKOUTS,
        TodaySection.HEART_RATE,
        TodaySection.ADDED_CARDS -> Pane.RIGHT
        TodaySection.HERO,
        TodaySection.LIVE_SESSION,
        TodaySection.SYNTHESIS,
        TodaySection.RECOVERY_VITALS,
        TodaySection.YOUR_CARDS,
        TodaySection.MENSTRUAL_CYCLE,
        TodaySection.JOURNAL -> Pane.LEFT
    }

internal val SleepSection.pane: Pane
    get() = when (this) {
        SleepSection.STAGES,
        SleepSection.BODY_CLOCK,
        SleepSection.NIGHT_DETAIL,
        SleepSection.STAGES_VS_TYPICAL -> Pane.RIGHT
        SleepSection.SLEEP_MARKS,
        SleepSection.SLEEP_DEBT,
        SleepSection.ASLEEP_DURATION,
        SleepSection.HOURS_VS_NEEDED,
        SleepSection.CONSISTENCY -> Pane.LEFT
    }

@Composable
internal fun TwoPane(
    spacing: Dp = Metrics.screenRowSpacing,
    left: @Composable ColumnScope.() -> Unit,
    right: @Composable ColumnScope.() -> Unit,
) {
    val railWidth = currentAdaptiveLayout().railWidth
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val leftWidth = leftPaneWidth(maxWidth, Metrics.space24, railWidth)
        Row(horizontalArrangement = Arrangement.spacedBy(Metrics.space24)) {
            Column(Modifier.width(leftWidth), Arrangement.spacedBy(spacing), content = left)
            Column(Modifier.weight(1f), Arrangement.spacedBy(spacing), content = right)
        }
    }
}

internal class PaneListScope(
    private val list: LazyListScope,
    private val twoPane: Boolean,
    private val spacing: Dp = Metrics.screenRowSpacing,
) {
    private class Entry(val pane: Pane, val key: Any?, val content: @Composable LazyItemScope.() -> Unit)

    private val entries = mutableListOf<Entry>()

    fun item(pane: Pane, key: Any? = null, content: @Composable LazyItemScope.() -> Unit) {
        if (!twoPane) {
            list.item(key = key, content = content)
            return
        }
        entries += Entry(pane, key, content)
    }

    fun flush() {
        val (left, right) = entries.partition { it.pane == Pane.LEFT }
        if (left.isEmpty() || right.isEmpty()) {
            entries.forEach { list.item(key = it.key, content = it.content) }
            return
        }
        list.item(key = "two_pane") {
            TwoPane(spacing = spacing, left = { Entries(left) }, right = { Entries(right) })
        }
    }

    @Composable
    private fun LazyItemScope.Entries(items: List<Entry>) {
        items.forEachIndexed { index, entry -> key(entry.key ?: index) { entry.content(this) } }
    }
}
