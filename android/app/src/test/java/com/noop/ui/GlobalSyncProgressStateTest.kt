package com.noop.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class GlobalSyncProgressStateTest {
    @Test fun activeSyncWinsOverPendingAndCarriesCounts() {
        assertEquals(
            GlobalSyncProgressState.Syncing(4, 120),
            GlobalSyncProgressState.resolve(true, 4, 120, true),
        )
    }

    @Test fun zeroBacklogIsOmitted() {
        assertEquals(
            GlobalSyncProgressState.Syncing(1, null),
            GlobalSyncProgressState.resolve(true, 1, 0, false),
        )
    }

    @Test fun pendingIsDistinctFromActiveTransfer() {
        assertEquals(
            GlobalSyncProgressState.Pending,
            GlobalSyncProgressState.resolve(false, 0, 120, true),
        )
    }

    @Test fun idleIsHidden() {
        assertEquals(
            GlobalSyncProgressState.Hidden,
            GlobalSyncProgressState.resolve(false, 0, null, false),
        )
    }
}
