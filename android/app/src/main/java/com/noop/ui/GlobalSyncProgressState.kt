package com.noop.ui

/** App-shell sync visibility. The strap protocol exposes acknowledged chunks, not a reliable total. */
internal sealed class GlobalSyncProgressState {
    data class Syncing(val chunks: Int, val pagesBehindAtConnect: Int?) : GlobalSyncProgressState()
    object Pending : GlobalSyncProgressState()
    object Hidden : GlobalSyncProgressState()

    companion object {
        fun resolve(
            backfilling: Boolean,
            chunks: Int,
            pagesBehindAtConnect: Int?,
            historyPendingSync: Boolean,
        ): GlobalSyncProgressState = when {
            backfilling -> Syncing(chunks.coerceAtLeast(0), pagesBehindAtConnect?.takeIf { it > 0 })
            historyPendingSync -> Pending
            else -> Hidden
        }
    }
}

/** A single shell presentation for real, concurrent routine work. Pending transfer is not running. */
internal data class BackgroundActivityState(
    val sync: GlobalSyncProgressState,
    val analyzingHistory: Boolean,
    val discoveryStage: DiscoveryStage?,
    val discoveryFailed: Boolean,
) {
    val active: Boolean get() = sync is GlobalSyncProgressState.Syncing ||
        analyzingHistory || discoveryStage != null

    val showPending: Boolean get() = sync == GlobalSyncProgressState.Pending && !active

    companion object {
        fun resolve(
            sync: GlobalSyncProgressState,
            analyzingHistory: Boolean,
            discovery: DiscoveryProgress,
            visible: Boolean,
        ): BackgroundActivityState = if (visible) BackgroundActivityState(
            sync, analyzingHistory, discovery.stage.takeIf { it.isRunning },
            discovery.stage == DiscoveryStage.ERROR,
        ) else BackgroundActivityState(GlobalSyncProgressState.Hidden, false, null, false)
    }
}
