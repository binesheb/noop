package com.noop.ui

import com.noop.R
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.noop.analytics.AutoWorkoutDetector
import com.noop.analytics.AutoWorkoutDetectorTrace
import com.noop.data.DailyMetric
import com.noop.data.WorkoutRow
import com.noop.ingest.ActivityFileImporter
import com.noop.ingest.LiftingImporter

/** Days of HR history the scan covers — matches the iOS `autoDetectCandidate(daysBack: 2)`. */
private const val AUTO_DETECT_DAYS_BACK = 2L

/**
 * Compose the same saved-workout source set the Workouts screen/Swift `workoutRows()` expose, then apply
 * the shared cross-source duplicate collapse once. The WHOOP arguments are already natural-key-deduped by
 * [com.noop.data.WhoopRepository.workoutsUnion] / `detectedWorkoutsUnion`; this final pass collapses a
 * physical activity mirrored by another provider without hiding distinct sessions.
 */
internal fun mergeAutoDetectSavedRows(
    whoopRows: List<WorkoutRow>,
    computedRows: List<WorkoutRow>,
    appleRows: List<WorkoutRow>,
    healthConnectRows: List<WorkoutRow>,
    liftingRows: List<WorkoutRow>,
    activityFileRows: List<WorkoutRow>,
): List<WorkoutRow> = WorkoutEditing.dedupCrossSource(
    whoopRows + computedRows + appleRows + healthConnectRows + liftingRows + activityFileRows,
)

/** Shadow ground truth is the already-deduped saved set, excluding legacy detector output. */
internal fun autoDetectLabelledSpans(savedRows: List<WorkoutRow>): List<Pair<Long, Long>> =
    savedRows
        .filter { WorkoutEditing.classify(it.source) != WorkoutSource.DETECTED }
        .map { it.startTs to it.endTs }

/** Compare the published baseline with every proposed shadow alternative in stable order. */
internal fun autoDetectShadowPolicies(): List<Double> =
    (AutoWorkoutDetector.shadowSustainedMinutes + AutoWorkoutDetector.minSustainedMin)
        .distinct()
        .sorted()


@Composable
fun AutoWorkoutNudgeCard(viewModel: AppViewModel, days: List<DailyMetric>) {
    val context = LocalContext.current
    val app = context.applicationContext as com.noop.NoopApplication
    val approvals = app.workoutApprovals
    val entries by approvals.entries.collectAsState()
    val enabled = NoopPrefs.autoDetectWorkouts(context)
    LaunchedEffect(days, enabled, viewModel.deviceId) {
        if (enabled) runCatching { WorkoutApprovalWorker.enqueueAfterSync(context.applicationContext) }
    }
    val count = entries.count { it.status == ApprovalStatus.PENDING }
    if (count == 0) return
    NoopCard(tint = Palette.accent) {
        Column {
            Text(uiString(R.string.workout_approval_pending_count, count), style = NoopType.headline, color = Palette.textPrimary)
            Button(onClick = { WorkoutApprovalActivity.open(context) }) {
                Text(uiString(R.string.workout_approval_review))
            }
        }
    }
}

/**
 * Pure read + suggestion path mirroring iOS `Repository.autoDetectCandidate(daysBack:)`. Scans the last
 * [AUTO_DETECT_DAYS_BACK] days of HR, runs the byte-parity detector, excludes saved + dismissed windows,
 * and returns settled surviving candidates (newest first). Never writes anything.
 */
