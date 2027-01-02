package com.noop.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The live-HR hero's 1 Hz sampling tick (#941, ryanbr). The old buffer appended on VALUE CHANGE, and
 * the smoothed bpm StateFlow conflates duplicates, so a steady heart rate banked zero points and the
 * time-axis chart drew a phantom ramp across the quiet stretch. The clock tick banks the latest value
 * every second through [appendLiveHrSample]; these tests pin the tick's guard + cap contract:
 *  - nothing banked while there's no reading (null stops the buffer, it never flat-lines a dead value),
 *  - the 30..220 physiological range guard (same bounds the on-change append used),
 *  - the rolling cap drops the OLDEST sample, so 180 samples at 1 Hz is a strict ~3 minutes.
 *
 * LIFECYCLE CONTRACT (data-honesty, not unit-testable here since it lives in the Compose effect): the
 * sampling loop in HealthScreen runs inside `lifecycleOwner.lifecycle.repeatOnLifecycle(STARTED)`, so it
 * only ticks while the UI is at least STARTED. Its inputs (bpm/live) are collected with
 * collectAsStateWithLifecycle, which STOPS at ON_STOP; without the gate the loop would keep banking the
 * frozen last value once a second with real timestamps while backgrounded (the BLE foreground service
 * holds the process alive), fabricating a flat trace - and persisting it if the strap dropped meanwhile.
 * The gate suspends banking exactly when the inputs freeze and resumes it when fresh state flows again,
 * matching iOS, whose timer suspends when backgrounded. [appendLiveHrSample] therefore only ever runs
 * against a LIVE (foreground) reading, which is what the guards below assume.
 */
class LiveHrSamplingTest {

    private fun buf(vararg bpm: Int): MutableList<LiveHrSample> =
        bpm.mapIndexed { i, v -> LiveHrSample(timeMs = i * 1000L, bpm = v.toDouble()) }.toMutableList()

    // ── presence + range guard ──────────────────────────────────────────────────

    @Test fun nullReadingBanksNothing() {
        val history = buf(72)
        appendLiveHrSample(history, bpm = null, timeMs = 5_000L)
        assertEquals(1, history.size)
    }

    @Test fun outOfRangeReadingsAreRejected() {
        val history = buf()
        appendLiveHrSample(history, bpm = 29, timeMs = 1_000L)
        appendLiveHrSample(history, bpm = 221, timeMs = 2_000L)
        assertTrue(history.isEmpty())
    }

    @Test fun rangeBoundsAreInclusive() {
        val history = buf()
        appendLiveHrSample(history, bpm = 30, timeMs = 1_000L)
        appendLiveHrSample(history, bpm = 220, timeMs = 2_000L)
        assertEquals(2, history.size)
        assertEquals(30.0, history[0].bpm, 0.0)
        assertEquals(220.0, history[1].bpm, 0.0)
    }

    @Test fun sampleCarriesTheTickTimestamp() {
        val history = buf()
        appendLiveHrSample(history, bpm = 72, timeMs = 123_456L)
        assertEquals(123_456L, history.single().timeMs)
    }

    @Test fun whoopFreshnessGatesRetainedValuesAndChartSampling() {
        val history = buf()
        val observation = com.noop.ble.LiveHrObservation(73, 1000L, 1L, "AA")
        fun tick(now: Long, address: String, connected: Boolean, current: com.noop.ble.LiveHrObservation?) {
            val fresh = current?.bpm?.takeIf {
                DeviceHeartbeatHaloPolicy.remainingMs(current, address, true, connected, now) != null
            }
            appendLiveHrSample(history, healthMonitorLiveBpm(true, 72, fresh), now)
        }
        tick(1000L, "AA", true, observation)
        tick(5999L, "AA", true, observation)
        tick(6000L, "AA", true, observation) // exact stale boundary
        tick(6001L, "BB", true, observation.copy(receivedElapsedMs = 6000L))
        tick(6002L, "AA", false, observation.copy(receivedElapsedMs = 6000L))
        tick(6003L, "AA", true, observation.copy(receivedElapsedMs = 6003L))
        assertEquals(listOf(1000L, 5999L, 6003L), history.map { it.timeMs })
        assertTrue(history.all { it.bpm == 72.0 })
        assertEquals(null, healthMonitorLiveBpm(true, 72, null))
        assertEquals(null, healthMonitorLiveBpm(true, 72, 221))
        assertEquals(73, healthMonitorLiveBpm(true, null, 73))
        assertEquals(73, healthMonitorLiveBpm(true, 222, 73))
        assertEquals(72, healthMonitorLiveBpm(false, 72, null))
    }

