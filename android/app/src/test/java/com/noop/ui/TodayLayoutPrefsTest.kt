package com.noop.ui

import org.junit.Assert.assertEquals
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.SaverScope
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assume.assumeTrue
import java.io.File
import org.junit.Test

/**
 * Pure-logic coverage for the Today section-order persistence (#today-layout): default order, encode/decode
 * round-trip, reorder, and the never-hide "insert missing section at its default position" invariant. No
 * Android context — these are the pure functions the editor + Today render rely on. Mirrors the macOS
 * TodayLayoutPrefs tests.
 */
class TodayLayoutPrefsTest {

    @Test
    fun emptyOrUnset_yieldsDefaultOrder() {
        assertEquals("hero,synthesis,recoveryVitals,keyMetrics,liveSession,workouts,heartRate,menstrualCycle,yourCards,journal,addedCards", TodayLayoutPrefs.encode(TodayLayoutPrefs.decodeOrder(null)))
        assertEquals(TodaySection.defaultOrder, TodayLayoutPrefs.decodeOrder(""))
        assertEquals(TodaySection.defaultOrder, TodayLayoutPrefs.decodeOrder("   "))
    }

    @Test
    fun encodeDecode_roundTripsAReorderedList() {
        val reordered = listOf(
            TodaySection.HEART_RATE, TodaySection.HERO, TodaySection.YOUR_CARDS,
            TodaySection.LIVE_SESSION, TodaySection.SYNTHESIS, TodaySection.KEY_METRICS,
            TodaySection.WORKOUTS, TodaySection.RECOVERY_VITALS, TodaySection.JOURNAL,
            TodaySection.MENSTRUAL_CYCLE, TodaySection.ADDED_CARDS,
        )
        val encoded = TodayLayoutPrefs.encode(reordered)
        assertEquals(
            "heartRate,hero,yourCards,liveSession,synthesis,keyMetrics,workouts,recoveryVitals,journal,menstrualCycle,addedCards",
            encoded,
        )
        assertEquals(reordered, TodayLayoutPrefs.decodeOrder(encoded))
    }

    /** Older saved layouts retain their relative order; missing sections use the new default positions. */
    @Test
    fun decode_savedOrderFromFirstCut_insertsHeroAndSessionAtTheirDefaultPosition() {
        val firstCut = "synthesis,keyMetrics,workouts,heartRate,recoveryVitals,yourCards"
        assertEquals(
            listOf(
                TodaySection.HERO,
                TodaySection.SYNTHESIS,
                TodaySection.KEY_METRICS,
                TodaySection.LIVE_SESSION,
                TodaySection.WORKOUTS,
                TodaySection.HEART_RATE,
                TodaySection.RECOVERY_VITALS,
                TodaySection.MENSTRUAL_CYCLE,
                TodaySection.YOUR_CARDS,
                TodaySection.JOURNAL,
                TodaySection.ADDED_CARDS,
            ),
            TodayLayoutPrefs.decodeOrder(firstCut),
        )
    }

    @Test
    fun decode_insertsAnyMissingSectionAtItsDefaultPositionRelativeToSaved_neverHides() {
        // A saved order that omits WORKOUTS + YOUR_CARDS (and the newer hero/liveSession) must still
        // surface all of them, each before the first saved section that follows it in the default order.
        val partial = "heartRate,synthesis,keyMetrics,recoveryVitals"
        val decoded = TodayLayoutPrefs.decodeOrder(partial)
        assertEquals(TodaySection.entries.size, decoded.size)
        assertEquals(
            listOf(
                TodaySection.HERO,
                TodaySection.LIVE_SESSION,
                TodaySection.WORKOUTS,
                TodaySection.HEART_RATE,
                TodaySection.SYNTHESIS,
                TodaySection.KEY_METRICS,
                TodaySection.RECOVERY_VITALS,
                TodaySection.MENSTRUAL_CYCLE,
                TodaySection.YOUR_CARDS,
                TodaySection.JOURNAL,
                TodaySection.ADDED_CARDS,
            ),
            decoded,
        )
    }

    @Test
    fun decode_dropsUnknownTokensAndCollapsesDuplicates() {
        val messy = "yourCards,BOGUS,yourCards,heartRate, ,heartRate"
        val decoded = TodayLayoutPrefs.decodeOrder(messy)
        assertEquals(TodaySection.entries.size, decoded.size)
        assertEquals(
            listOf(
                TodaySection.HERO,
                TodaySection.SYNTHESIS,
                TodaySection.RECOVERY_VITALS,
                TodaySection.KEY_METRICS,
                TodaySection.LIVE_SESSION,
                TodaySection.WORKOUTS,
                TodaySection.MENSTRUAL_CYCLE,
                TodaySection.YOUR_CARDS,
                TodaySection.HEART_RATE,
                TodaySection.JOURNAL,
                TodaySection.ADDED_CARDS,
            ),
            decoded,
        )
    }

