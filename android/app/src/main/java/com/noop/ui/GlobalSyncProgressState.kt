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
