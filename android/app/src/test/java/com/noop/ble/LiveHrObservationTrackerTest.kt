package com.noop.ble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveHrObservationTrackerTest {
    private val tracker = LiveHrObservationTracker()
    private val link = Any()
    private val address = "synthetic-device"

    @Test fun noHeartbeatUntilARealPacketArrives() {
        assertNull(tracker.observation.value)
        tracker.begin(link, address)
        assertNull(tracker.observation.value)
        tracker.record(null, 72, 1000L, false, address)
        assertNull(tracker.observation.value)
    }

    @Test fun repeatedBpmRefreshesMonotonicReceiptEvidence() {
        tracker.begin(link, address)
        val token = tracker.tokenFor(link)
        tracker.record(token, 72, 1000L, false, address)
        val first = requireNotNull(tracker.observation.value)
        tracker.record(token, 72, 2000L, false, address)
        val second = requireNotNull(tracker.observation.value)
        assertEquals(72, second.bpm)
        assertEquals(2000L, second.receivedElapsedMs)
        assertEquals(first.linkGeneration, second.linkGeneration)
        assertNotEquals(first, second)
    }

    @Test fun replayInvalidAndDifferentAddressCannotRefreshEvidence() {
        tracker.begin(link, address)
        val token = tracker.tokenFor(link)
        tracker.record(token, 72, 1000L, false, address)
        val first = tracker.observation.value
        tracker.record(token, 85, 2000L, true, address)
        tracker.record(token, 0, 3000L, false, address)
        tracker.record(token, 221, 4000L, false, address)
        tracker.record(token, 90, 5000L, false, "other-device")
        tracker.record(token, 90, -1L, false, address)
        assertEquals(first, tracker.observation.value)
    }

    @Test fun resetAndReconnectRejectOldCallbacksEvenForSameDevice() {
        tracker.begin(link, address)
        val old = tracker.tokenFor(link)
        tracker.record(old, 72, 1000L, false, address)
        val first = requireNotNull(tracker.observation.value)
        tracker.clear()
        assertNull(tracker.observation.value)
        tracker.record(old, 72, 2000L, false, address)
        assertNull(tracker.observation.value)
        val next = Any()
        tracker.begin(next, address)
        assertNull(tracker.tokenFor(link))
        tracker.record(old, 72, 3000L, false, address)
        assertNull(tracker.observation.value)
        tracker.record(tracker.tokenFor(next), 73, 4000L, false, address)
        val latest = requireNotNull(tracker.observation.value)
        assertNotEquals(first.linkGeneration, latest.linkGeneration)
        assertEquals(73, latest.bpm)
    }

    @Test fun sourceSwitchAndOutOfOrderCallbacksCannotRelabelOrRegress() {
        tracker.begin(link, address)
        val old = tracker.tokenFor(link)
        tracker.record(old, 72, 1000L, false, address)
        val next = Any()
        tracker.begin(next, "other-device")
        assertNull(tracker.observation.value)
        val current = tracker.tokenFor(next)
        tracker.record(old, 72, 2000L, false, "other-device")
        assertNull(tracker.observation.value)
        tracker.record(current, 84, 4000L, false, "other-device")
        val latest = requireNotNull(tracker.observation.value)
        tracker.record(current, 80, 3000L, false, "other-device")
        assertEquals(latest, tracker.observation.value)
        assertEquals("other-device", latest.deviceAddress)
    }
}
