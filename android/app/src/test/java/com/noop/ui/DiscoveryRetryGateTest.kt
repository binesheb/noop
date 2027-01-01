package com.noop.ui

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscoveryRetryGateTest {
    @Test fun repeatedRetryWhileWaitingOrRunningIsNotQueued() = runBlocking {
        val gate = DiscoveryRetryGate()
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        var scans = 0
        val first = launch {
            gate.runIfIdle {
                scans++
                entered.complete(Unit)
                release.await()
            }
        }
        entered.await()
        repeat(5) { gate.runIfIdle { scans++ } }
        assertEquals(1, scans)
        release.complete(Unit)
        first.join()
        gate.runIfIdle { scans++ }
        assertEquals(2, scans)
    }

    @Test fun failureAndCancellationDoNotLeaveTheRetryGateLocked() = runBlocking {
        val gate = DiscoveryRetryGate()
        try { gate.runIfIdle { throw IllegalStateException("synthetic failure") } }
        catch (_: IllegalStateException) { }
        try { gate.runIfIdle { throw CancellationException("synthetic cancellation") } }
        catch (_: CancellationException) { }
        var ran = false
        gate.runIfIdle { ran = true }
        assertTrue(ran)
    }

    @Test fun onlyAnUnresolvedErrorCanBeRetriedAfterWaitingForScanLock() {
        val error = DiscoveryProgress(DiscoveryStage.ERROR)
        assertTrue(error.canRetry)
        assertFalse(error.dismissError().canRetry)
        assertFalse(DiscoveryProgress(DiscoveryStage.PREPARING).canRetry)
        assertFalse(DiscoveryProgress(DiscoveryStage.ANALYSING).canRetry)
        assertFalse(DiscoveryProgress().canRetry)
    }
}
