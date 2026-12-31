package com.noop.ui

import com.noop.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MoreSearchFilterTest {
    private val labels = mapOf(
        R.string.nav_workouts to "Workouts",
        R.string.nav_intervals to "Intervals",
        R.string.nav_backup_sync to "Backup & Sync",
        R.string.nav_devices to "Devices",
        R.string.today_workouts_activity to "Activity",
        R.string.more_group_data to "Data",
    )

    @Test
    fun trimsAndMatchesDestinationLabelsIgnoringCaseEvenInCollapsedGroups() {
        val result = filterMoreGroups("  BaCKup  ", labels)
        assertEquals(listOf("Data"), result.map { it.header })
        assertEquals(listOf(Destination.BackupSync), result.single().items)
        assertEquals(false, result.single().defaultExpanded)
    }

    @Test
    fun groupMatchReturnsItsEntireCanonicalGroupWithoutDuplication() {
        val result = filterMoreGroups("activity", labels)
        assertEquals(listOf("Activity"), result.map { it.header })
        assertEquals(listOf(Destination.Workouts, Destination.Intervals), result.single().items)
        assertEquals(drawerGroups.single { it.header == "Data" }, filterMoreGroups("data", labels).single())
    }

    @Test
    fun matchesLocalizedLabelsAndReturnsNothingForUnknownSearch() {
        val german = labels + (R.string.nav_devices to "Geräte")
        assertEquals(listOf(Destination.Devices), filterMoreGroups("GERÄTE", german).single().items)
        assertTrue(filterMoreGroups("does-not-exist", labels).isEmpty())
    }

    @Test
    fun fixedUpdateShortcutMatchesLocalizedActionAndInstalledVersionOnlyOnce() {
        assertTrue(moreUpdateShortcutMatches("  UPDATES  ", "Check for updates", "NOOP 12.3.4-staging"))
        assertTrue(moreUpdateShortcutMatches("12.3.4", "Check for updates", "NOOP 12.3.4-staging"))
        assertTrue(moreUpdateShortcutMatches("aktualisierung", "Nach Aktualisierungen suchen", "NOOP 12.3.4-staging"))
        assertEquals(false, moreUpdateShortcutMatches("workouts", "Check for updates", "NOOP 12.3.4-staging"))
        assertEquals(false, moreUpdateShortcutMatches(" ", "Check for updates", "NOOP 12.3.4-staging"))
        assertTrue(filterMoreGroups("updates", labels).isEmpty())
    }

    @Test
    fun allWordsMayMatchInAnyOrderAndAcrossGroupAndDestinationLabels() {
        for (query in listOf("backup sync", "SYNC backup", "data backup", "data\u00a0backup", "data\tbackup")) {
            assertEquals(listOf(Destination.BackupSync), filterMoreGroups(query, labels).single().items)
        }
        assertEquals(listOf(Destination.Workouts), filterMoreGroups("activity workouts", labels).single().items)
        assertTrue(filterMoreGroups("workouts intervals", labels).isEmpty())
        assertTrue(filterMoreGroups("data workouts", labels).isEmpty())
        assertTrue(filterMoreGroups("backup missing", labels).isEmpty())
        assertTrue(filterMoreGroups("backup .*", labels).isEmpty())
        assertSame(drawerGroups, filterMoreGroups("\u00a0\t ", labels))
    }

    @Test
    fun multipleTermsUseOnlyLocalizedLabelsAndTheSinglePinnedCard() {
        val german = labels + (R.string.nav_backup_sync to "Sicherung & Synchronisierung") +
            (R.string.more_group_data to "Daten")
        assertEquals(listOf(Destination.BackupSync), filterMoreGroups("sync sicher", german).single().items)
        assertEquals(listOf(Destination.BackupSync), filterMoreGroups("daten sicherung", german).single().items)
        assertTrue(moreUpdateShortcutMatches("12.3.4 updates", "Check for updates", "NOOP 12.3.4-staging"))
        assertTrue(moreUpdateShortcutMatches("updates   noop", "Check for updates", "NOOP 12.3.4-staging"))
        assertEquals(false, moreUpdateShortcutMatches("12.3.4 workouts", "Check for updates", "NOOP 12.3.4-staging"))
        assertEquals(false, moreUpdateShortcutMatches("12.3.4 .*", "Check for updates", "NOOP 12.3.4-staging"))
    }

    @Test
    fun clearingSearchRestoresCanonicalGroupsWithoutMutatingThem() {
        filterMoreGroups("workouts", labels)
        assertSame(drawerGroups, filterMoreGroups("", labels))
        assertSame(drawerGroups, filterMoreGroups("  ", labels))
        assertEquals(26, drawerGroups.sumOf { it.items.size })
    }
}
