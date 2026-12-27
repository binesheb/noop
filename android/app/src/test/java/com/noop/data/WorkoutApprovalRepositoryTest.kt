package com.noop.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Proxy

class WorkoutApprovalRepositoryTest {
    private fun row(start: Long, end: Long, source: String = "manual") =
        WorkoutRow(deviceId = "my-whoop", startTs = start, endTs = end, sport = "Walking", source = source)

    @Test fun existingWorkoutStartingBeforeCandidateCannotBeOverwritten() = runBlocking {
        val stored = mutableListOf(row(100, 1000, "health-connect"))
        val repo = repository(stored)
        assertFalse(repo.saveApprovedWorkoutIfNew(row(500, 900), 500, 900))
        assertEquals(1, stored.size)
    }

    @Test fun originalWindowIsCheckedAfterEditingAndRepeatIsIdempotent() = runBlocking {
        val stored = mutableListOf(row(100, 1000))
        val repo = repository(stored)
        assertFalse(repo.saveApprovedWorkoutIfNew(row(2000, 3000), 500, 900))
        assertTrue(repo.saveApprovedWorkoutIfNew(row(2000, 3000), 2000, 3000))
        assertFalse(repo.saveApprovedWorkoutIfNew(row(2000, 3000), 2000, 3000))
        assertEquals(2, stored.size)
    }

    @Suppress("UNCHECKED_CAST")
    private fun repository(stored: MutableList<WorkoutRow>): WhoopRepository {
        var inTransaction = false
        val dao = Proxy.newProxyInstance(WhoopDao::class.java.classLoader, arrayOf(WhoopDao::class.java)) { _, method, args ->
            check(inTransaction)
            when (method.name) {
                "pairedDevices" -> emptyList<Any>()
                "overlappingApprovalWorkouts" -> {
                    val from = args[1] as Long
                    val to = args[2] as Long
                    stored.filter { it.startTs <= to && it.endTs >= from }
                }
                "upsertWorkouts" -> { stored.addAll(args[0] as List<WorkoutRow>); Unit }
                else -> error("Unexpected DAO call: ${method.name}")
            }
        } as WhoopDao
        return WhoopRepository(dao, object : WhoopRepository.Transactor {
            override suspend fun <R> run(block: suspend () -> R): R {
                inTransaction = true
                try { return block() } finally { inTransaction = false }
            }
        })
    }
}
