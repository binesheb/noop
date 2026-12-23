package com.noop.ble

/** Snapshot of the inputs to battery notification evaluation, not proof of sample ownership. */
internal data class BatteryAlertReading(
    val deviceId: String?,
    val pct: Int?,
    val charging: Boolean?,
    val isWhoop: Boolean,
)

/**
 * Throttle repeat evaluation during live HR streaming. Persisted notification policy remains the
 * authority for once-per-crossing delivery. A bounded refresh gives permission changes and failed
 * delivery another chance even if the percentage and charging state remain unchanged.
 */
internal class BatteryAlertEvaluationGate {
    private var previous: BatteryAlertReading? = null
    private var previousMs: Long = 0

    fun shouldEvaluate(reading: BatteryAlertReading, enabled: Boolean, nowMs: Long): Boolean {
        if (!enabled || reading.pct == null) {
            previous = null
            return false
        }
        if (previous == reading && nowMs >= previousMs && nowMs - previousMs < REFRESH_MS) return false
        previous = reading
        previousMs = nowMs
        return true
    }

    private companion object {
        const val REFRESH_MS = 60_000L
    }
}
