package com.noop.ui

import com.noop.analytics.AutoWorkoutDetector
import org.junit.Assert.*
import org.junit.Test

class WorkoutApprovalPolicyTest {
    @Test fun workoutDiscoveryOnlyShowsInlineWhileRunningAndEligible() {
        val running = listOf(
            DiscoveryStage.PREPARING, DiscoveryStage.ANALYSING,
            DiscoveryStage.CHECKING_SAVED, DiscoveryStage.IDENTIFYING,
        )
        for (stage in DiscoveryStage.entries) {
            val visible = DiscoveryProgress(stage = stage, visible = true)
            val expected = if (stage in running) WorkoutDiscoveryPresentation.INLINE
                else WorkoutDiscoveryPresentation.TERMINAL
            assertEquals(expected, WorkoutDiscoveryPresentation.resolve(visible, canPresent = true))
            assertEquals(WorkoutDiscoveryPresentation.HIDDEN,
                WorkoutDiscoveryPresentation.resolve(visible, canPresent = false))
            assertEquals(WorkoutDiscoveryPresentation.HIDDEN,
                WorkoutDiscoveryPresentation.resolve(visible.copy(visible = false), canPresent = true))
        }
    }

    private fun candidate(start: Long, end: Long) =
        AutoWorkoutDetector.DetectedWorkout(start, end, 120, 150, ((end - start) / 60).toInt())

    @Test fun multipleDistinctCandidatesStayPendingWithoutSaving() {
        val first = WorkoutApprovalPolicy.enqueue(emptyList(), "strap", listOf(candidate(100, 900), candidate(1000, 1900)))
        assertEquals(2, first.size)
        assertTrue(first.all { it.status == ApprovalStatus.PENDING && it.decidedSec == null })
        assertEquals(first, WorkoutApprovalPolicy.enqueue(first, "repaired-strap", listOf(candidate(101, 902))))
    }

    @Test fun rejectionIsTerminalAndSuppressesOverlappingRedetection() {
        val first = WorkoutApprovalPolicy.enqueue(emptyList(), "strap", listOf(candidate(100, 900)))
        val rejected = WorkoutApprovalPolicy.decide(first, first.single().id, ApprovalStatus.REJECTED, "Workout", 100, 900, 1000)
        assertEquals(ApprovalStatus.REJECTED, rejected.single().status)
        assertEquals(1000L, rejected.single().decidedSec)
        assertEquals(rejected, WorkoutApprovalPolicy.enqueue(rejected, "strap", listOf(candidate(90, 910))))
        assertEquals(rejected, WorkoutApprovalPolicy.decide(rejected, first.single().id, ApprovalStatus.APPROVED, "Walking", 100, 900, 2000))
    }

    @Test fun editedApprovalPreservesOriginalAndSuppressesBothWindows() {
        val first = WorkoutApprovalPolicy.enqueue(emptyList(), "strap", listOf(candidate(100, 900)))
        val approved = WorkoutApprovalPolicy.decide(first, first.single().id, ApprovalStatus.APPROVED, "Walking", 500, 1500, 2000)
        val record = approved.single()
        assertEquals(100L, record.candidate.startSec)
        assertEquals(500L, record.startSec)
        assertEquals("Walking", record.sport)
        assertEquals(approved, WorkoutApprovalPolicy.enqueue(approved, "strap", listOf(candidate(1200, 2000))))
        assertEquals(2, WorkoutApprovalPolicy.enqueue(approved, "strap", listOf(candidate(1501, 2300))).size)
    }

    @Test fun invalidSpansAndRepeatedActionsDoNotCreateEntries() {
        assertTrue(WorkoutApprovalPolicy.enqueue(emptyList(), "strap", listOf(candidate(100, 100), candidate(0, 900))).isEmpty())
        val pending = WorkoutApprovalPolicy.enqueue(emptyList(), "strap", listOf(candidate(100, 900)))
        assertEquals(pending, WorkoutApprovalPolicy.decide(pending, "missing", ApprovalStatus.APPROVED, "Workout", 100, 900, 1000))
    }

    @Test fun reviewSessionAdvancesAndDeferredRecordsRemainPending() {
        val entries = WorkoutApprovalPolicy.enqueue(emptyList(), "strap",
            listOf(candidate(100, 900), candidate(1000, 1900), candidate(2000, 2900)))
        val ids = WorkoutReviewSession.pendingIds(entries)
        assertEquals(3, ids.size)
        assertEquals(0, WorkoutReviewSession.nextIndex(ids, 0, entries))
        // Later only changes the session cursor.
        assertEquals(1, WorkoutReviewSession.nextIndex(ids, 1, entries))
        val decided = WorkoutApprovalPolicy.decide(entries, ids[1], ApprovalStatus.REJECTED, "Workout", 1000, 1900, 3000)
        assertEquals(2, WorkoutReviewSession.nextIndex(ids, 1, decided))
        assertEquals(3, WorkoutReviewSession.nextIndex(ids, 3, decided))
        assertEquals(listOf(ids[0], ids[2]), WorkoutReviewSession.pendingIds(decided))
    }

    @Test fun reviewSnapshotSkipsRacingDecisionsAndDoesNotLoopIntoNewCandidates() {
        val initial = WorkoutApprovalPolicy.enqueue(emptyList(), "strap", listOf(candidate(100, 900)))
        val ids = WorkoutReviewSession.pendingIds(initial)
        val decided = WorkoutApprovalPolicy.decide(initial, ids.single(), ApprovalStatus.APPROVED, "Workout", 100, 900, 3000)
        val newer = WorkoutApprovalPolicy.enqueue(decided, "strap", listOf(candidate(4000, 5000)))
        assertEquals(ids.size, WorkoutReviewSession.nextIndex(ids, 0, newer))
        assertEquals(1, WorkoutReviewSession.pendingIds(newer).size)
        assertEquals(0, WorkoutReviewSession.nextIndex(emptyList(), 0, emptyList()))
    }
}
