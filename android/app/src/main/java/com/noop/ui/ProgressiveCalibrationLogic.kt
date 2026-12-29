package com.noop.ui

import com.noop.analytics.BaselineState
import com.noop.analytics.BaselineStatus
import com.noop.analytics.Baselines
import com.noop.analytics.ChargeBaselines
import com.noop.data.DailyMetric
import java.time.LocalDate

// Presentation only: no metric bounds, score thresholds, storage or baseline folds are changed.
internal enum class CalibrationVital {
    HRV, RESTING_HR, RESPIRATORY, SPO2, SKIN_TEMPERATURE;

    fun hasReading(row: DailyMetric): Boolean = when (this) {
        HRV -> row.avgHrv?.let { it.isFinite() && it > 0 } == true
        RESTING_HR -> row.restingHr?.let { it > 0 } == true
        RESPIRATORY -> row.respRateBpm?.let { it.isFinite() && it > 0 } == true
        SPO2 -> row.spo2Pct?.let { it.isFinite() && it > 0 && it <= 100 } == true
        SKIN_TEMPERATURE -> row.skinTempC?.let { it.isFinite() && it > 0 } == true ||
            row.skinTempDevC?.isFinite() == true
    }
}

// Existing per-metric candidates are passed separately. Never substitute a recovery-scored row.
internal fun calibrationVitalRow(
    own: DailyMetric?, prior: DailyMetric?, metric: CalibrationVital, anchorDay: String, isToday: Boolean,
): DailyMetric? {
    val anchor = runCatching { LocalDate.parse(anchorDay) }.getOrNull()
    fun dated(row: DailyMetric): LocalDate? = runCatching { LocalDate.parse(row.day) }.getOrNull()
    val current = own?.takeIf { metric.hasReading(it) && dated(it)?.let { date ->
        !isToday || (anchor != null && !date.isAfter(anchor) &&
            !date.isBefore(anchor.minusDays(Baselines.vitalCarryDays.toLong())))
    } == true }
    val carried = if (isToday && anchor != null) prior?.takeIf { row ->
        metric.hasReading(row) && dated(row)?.let { date ->
            date.isBefore(anchor) && !date.isBefore(anchor.minusDays(Baselines.vitalCarryDays.toLong()))
        } == true
    } else null
    val row = current ?: carried ?: return null
    // A valid deviation must not be hidden by an invalid absolute (and vice versa).
    return if (metric == CalibrationVital.SKIN_TEMPERATURE) row.copy(
        skinTempC = row.skinTempC?.takeIf { it.isFinite() && it > 0 },
        skinTempDevC = row.skinTempDevC?.takeIf { it.isFinite() },
    ) else row
}

internal data class CalibrationVitals(
    val hrv: DailyMetric?,
    val restingHR: DailyMetric?,
    val resp: DailyMetric?,
    val spo2: DailyMetric?,
    val skin: DailyMetric?,
    val spo2Estimate: Double? = null,
    val spo2EstimateDay: String? = null,
)

internal data class CalibrationMetricProgress(
    val metric: CalibrationVital,
    val state: BaselineState,
    val ownValidNights: Int,
    val importSeedingWindow: Boolean,
) {
    val nextTarget: Int? get() = when (state.status) {
        BaselineStatus.CALIBRATING -> Baselines.minNightsSeed
        BaselineStatus.PROVISIONAL -> Baselines.minNightsTrust
        BaselineStatus.TRUSTED, BaselineStatus.STALE -> null
    }
}

// Use the resolved engine-facing history and its epoch-aware accepted count. Never count raw rows
// as valid nights, and do not imply that every imported row in the window contributed a measurement.
internal fun calibrationMetricProgress(resolved: ChargeBaselines.Resolved?): List<CalibrationMetricProgress> =
    resolved?.let {
        listOf(
            CalibrationMetricProgress(CalibrationVital.HRV, it.hrv, it.hrvHistory.ownValidNights, it.hrvHistory.seededByImport),
            CalibrationMetricProgress(CalibrationVital.RESTING_HR, it.restingHR, it.restingHRHistory.ownValidNights, it.restingHRHistory.seededByImport),
            CalibrationMetricProgress(CalibrationVital.RESPIRATORY, it.resp, it.respHistory.ownValidNights, it.respHistory.seededByImport),
        )
    }.orEmpty()
