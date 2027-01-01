package com.noop.ui

import com.noop.ble.LiveHrObservation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneHeartbeatHapticsTest {
    private val sample = LiveHrObservation(75, 1_000L, 1L, "synthetic")
    private fun period(bpm: Int, now: Long = 1_000L, allowed: Boolean = true) =
        PhoneHeartbeatPolicy.periodFor(sample.copy(bpm = bpm), "synthetic", true, true, now, allowed)

    @Test fun cadenceAndPulseEnvelope() {
        assertEquals(2_000L, period(30))
        assertEquals(800L, period(75))
        assertEquals(500L, period(120))
        assertEquals(272L, period(220))
        assertEquals(PhoneHeartbeatPolicy.PAIR_MS, PhoneHeartbeatPolicy.timings.sum())
        assertEquals(PhoneHeartbeatPolicy.timings.size, PhoneHeartbeatPolicy.amplitudes.size)
        assertTrue(PhoneHeartbeatPolicy.amplitudes.all { it in 0..64 })
        assertTrue(PhoneHeartbeatPolicy.PAIR_MS < period(220)!!)
    }

    @Test fun everyUiEligibilityGateMustPassAndNewConnectionRequiresNewOptIn() {
        assertTrue(PhoneHeartbeatPolicy.canEnable(75, true, true, true, true, false, false, true))
        val gates = listOf(
            PhoneHeartbeatPolicy.canEnable(null, true, true, true, true, false, false, true),
            PhoneHeartbeatPolicy.canEnable(75, false, true, true, true, false, false, true),
            PhoneHeartbeatPolicy.canEnable(75, true, false, true, true, false, false, true),
            PhoneHeartbeatPolicy.canEnable(75, true, true, false, true, false, false, true),
            PhoneHeartbeatPolicy.canEnable(75, true, true, true, false, false, false, true),
            PhoneHeartbeatPolicy.canEnable(75, true, true, true, true, true, false, true),
            PhoneHeartbeatPolicy.canEnable(75, true, true, true, true, false, true, true),
            PhoneHeartbeatPolicy.canEnable(75, true, true, true, true, false, false, false),
        )
        assertTrue(gates.none { it })
        assertTrue(PhoneHeartbeatPolicy.sameLink(sample, sample.copy(bpm = 90, receivedElapsedMs = 2_000L)))
        assertTrue(!PhoneHeartbeatPolicy.sameLink(sample, sample.copy(linkGeneration = 2L)))
        assertTrue(!PhoneHeartbeatPolicy.sameLink(sample, sample.copy(deviceAddress = "other")))
        assertTrue(!PhoneHeartbeatPolicy.sameLink(sample, null))
    }

    @Test fun staleMissingWrongSourceAndDisabledNeverStart() {
        assertNull(period(75, allowed = false))
        assertNull(period(75, now = 6_000L))
        assertNull(period(75, now = 5_877L)) // No complete pair remains before expiry.
        assertEquals(800L, period(75, now = 5_876L))
        assertNull(period(29))
        assertNull(period(221))
        assertNull(PhoneHeartbeatPolicy.periodFor(null, "synthetic", true, true, 1_000L, true))
        assertNull(PhoneHeartbeatPolicy.periodFor(sample, "wrong", true, true, 1_000L, true))
        assertNull(PhoneHeartbeatPolicy.periodFor(sample, "synthetic", false, true, 1_000L, true))
        assertNull(PhoneHeartbeatPolicy.periodFor(sample, "synthetic", true, false, 1_000L, true))
    }

    @Test fun rateChangesAtNextPairWithoutRestartingTheCycle() = runTest {
        val starts = mutableListOf<Long>()
        var period: Long? = 800L
        var cancelled = 0
        val job = launch {
            runPhoneHeartbeatLoop({ testScheduler.currentTime }, { period },
                { starts.add(testScheduler.currentTime); true }, { cancelled++ })
        }
        runCurrent()
        advanceTimeBy(400)
        period = 500L
        advanceTimeBy(400)
        runCurrent()
        advanceTimeBy(500)
        runCurrent()
        assertEquals(listOf(0L, 800L, 1300L), starts)
        period = null
        advanceTimeBy(500)
        runCurrent()
        assertTrue(job.isCompleted)
        assertEquals(0, cancelled) // Finite last pair already ended.
    }

    @Test fun cancellationStopsAnInFlightPairAndNeverSchedulesAnother() = runTest {
        var starts = 0
        var cancelled = 0
        val job = launch {
            runPhoneHeartbeatLoop({ testScheduler.currentTime }, { 800L },
                { starts++; true }, { cancelled++ })
        }
        runCurrent()
        advanceTimeBy(50)
        job.cancel()
        runCurrent()
        advanceTimeBy(10_000)
        assertEquals(1, starts)
        assertEquals(1, cancelled)
    }

    @Test fun unavailableOrFailedActuatorNeverRepeatsOrCancelsOtherVibration() = runTest {
        var attempts = 0
        var cancels = 0
        runPhoneHeartbeatLoop({ testScheduler.currentTime }, { null }, { attempts++; true }, { cancels++ })
        runPhoneHeartbeatLoop({ testScheduler.currentTime }, { 800L }, { attempts++; false }, { cancels++ })
        assertEquals(1, attempts)
        assertEquals(0, cancels)
    }
}