    @Test fun chartSegmentsLeaveKnownGapsWithoutDiscardingReadings() {
        val history = buf()
        val continuity = LiveHrSamplingContinuity()
        continuity.tick(history, 65, 1000L)
        continuity.tick(history, 65, 2000L)
        continuity.tick(history, null, 3000L)
        continuity.tick(history, 67, 4000L)
        continuity.tick(history, 29, 5000L)
        continuity.tick(history, 68, 6000L)
        continuity.tick(history, 69, 7000L)
        // A new lifecycle session starts a new segment even with a valid first reading.
        LiveHrSamplingContinuity().tick(history, 70, 8000L)
        assertEquals(
            listOf(listOf(1000L, 2000L), listOf(4000L), listOf(6000L, 7000L), listOf(8000L)),
            liveHrChartSegments(history).map { segment -> segment.map { it.timeMs } },
        )
        assertEquals(history, liveHrChartSegments(history).flatten())
        assertEquals(emptyList<List<LiveHrSample>>(), liveHrChartSegments(emptyList()))
    }

    @Test fun chartSegmentsPreserveRollingCapAndUninterruptedTrace() {
        val history = buf()
        val continuity = LiveHrSamplingContinuity()
        repeat(200) { continuity.tick(history, 72, it * 1000L) }
        assertEquals(LIVE_HR_BUFFER_CAP, history.size)
        assertEquals(1, liveHrChartSegments(history).size)
        assertEquals(20_000L, history.first().timeMs)
        continuity.tick(history, null, 200_000L)
        continuity.tick(history, 73, 201_000L)
        assertEquals(LIVE_HR_BUFFER_CAP, history.size)
        assertEquals(listOf(179, 1), liveHrChartSegments(history).map { it.size })
    }

    // ── steady HR keeps banking (the #941 point) ────────────────────────────────

    @Test fun repeatedIdenticalValuesEachBankASample() {
        val history = buf()
        appendLiveHrSample(history, bpm = 65, timeMs = 1_000L)
        appendLiveHrSample(history, bpm = 65, timeMs = 2_000L)
        appendLiveHrSample(history, bpm = 65, timeMs = 3_000L)
        assertEquals(3, history.size)
        assertEquals(listOf(1_000L, 2_000L, 3_000L), history.map { it.timeMs })
    }

    // ── rolling cap ─────────────────────────────────────────────────────────────

    @Test fun capDropsTheOldestSample() {
        val history = buf()
        appendLiveHrSample(history, bpm = 60, timeMs = 0L, cap = 3)
        appendLiveHrSample(history, bpm = 61, timeMs = 1_000L, cap = 3)
        appendLiveHrSample(history, bpm = 62, timeMs = 2_000L, cap = 3)
        appendLiveHrSample(history, bpm = 63, timeMs = 3_000L, cap = 3)
        assertEquals(3, history.size)
        assertEquals(listOf(61.0, 62.0, 63.0), history.map { it.bpm })
    }

    @Test fun defaultCapIsThreeMinutesAtOneHz() {
        assertEquals(180, LIVE_HR_BUFFER_CAP)
        val history = buf()
        repeat(200) { appendLiveHrSample(history, bpm = 70, timeMs = it * 1000L) }
        assertEquals(180, history.size)
        // The oldest 20 ticks fell off the front.
        assertEquals(20_000L, history.first().timeMs)
    }
}