internal suspend fun autoDetectCandidates(
    app: com.noop.NoopApplication,
    deviceId: String,
    days: List<DailyMetric>,
    onStage: (DiscoveryStage) -> Unit = {},
): List<AutoWorkoutDetector.DetectedWorkout> {
    val context = app
    val nowSec = System.currentTimeMillis() / 1000
    val fromSec = nowSec - AUTO_DETECT_DAYS_BACK * 86_400L
    val repo = app.repository

    // #767/#717: read HR over the ACTIVE-strap UNION, not the hardcoded "my-whoop" id. A live-BLE strap
    // banks its raw under its OWN fresh id ("whoop-<uuid>", #908), so a read pinned to "my-whoop" finds
    // NOTHING and auto-detect goes silent — even though sleep/charge (which read the union) keep working.
    // Mirrors iOS Repository.autoDetectCandidate(), which reads the hrSamples(from:to:) union.
    onStage(DiscoveryStage.ANALYSING)
    val hr = repo.hrSamplesUnion(deviceId, fromSec, nowSec, limit = 200_000)
    if (hr.size < 2) return emptyList()

    // Resting HR: most recent nightly RHR in history, else the detector's own default (60). Byte-faithful
    // to iOS `days.last(where: { restingHr != nil })?.restingHr`.
    val restingHr = days.lastOrNull { it.restingHr != null }?.restingHr

    // Exclude EVERY already-saved workout window. The repository unions include the active, canonical and
    // archived WHOOP ids plus all computed siblings; the explicit sources mirror Swift `workoutRows()` and
    // add Android's Health Connect lane. Reusing the product's cross-source collapse prevents mirrored
    // imports from inflating shadow labels while retaining every genuinely distinct activity.
    onStage(DiscoveryStage.CHECKING_SAVED)
    val savedRows = mergeAutoDetectSavedRows(
        whoopRows = repo.workoutsUnion(deviceId, fromSec, nowSec),
        computedRows = repo.detectedWorkoutsUnion(deviceId, fromSec, nowSec),
        appleRows = repo.workouts("apple-health", fromSec, nowSec),
        healthConnectRows = repo.workouts("health-connect", fromSec, nowSec),
        liftingRows = repo.workouts(LiftingImporter.SOURCE_ID, fromSec, nowSec),
        activityFileRows = repo.workouts(ActivityFileImporter.SOURCE_ID, fromSec, nowSec),
    )
    val saved = savedRows.map { it.startTs to it.endTs }

    // Workouts & GPS test mode (Test Centre): when on, run the diagnostic twin which returns the SAME
    // candidates detect(...) does (it reuses detect verbatim) plus the inputs / thresholds / per-window why
    // trace, routed to the .workouts-tagged strap log. Zero-cost when off: one SharedPreferences bool read,
    // and detectTrace is only called on that branch, so the default path runs the untraced detect.
    onStage(DiscoveryStage.IDENTIFYING)
    val candidates = if (com.noop.testcentre.TestCentre.from(context)
            .active(com.noop.testcentre.TestDomain.WORKOUTS)
    ) {
        val (results, trace) = AutoWorkoutDetectorTrace.detectTrace(
            hr = hr,
            restingHR = restingHr,
            gravity = emptyList(),
            savedWorkouts = saved,
            path = "autoDetect",
        )
        for (line in trace) app.ble.externalLog(line, com.noop.testcentre.TestDomain.WORKOUTS)

        // #2187 PR 1: evaluate the published 12-minute baseline plus proposed 10/15 alternatives in SHADOW.
        // Use the exact same detector and inputs as the published 12-minute path, but do not feed either
        // result into the card, persistence, or downstream scoring. Compare against real saved sessions
        // (manual/imported); legacy computed rows are deliberately not labels. Aggregate local log lines
        // are the only output and are emitted only while Workouts Test Centre is explicitly active.
        val labelledSpans = autoDetectLabelledSpans(savedRows)
        for (policy in autoDetectShadowPolicies()) {
            val shadow = AutoWorkoutDetector.detect(
                hr = hr,
                restingHR = restingHr,
                gravity = emptyList(), // preserve the published HR-only input contract in shadow
                savedWorkouts = emptyList(), // labels must remain visible to the comparison
                minimumSustainedMinutes = policy,
            )
            app.ble.externalLog(
                AutoWorkoutDetectorTrace.shadowComparisonLine(
                    policy,
                    shadow,
                    labelledSpans,
                    hrForObservability = hr,
                ),
                com.noop.testcentre.TestDomain.WORKOUTS,
            )
        }
        results
    } else {
        AutoWorkoutDetector.detect(
            hr = hr,
            restingHR = restingHr,
            gravity = emptyList(), // HR-only MVP (matches iOS passing motion: nil)
            savedWorkouts = saved,
        )
    }
    // Honor BOTH historic dismissal stores. The suggestion MVP wrote exact tokens to SharedPreferences;
    // the durable analytics path wrote overlap-aware markers under each computed source. Read both active
    // and archived namespaces so a strap re-pair cannot resurrect a rejected candidate. Card tokens keep
    // their exact-match contract; legacy engine markers keep their half-open interval-overlap contract.
    val legacyDismissed = AutoWorkoutPrefs.dismissed(context)
    val detectedDismissed = repo.dismissedDetectedUnion(deviceId)
        .map { it.startTs to it.endTs }
        .distinct()
    return candidates
        .filterNot { AutoWorkoutPrefs.isDismissed(it, legacyDismissed, detectedDismissed) }
        .filter { it.endSec <= (hr.maxOfOrNull { sample -> sample.ts } ?: nowSec) - AutoWorkoutDetector.mergeGapS }
        .sortedByDescending { it.startSec }
}
