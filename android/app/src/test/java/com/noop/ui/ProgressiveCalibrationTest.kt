package com.noop.ui

import com.noop.analytics.BaselineStatus
import com.noop.analytics.Baselines
import com.noop.analytics.ChargeBaselines
import com.noop.data.DailyMetric
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.*
import org.junit.Test

class ProgressiveCalibrationTest {
    private val anchor = "2026-12-20"
    private fun row(day: String, hrv: Double? = null, rhr: Int? = null, resp: Double? = null,
                    spo2: Double? = null, skin: Double? = null, dev: Double? = null) =
        DailyMetric(deviceId = "my-whoop-noop", day = day, avgHrv = hrv, restingHr = rhr,
            respRateBpm = resp, spo2Pct = spo2, skinTempC = skin, skinTempDevC = dev)

    @Test fun measuredVitalsDoNotRequireARecoveryScore() {
        val own = row(anchor, hrv = 52.0, rhr = 60)
        val prior = row("2026-12-19", hrv = 35.0, resp = 15.0)
        assertNull(own.recovery)
        assertEquals(own, calibrationVitalRow(own, prior, CalibrationVital.HRV, anchor, true))
        assertEquals(own, calibrationVitalRow(own, prior, CalibrationVital.RESTING_HR, anchor, true))
        assertEquals(prior, calibrationVitalRow(own, prior, CalibrationVital.RESPIRATORY, anchor, true))
        assertNull(calibrationVitalRow(own, prior, CalibrationVital.SPO2, anchor, true))
    }

    @Test fun badFutureAndStaleCarriesCannotLookCurrent() {
        val invalid = row(anchor, hrv = Double.NaN, rhr = 0, spo2 = 110.0)
        val fresh = row("2026-12-19", hrv = 42.0)
        assertEquals(fresh, calibrationVitalRow(invalid, fresh, CalibrationVital.HRV, anchor, true))
        assertNull(calibrationVitalRow(invalid, null, CalibrationVital.RESTING_HR, anchor, true))
        assertNull(calibrationVitalRow(invalid, null, CalibrationVital.SPO2, anchor, true))
        assertNull(calibrationVitalRow(null, row("2026-12-12", hrv = 45.0), CalibrationVital.HRV, anchor, true))
        assertNull(calibrationVitalRow(null, row("2026-12-21", hrv = 45.0), CalibrationVital.HRV, anchor, true))
        assertNull(calibrationVitalRow(null, fresh, CalibrationVital.HRV, anchor, false))
        assertEquals(fresh, calibrationVitalRow(fresh, null, CalibrationVital.HRV, anchor, false))
        assertNotNull(calibrationVitalRow(null, row("2026-12-13", hrv = 45.0), CalibrationVital.HRV, anchor, true))
    }

    @Test fun skinTemperatureKeepsValidAbsoluteAndDeviationSeparate() {
        val own = row(anchor, skin = Double.NaN, dev = 0.0)
        val shown = calibrationVitalRow(own, null, CalibrationVital.SKIN_TEMPERATURE, anchor, true)!!
        assertNull(shown.skinTempC)
        assertEquals(0.0, shown.skinTempDevC!!, 0.0)
        val abs = row(anchor, skin = 34.5)
        assertEquals(abs, calibrationVitalRow(abs, null, CalibrationVital.SKIN_TEMPERATURE, anchor, true))
    }

    private fun history(n: Int) = (0 until n).map { i ->
        row(LocalDate.parse(anchor).minusDays((n - 1 - i).toLong()).toString(), hrv = 55.0,
            rhr = if (i % 2 == 0) 60 else null, resp = null)
    }

    @Test fun calibrationCountsAndTargetsUseExistingEngineStates() {
        assertTrue(calibrationMetricProgress(null).isEmpty())
        for (n in listOf(0, 1, 2, 3, 4, 13, 14)) {
            val resolved = ChargeBaselines.resolve(emptyList(), history(n), anchor, 0.0, 0.0)
            val progress = calibrationMetricProgress(resolved)
            val hrv = progress.first()
            assertEquals(n, hrv.state.nValid)
            assertEquals(if (n < 4) BaselineStatus.CALIBRATING else if (n < 14) BaselineStatus.PROVISIONAL else BaselineStatus.TRUSTED, hrv.state.status)
            assertEquals(if (n < 4) Baselines.minNightsSeed else if (n < 14) Baselines.minNightsTrust else null, hrv.nextTarget)
            assertEquals(resolved.restingHR.nValid, progress[1].state.nValid)
            assertEquals(0, progress[2].state.nValid)
        }
    }

    @Test fun importedSeedAndRecalibrationDoNotInventValidNights() {
        val own = listOf(row(anchor, hrv = 55.0))
        val imported = listOf(row("2026-12-17", hrv = 53.0), row("2026-12-18", hrv = 2.0),
            row("2026-12-19", hrv = 54.0), row(anchor, hrv = 56.0))
        val resolved = ChargeBaselines.resolve(imported, own, anchor, 0.0, 0.0)
        val before = calibrationMetricProgress(resolved).first()
        assertEquals(3, before.state.nValid)
        assertEquals(1, before.ownValidNights)
        assertTrue(before.importSeedingWindow)
        val epoch = LocalDate.parse(anchor).atStartOfDay(ZoneOffset.UTC).toEpochSecond().toDouble()
        val after = calibrationMetricProgress(ChargeBaselines.resolve(imported, own, anchor, epoch, epoch)).first()
        assertEquals(1, after.state.nValid)
        assertEquals(BaselineStatus.CALIBRATING, after.state.status)
    }
}
