package com.noop.ui

import com.noop.analytics.AutoWorkoutDetector

// Android presentation state only; neither a workout row nor part of cross-platform backups.
internal enum class ApprovalStatus { PENDING, APPROVED, REJECTED, ALREADY_RECORDED }

internal data class WorkoutApproval(
    val deviceId: String,
    val candidate: AutoWorkoutDetector.DetectedWorkout,
    val status: ApprovalStatus = ApprovalStatus.PENDING,
    val sport: String = "Workout",
    val startSec: Long = candidate.startSec,
    val endSec: Long = candidate.endSec,
    val decidedSec: Long? = null,
) {
    val id: String get() = AutoWorkoutPrefs.token(candidate)
}

internal object WorkoutApprovalPolicy {
    // Closed intervals match the detector's saved-window exclusion (touching ends count).
    fun overlaps(aStart: Long, aEnd: Long, bStart: Long, bEnd: Long): Boolean =
        aStart <= bEnd && bStart <= aEnd

    fun enqueue(
        existing: List<WorkoutApproval>,
        deviceId: String,
        detected: List<AutoWorkoutDetector.DetectedWorkout>,
    ): List<WorkoutApproval> {
        val result = existing.toMutableList()
        for (candidate in detected.sortedByDescending { it.startSec }) {
            if (candidate.startSec <= 0 || candidate.endSec <= candidate.startSec) continue
            if (result.any {
                    overlaps(candidate.startSec, candidate.endSec, it.candidate.startSec, it.candidate.endSec) ||
                        overlaps(candidate.startSec, candidate.endSec, it.startSec, it.endSec)
                }) continue
            result.add(WorkoutApproval(deviceId, candidate))
        }
        return result
    }

    fun decide(
        entries: List<WorkoutApproval>, id: String, status: ApprovalStatus,
        sport: String, start: Long, end: Long, now: Long,
    ): List<WorkoutApproval> = entries.map {
        if (it.id != id || it.status != ApprovalStatus.PENDING || status == ApprovalStatus.PENDING) it
        else it.copy(status = status, sport = sport, startSec = start, endSec = end, decidedSec = now)
    }
}
