package com.noop.ble

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Volatile, in-memory evidence of a received live HR packet, not a measured beat timestamp. */
data class LiveHrObservation(
    val bpm: Int,
    val receivedElapsedMs: Long,
    val linkGeneration: Long,
    val deviceAddress: String,
)

internal fun isGenuineLiveHr(bpm: Int, replayedOffload: Boolean): Boolean =
    bpm in 30..220 && !replayedOffload

/** Link-scoped evidence only; never starts a stream, persists readings or modifies LiveState. */
internal class LiveHrObservationTracker {
    internal class LinkToken(val generation: Long, val address: String)

    private var link: Any? = null
    private var token: LinkToken? = null
    private var generation = 0L
    private val _observation = MutableStateFlow<LiveHrObservation?>(null)
    val observation: StateFlow<LiveHrObservation?> = _observation.asStateFlow()

    @Synchronized
    fun begin(link: Any, address: String) {
        this.link = link
        token = LinkToken(++generation, address)
        _observation.value = null
    }

    @Synchronized
    fun tokenFor(link: Any): LinkToken? = if (this.link === link) token else null

    @Synchronized
    fun clear() {
        link = null
        token = null
        _observation.value = null
    }

    @Synchronized
    fun record(
        arrivalToken: LinkToken?,
        bpm: Int,
        receivedElapsedMs: Long,
        replayedOffload: Boolean,
        connectedAddress: String,
    ) {
        val active = token ?: return
        if (arrivalToken !== active || !active.address.equals(connectedAddress, ignoreCase = true) ||
            !isGenuineLiveHr(bpm, replayedOffload) || receivedElapsedMs < 0L
        ) return
        // Legacy binder callbacks can overlap. Do not replace newer arrival evidence with an older one.
        if (receivedElapsedMs < (_observation.value?.receivedElapsedMs ?: 0L)) return
        _observation.value = LiveHrObservation(bpm, receivedElapsedMs, active.generation, active.address)
    }
}
