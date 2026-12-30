package com.noop.ui

import com.noop.ble.LiveHrObservation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceHeartbeatHaloPolicyTest {
    private val sample = LiveHrObservation(75, 1_000L, 1L, "synthetic-device")

    @Test fun freshReceiptExpiresAtFiveSeconds() {
        assertEquals(5_000L, DeviceHeartbeatHaloPolicy.remainingMs(sample, "synthetic-device", true, true, 1_000L))
        assertEquals(1L, DeviceHeartbeatHaloPolicy.remainingMs(sample, "synthetic-device", true, true, 5_999L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample, "synthetic-device", true, true, 6_000L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample, "synthetic-device", true, true, 999L))
    }

    @Test fun sameBpmNewPacketRenewsExpiry() {
        val refreshed = sample.copy(receivedElapsedMs = 5_000L)
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample, "synthetic-device", true, true, 6_000L))
        assertEquals(4_000L, DeviceHeartbeatHaloPolicy.remainingMs(refreshed, "synthetic-device", true, true, 6_000L))
    }

    @Test fun hidesForOtherSourceOrMissingConnection() {
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(null, "synthetic-device", true, true, 1_000L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample, "other", true, true, 1_000L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample, null, true, true, 1_000L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample, "synthetic-device", false, true, 1_000L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample, "synthetic-device", true, false, 1_000L))
        assertEquals(5_000L, DeviceHeartbeatHaloPolicy.remainingMs(sample, "SYNTHETIC-DEVICE", true, true, 1_000L))
    }

    @Test fun rejectsInvalidValuesAndClock() {
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample.copy(bpm = 0), "synthetic-device", true, true, 1_000L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample.copy(bpm = 221), "synthetic-device", true, true, 1_000L))
        assertNull(DeviceHeartbeatHaloPolicy.remainingMs(sample.copy(receivedElapsedMs = -1L), "synthetic-device", true, true, 1_000L))
    }

    @Test fun cadenceFollowsBpmButCapsVeryFastMotion() {
        assertEquals(1_000, DeviceHeartbeatHaloPolicy.periodMs(60))
        assertEquals(800, DeviceHeartbeatHaloPolicy.periodMs(75))
        assertEquals(500, DeviceHeartbeatHaloPolicy.periodMs(120))
        assertEquals(400, DeviceHeartbeatHaloPolicy.periodMs(220))
    }
}
