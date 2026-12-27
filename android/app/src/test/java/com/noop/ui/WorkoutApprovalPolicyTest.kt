package com.noop.ui

import com.noop.analytics.AutoWorkoutDetector
import org.junit.Assert.*
import org.junit.Test

class WorkoutApprovalPolicyTest {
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
}
