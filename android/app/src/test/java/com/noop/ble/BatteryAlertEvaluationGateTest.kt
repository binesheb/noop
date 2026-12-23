package com.noop.ble

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatteryAlertEvaluationGateTest {
    private val whoop = BatteryAlertReading("whoop-a", 15, false, true)

    @Test
    fun suppressesUnchangedLiveHeartRateTicksButRetriesAfterOneMinute() {
        val gate = BatteryAlertEvaluationGate()
        assertTrue(gate.shouldEvaluate(whoop, true, 0))
        for (ms in 1000L..59_000L step 1000L) {
            assertFalse(gate.shouldEvaluate(whoop, true, ms))
        }
        assertTrue(gate.shouldEvaluate(whoop, true, 60_000))
        assertFalse(gate.shouldEvaluate(whoop, true, 61_000))
    }

    @Test
    fun evaluatesPercentageChargingAndSourceTransitionsImmediately() {
        val gate = BatteryAlertEvaluationGate()
        assertTrue(gate.shouldEvaluate(whoop, true, 0))
        val changedPct = whoop.copy(pct = 14)
        assertTrue(gate.shouldEvaluate(changedPct, true, 1))
        val charging = changedPct.copy(charging = true)
        assertTrue(gate.shouldEvaluate(charging, true, 2))
        val other = charging.copy(deviceId = "whoop-b")
        assertTrue(gate.shouldEvaluate(other, true, 3))
        assertFalse(gate.shouldEvaluate(other, true, 4))
        assertTrue(gate.shouldEvaluate(other.copy(deviceId = "ring-a", isWhoop = false), true, 5))
    }

    @Test
    fun disablingOrMissingBatteryRearmsEvaluationWithoutPosting() {
        val gate = BatteryAlertEvaluationGate()
        assertTrue(gate.shouldEvaluate(whoop, true, 0))
        assertFalse(gate.shouldEvaluate(whoop, false, 1))
        assertTrue(gate.shouldEvaluate(whoop, true, 2))
        assertFalse(gate.shouldEvaluate(whoop.copy(pct = null), true, 3))
        assertTrue(gate.shouldEvaluate(whoop, true, 4))
    }

    @Test
    fun clockResetDoesNotStarveEvaluation() {
        val gate = BatteryAlertEvaluationGate()
        assertTrue(gate.shouldEvaluate(whoop, true, 1000))
        assertTrue(gate.shouldEvaluate(whoop, true, 0))
    }
}