    @Test
    fun allJunk_yieldsDefaultOrder() {
        assertEquals(TodaySection.defaultOrder, TodayLayoutPrefs.decodeOrder("nope,,zzz"))
    }

    @Test
    fun hiddenSections_areExplicitReversibleAndDeduplicated() {
        val hidden = TodayLayoutPrefs.decodeHidden("workouts,BOGUS,workouts,journal")
        assertEquals(listOf(TodaySection.WORKOUTS, TodaySection.JOURNAL), hidden)
        assertEquals("workouts,journal", TodayLayoutPrefs.encodeHidden(hidden))
    }

    @Test
    fun visibleOrder_filtersHiddenWithoutChangingSavedOrder() {
        val order = "heartRate,hero,yourCards,liveSession,synthesis,keyMetrics,workouts,recoveryVitals,journal"
        assertEquals(
            listOf(
                TodaySection.HEART_RATE,
                TodaySection.MENSTRUAL_CYCLE,
                TodaySection.YOUR_CARDS,
                TodaySection.LIVE_SESSION,
                TodaySection.SYNTHESIS,
                TodaySection.KEY_METRICS,
                TodaySection.RECOVERY_VITALS,
                TodaySection.JOURNAL,
                TodaySection.ADDED_CARDS,
            ),
            TodayLayoutPrefs.visibleOrder(order, "hero,workouts"),
        )
        assertEquals(TodaySection.entries.size, TodayLayoutPrefs.decodeOrder(order).size)
    }

    @Test
    fun newOrPreviouslyMissingSections_defaultToVisible() {
        val visible = TodayLayoutPrefs.visibleOrder(
            "synthesis,keyMetrics,workouts,heartRate,recoveryVitals,yourCards",
            "workouts",
        )
        assertEquals(true, TodaySection.JOURNAL in visible)
    }

    /** defaultOrder must cover EVERY entry: the never-hide merge sorts by default index, so an entry
     *  missing from the default order could otherwise be dropped or mis-sorted. Twin of the Swift test. */
    @Test
    fun defaultOrderCoversEveryEntry() {
        assertEquals(TodaySection.entries.toSet(), TodaySection.defaultOrder.toSet())
        assertEquals(TodaySection.entries.size, TodaySection.defaultOrder.size)
    }

    @Test
    fun unsavedLayoutDraftRoundTripsReorderedAndHiddenCardsWithoutPrefs() {
        val hidden = listOf(TodaySection.WORKOUTS, TodaySection.JOURNAL)
        val order = listOf(TodaySection.HEART_RATE, TodaySection.HERO) +
            TodaySection.defaultOrder.filterNot { it in hidden || it == TodaySection.HEART_RATE || it == TodaySection.HERO } +
            hidden
        val draft = TodayLayoutEditorDraft(order, hidden)
        val restored = TodayLayoutEditorDraft.decode(draft.encode())
        assertEquals(draft, restored)
        assertEquals(order.filterNot { it in hidden }, restored!!.order.filterNot { it in restored.hidden })
        assertEquals(TodayLayoutEditorDraft(order, emptyList()), TodayLayoutEditorDraft.decode(TodayLayoutEditorDraft(order, emptyList()).encode()))
        assertNull(TodayLayoutEditorDraft.decode(null))
        assertNull(TodayLayoutEditorDraft.decode("invalid"))
    }

    @Test
    fun nestedEditorReturnsToDraftAndOnlyLayoutDonePersistsIt() {
        val dir = File(System.getProperty("user.dir") ?: ".")
        val source = listOf(
            File(dir, "src/main/java/com/noop/ui/TodayScreen.kt"),
            File(dir, "app/src/main/java/com/noop/ui/TodayScreen.kt"),
            File(dir, "android/app/src/main/java/com/noop/ui/TodayScreen.kt"),
        ).firstOrNull { it.isFile }
        assumeTrue("TodayScreen.kt not reachable", source != null)
        val raw = source!!.readText()
        val hosted = raw.substringAfter("if (showHostedEditor) {").substringBefore("if (showLayoutEditor) {")
        assertEquals(2, hosted.split("if (layoutEditorDraftRaw != null) showLayoutEditor = true").size - 1)
        assertFalse(hosted.contains("TodayLayoutPrefs.setOrder"))
        assertFalse(hosted.contains("TodayLayoutPrefs.setHidden"))
        val layout = raw.substringAfter("if (showLayoutEditor) {").substringBefore("/**")
        assertTrue(layout.contains("initialOrder = draft?.order ?: sectionOrder"))
        assertTrue(layout.contains("initialHidden = draft?.hidden ?: hiddenSections"))
        val handoff = layout.substringAfter("onEditAdded = { order, hidden ->").substringBefore("onSave =")
        assertTrue(handoff.contains("layoutEditorDraftRaw = TodayLayoutEditorDraft(order, hidden).encode()"))
        assertFalse(handoff.contains("TodayLayoutPrefs.set"))
        val done = layout.substringAfter("onSave = { order, hidden ->")
        assertTrue(done.contains("TodayLayoutPrefs.setOrder(context, order)"))
        assertTrue(done.contains("TodayLayoutPrefs.setHidden(context, hidden)"))
        assertTrue(done.contains("layoutEditorDraftRaw = null"))
        assertTrue(raw.contains("onEditAdded(shown.toList() + hidden.toList(), hidden.toList())"))
    }

