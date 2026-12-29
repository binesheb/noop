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

class BackgroundActivityStateTest {
    private val hidden = GlobalSyncProgressState.Hidden
    private val syncing = GlobalSyncProgressState.Syncing(5, 60)

    private fun resolve(
        sync: GlobalSyncProgressState = hidden,
        analysis: Boolean = false,
        discovery: DiscoveryProgress = DiscoveryProgress(),
        visible: Boolean = true,
    ) = BackgroundActivityState.resolve(sync, analysis, discovery, visible)

    @Test fun simultaneousActivitiesStayVisibleInOneSnapshot() {
        val state = resolve(syncing, true, DiscoveryProgress(DiscoveryStage.ANALYSING))
        assertEquals(syncing, state.sync)
        assertEquals(true, state.analyzingHistory)
        assertEquals(DiscoveryStage.ANALYSING, state.discoveryStage)
        assertEquals(true, state.active)
        assertEquals(false, state.showPending)
    }

    @Test fun eachCompleteActivityDisappearsWithoutHidingTheOther() {
        val discovery = DiscoveryProgress(DiscoveryStage.CHECKING_SAVED)
        assertEquals(true, resolve(syncing, false).active)
        assertEquals(true, resolve(analysis = true).active)
        assertEquals(true, resolve(discovery = discovery).active)
        assertEquals(false, resolve(discovery = discovery.advance(DiscoveryStage.COMPLETE)).active)
        assertEquals(false, resolve().active)
    }

    @Test fun pendingIsNotActiveAndYieldsToRealWork() {
        assertEquals(true, resolve(GlobalSyncProgressState.Pending).showPending)
        val busy = resolve(GlobalSyncProgressState.Pending, analysis = true)
        assertEquals(true, busy.active)
        assertEquals(false, busy.showPending)
    }

    @Test fun pausedOrCoveredSurfaceDoesNotChangeWorkerState() {
        val discovery = DiscoveryProgress(DiscoveryStage.IDENTIFYING)
        val paused = resolve(syncing, true, discovery, visible = false)
        assertEquals(false, paused.active)
        assertEquals(false, paused.discoveryFailed)
        val resumed = resolve(syncing, true, discovery)
        assertEquals(DiscoveryStage.IDENTIFYING, resumed.discoveryStage)
        assertEquals(true, resumed.active)
    }

    @Test fun cancelledOrDisabledDiscoveryCannotBeResurrectedByLateStages() {
        val reset = DiscoveryProgress()
        assertEquals(reset, reset.advance(DiscoveryStage.ANALYSING))
        assertEquals(reset, reset.advance(DiscoveryStage.ERROR))
        assertEquals(false, resolve(discovery = reset).active)
    }

    @Test fun failedDiscoveryIsActionableButNotRunningEvenWithOtherWork() {
        val error = DiscoveryProgress(DiscoveryStage.PREPARING).advance(DiscoveryStage.ERROR)
        assertEquals(true, resolve(discovery = error).discoveryFailed)
        assertEquals(false, resolve(discovery = error).active)
        assertEquals(true, resolve(syncing, discovery = error).active)
        assertEquals(true, resolve(syncing, discovery = error).discoveryFailed)
        assertEquals(false, resolve(discovery = error.dismissError()).discoveryFailed)
        assertEquals(true, resolve(discovery = DiscoveryProgress(DiscoveryStage.PREPARING)).active)
    }

    @Test fun dismissOnlyAffectsAnErrorNotActiveDiscovery() {
        val running = DiscoveryProgress(DiscoveryStage.PREPARING)
        assertEquals(running, running.dismissError())
        assertEquals(false, resolve(discovery = running.advance(DiscoveryStage.COMPLETE)).active)
    }
}
