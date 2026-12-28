package com.noop.data

/**
 * Transaction-scoped record application for exact-key observations. The adapter must use the
 * same live writer transaction for lookup and insert, and must throw on any database error.
 * Specialized table roles must not accidentally fall through to this path.
 */
internal object BackupMergeRecords {
    interface Writer {
        fun find(lookup: BackupMergePolicy.Lookup): List<Map<String, Any?>>
        fun insert(table: BackupMergePolicy.Table, row: Map<String, Any?>)
    }

    data class Counts(val inserted: Long = 0, val duplicates: Long = 0, val conflicts: Long = 0, val deferred: Long = 0) {
        val processed: Long get() = inserted + duplicates + conflicts + deferred
    }

    /**
     * Stream one exact-key observation table. Never update a current row, even if the backup
     * supplies a different non-null value. Cancellation is checked before each record; the caller
     * is responsible for rolling back the whole restore transaction if it throws.
     */
    fun mergeObservations(
        table: BackupMergePolicy.Table,
        rows: Sequence<Map<String, Any?>>,
        writer: Writer,
        checkCancelled: () -> Unit = {},
        progress: (Counts) -> Unit = {},
    ): Counts {
        require(table in BackupMergePolicy.tables && table.role == BackupMergePolicy.Role.OBSERVATION)
        return mergeExact(table, rows, writer, checkCancelled, progress)
    }

    /** Independent lab records have both a surrogate and a natural identity.
     * Current records win on either collision; linked and deletion-sensitive records
     * remain excluded until their own policies are implemented.
     */
    fun mergeLabMarkers(
        table: BackupMergePolicy.Table,
        rows: Sequence<Map<String, Any?>>,
        writer: Writer,
        checkCancelled: () -> Unit = {},
        progress: (Counts) -> Unit = {},
    ): Counts {
        require(table in BackupMergePolicy.tables && table.name == "labMarker")
        return mergeExact(table, rows, writer, checkCancelled, progress)
    }

    private fun mergeExact(
        table: BackupMergePolicy.Table,
        rows: Sequence<Map<String, Any?>>,
        writer: Writer,
        checkCancelled: () -> Unit,
        progress: (Counts) -> Unit,
    ): Counts {
        var inserted = 0L
        var duplicates = 0L
        var conflicts = 0L
        for (row in rows) {
            checkCancelled()
            val lookup = BackupMergePolicy.identityLookup(table, row)
            when (BackupMergePolicy.classify(row, writer.find(lookup))) {
                BackupMergePolicy.Decision.NEW -> {
                    writer.insert(table, row)
                    inserted++
                }
                BackupMergePolicy.Decision.DUPLICATE -> duplicates++
                BackupMergePolicy.Decision.CONFLICT -> conflicts++
            }
            // Report completed rows only. The consumer may throttle UI updates.
            progress(Counts(inserted, duplicates, conflicts))
        }
        checkCancelled()
        return Counts(inserted, duplicates, conflicts)
    }
}