    @Test
    fun actualEditorSaverRestoresExactIndependentOrderWithoutInsertingHiddenCards() {
        val scope = object : SaverScope {
            override fun canBeSaved(value: Any): Boolean = value is String
        }
        val shown = mutableStateListOf(TodaySection.HEART_RATE, TodaySection.HERO, TodaySection.KEY_METRICS)
        val hidden = mutableStateListOf(TodaySection.WORKOUTS, TodaySection.JOURNAL)
        val savedShown = with(TodayEditorSectionListSaver) { scope.save(shown) }!!
        val savedHidden = with(TodayEditorSectionListSaver) { scope.save(hidden) }!!
        assertEquals("heartRate,hero,keyMetrics", savedShown)
        assertEquals("workouts,journal", savedHidden)
        assertEquals(shown.toList(), TodayEditorSectionListSaver.restore(savedShown)!!.toList())
        assertEquals(hidden.toList(), TodayEditorSectionListSaver.restore(savedHidden)!!.toList())
        val empty = mutableStateListOf<TodaySection>()
        assertEquals("", with(TodayEditorSectionListSaver) { scope.save(empty) })
        assertTrue(TodayEditorSectionListSaver.restore("")!!.isEmpty())
    }

    @Test
    fun bothTodayEditorListsUseTheSaveableSaver() {
        val dir = File(System.getProperty("user.dir") ?: ".")
        val source = listOf(
            File(dir, "src/main/java/com/noop/ui/TodayScreen.kt"),
            File(dir, "app/src/main/java/com/noop/ui/TodayScreen.kt"),
            File(dir, "android/app/src/main/java/com/noop/ui/TodayScreen.kt"),
        ).firstOrNull { it.isFile }
        assumeTrue("TodayScreen.kt not reachable", source != null)
        val editor = source!!.readText().substringAfter("private fun TodayLayoutEditorDialog(")
            .substringBefore("internal fun ChargeBreakdownSheet(")
        assertTrue(editor.contains("val shown = rememberSaveable(saver = TodayEditorSectionListSaver)"))
        assertTrue(editor.contains("val hidden = rememberSaveable(saver = TodayEditorSectionListSaver)"))
        assertFalse(editor.contains("TodayLayoutPrefs.setOrder"))
        assertFalse(editor.contains("TodayLayoutPrefs.setHidden"))
    }

    @Test
    fun todayLayoutEditorReservesHeaderAndFooterOutsideWeightedScrollingList() {
        val dir = File(System.getProperty("user.dir") ?: ".")
        val source = listOf(
            File(dir, "src/main/java/com/noop/ui/TodayScreen.kt"),
            File(dir, "app/src/main/java/com/noop/ui/TodayScreen.kt"),
            File(dir, "android/app/src/main/java/com/noop/ui/TodayScreen.kt"),
        ).firstOrNull { it.isFile }
        assumeTrue("TodayScreen.kt not reachable", source != null)
        val raw = source!!.readText()
        val editor = raw.substringAfter("private fun TodayLayoutEditorDialog(")
            .substringBefore("internal fun ChargeBreakdownSheet(")
        val list = editor.indexOf("EditableVisibilityRows(")
        val weight = editor.indexOf("modifier = Modifier.weight(1f, fill = false)", list)
        val added = editor.indexOf("onClick = { onEditAdded(", weight)
        val done = editor.indexOf("onClick = { onSave(", added)
        assertTrue(list >= 0 && weight > list && added > weight && done > added)
        val sharedRows = raw.substringAfter("internal fun <T> EditableVisibilityRows(")
            .substringBefore("private fun DashboardCardsEditorDialog(")
        assertTrue(sharedRows.contains(".heightIn(max = Metrics.editorListMaxHeight)"))
        assertTrue(sharedRows.contains(".verticalScroll(rememberScrollState())"))
    }

    @Test
    fun sectionRawKeysAreStableAndUnique() {
        val raws = TodaySection.entries.map { it.raw }
        assertEquals("raw keys must be unique (they're the persisted identity)", raws.size, raws.toSet().size)
        // Pin the exact wire strings — they cross the .noopbak boundary and must match macOS byte-for-byte.
        assertEquals(
            listOf(
                "hero", "liveSession", "synthesis", "keyMetrics",
                "workouts", "heartRate", "recoveryVitals", "yourCards", "menstrualCycle", "journal",
                "addedCards",
            ),
            raws,
        )
    }
}
