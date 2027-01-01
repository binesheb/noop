package com.noop.ui

import com.noop.analytics.AutoWorkoutDetector
import kotlinx.coroutines.sync.Mutex

// Android presentation state only; neither a workout row nor part of cross-platform backups.
internal const val GENERIC_APPROVAL_SPORT = "Workout"

internal enum class ApprovalStatus { PENDING, APPROVED, REJECTED, ALREADY_RECORDED }

internal data class WorkoutApproval(
    val deviceId: String,
    val candidate: AutoWorkoutDetector.DetectedWorkout,
    val status: ApprovalStatus = ApprovalStatus.PENDING,
    val sport: String = GENERIC_APPROVAL_SPORT,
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


// UI-only snapshot: Later advances this session without changing the durable journal.
internal object WorkoutReviewSession {
    fun pendingIds(entries: List<WorkoutApproval>): List<String> =
        entries.filter { it.status == ApprovalStatus.PENDING }.sortedByDescending { it.startSec }.map { it.id }

    fun nextIndex(ids: List<String>, from: Int, entries: List<WorkoutApproval>): Int {
        val pending = entries.filter { it.status == ApprovalStatus.PENDING }.map { it.id }.toSet()
        return (from.coerceAtLeast(0) until ids.size).firstOrNull { ids[it] in pending } ?: ids.size
    }
}

internal enum class DiscoveryStage {
    PREPARING, ANALYSING, CHECKING_SAVED, IDENTIFYING, COMPLETE, ERROR;

    val isRunning: Boolean get() = this != COMPLETE && this != ERROR
}

internal data class DiscoveryProgress(val stage: DiscoveryStage = DiscoveryStage.COMPLETE) {
    val canRetry: Boolean get() = stage == DiscoveryStage.ERROR

    // Late callbacks from a disabled/cancelled scan must not resurrect its progress.
    fun advance(next: DiscoveryStage): DiscoveryProgress =
        if (stage.isRunning) copy(stage = next) else this

    fun dismissError(): DiscoveryProgress =
        if (stage == DiscoveryStage.ERROR) DiscoveryProgress() else this
}

/** At most one explicit retry may wait for or run the existing serialized scan. */
internal class DiscoveryRetryGate {
    private val retry = Mutex()

    suspend fun runIfIdle(action: suspend () -> Unit) {
        if (!retry.tryLock()) return
        try {
            action()
        } finally {
            retry.unlock()
        }
    }
}
