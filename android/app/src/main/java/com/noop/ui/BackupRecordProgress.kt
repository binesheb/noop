package com.noop.ui

import com.noop.R

/** Keep preview checking distinct from the approved merge and its finalization. */
internal fun backupRecordMessageId(approved: Boolean, processed: Boolean): Int = when {
    approved && processed -> R.string.merge_rows_finalizing
    approved -> R.string.merge_rows
    processed -> R.string.merge_rows_preview_finalizing
    else -> R.string.merge_rows_preview
}

/** Monotonic duration of this attempt, excluding time awaiting approval or retry. */
internal fun backupElapsedSeconds(startMs: Long?, nowMs: Long): Long? =
    if (startMs == null || startMs < 0L || nowMs < startMs) null else (nowMs - startMs) / 1000L

/** Select only the current measured stage; never reuse a prior record estimate during fingerprinting. */
internal fun backupProgressEstimate(
    records: BackupRecordProgress,
    fingerprint: BackupRecordProgress?,
    nowMs: Long,
    active: Boolean,
): Pair<Int, Long>? {
    if (!active) return null
    val stage = fingerprint ?: records
    val seconds = stage.remainingSeconds(nowMs) ?: return null
    val label = if (fingerprint != null) R.string.merge_fingerprint_eta else R.string.merge_rows_eta
    return label to seconds
}

/**
 * Immutable presentation snapshot of measured progress with a real denominator: records or the
 * fingerprint's local staged-file bytes. Never estimate ZIP reads, SQLite quick_check, a safety
 * snapshot, or commit. All times are monotonic.
 */
internal data class BackupRecordProgress(
    val done: Long = 0L,
    val total: Long = -1L,
    private val startDone: Long = 0L,
    private val startMs: Long = 0L,
    private val lastMs: Long = 0L,
) {
    /** Finishing is still in progress until the actual merge or preview returns. */
    val recordsProcessed: Boolean get() = total >= 0L && done == total

    fun recordFraction(): Float? {
        if (total <= 0L || done !in 0L until total) return null
        return (done.toDouble() / total).toFloat().coerceAtMost(Math.nextDown(1f))
    }

    fun observe(done: Long, total: Long, nowMs: Long): BackupRecordProgress {
        fun reset() = BackupRecordProgress(done, total, done, nowMs, nowMs)
        if (total <= 0L || done !in 0L..total || nowMs < 0L ||
            total != this.total || done < this.done || nowMs < lastMs ||
            nowMs - lastMs >= STALL_MS
        ) return reset()
        if (done == this.done) return this // Duplicate callbacks do not extend freshness.
        return copy(done = done, lastMs = nowMs)
    }

    fun remainingSeconds(nowMs: Long): Long? {
        if (total <= 0L || done !in 1L until total || done <= startDone ||
            startMs < 0L || nowMs < lastMs || nowMs - lastMs >= STALL_MS
        ) return null
        val observedMs = lastMs - startMs
        if (observedMs < WARMUP_MS) return null
        // Stage-average throughput smooths bursts. Round up to a five-second bucket,
        // never display zero or an implausibly huge estimate.
        val seconds = (total - done).toDouble() * observedMs / (done - startDone) / 1000.0
        if (!seconds.isFinite() || seconds <= 0.0 || seconds > 86_400.0) return null
        return (kotlin.math.ceil(seconds / 5.0) * 5.0).toLong()
    }

    private companion object {
        const val WARMUP_MS = 2_000L
        const val STALL_MS = 5_000L
    }
}
