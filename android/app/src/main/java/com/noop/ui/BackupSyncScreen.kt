package com.noop.ui

import com.noop.R
import androidx.compose.ui.res.stringResource
import android.content.Intent
import android.net.Uri
import android.text.format.DateUtils
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.noop.data.DataBackup
import com.noop.data.BackupMergePolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Backup & Sync (Phase 1 - folder). Apple mirror of `BackupSyncView`: pick a folder, turn on the
 * opt-in daily auto-backup, back up now, or restore. Snapshots are the existing `.noopbak` whole-DB
 * format ([DataBackup]). Point the folder at a Google Drive / Dropbox sync app for off-device backup
 * with no in-app cloud account.
 *
 * Must-fixes baked in here:
 *  1. Restore lists the snapshots in the CHOSEN folder (newest-first) and lets the user pick one,
 *     rather than re-prompting with an unrelated document picker. A tightened file fallback exists
 *     only for folders we can't enumerate / legacy files.
 *  2. An explicit in-app confirm dialog fires before any destructive restore call.
 *  3. The file-fallback picker is tightened off the all-files wildcard to the backup MIME types, and
 *     the live [DataBackup.importFrom] now also rejects a foreign-but-valid SQLite (Mac/GRDB or other-app DB).
 */
@Composable
fun BackupSyncScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var treeUri by remember { mutableStateOf(BackupSyncPrefs.treeUri(context)) }
    var auto by remember { mutableStateOf(BackupSyncPrefs.autoEnabled(context)) }
    var lastMs by remember { mutableStateOf(BackupSyncPrefs.lastBackupMs(context)) }
    var busy by remember { mutableStateOf(false) }
    // #1014 family: these failures carry a next step in their LAST clause, which is exactly what a
    // Toast drops. Held here and shown in a dialog, the same way Settings does.
    var backupFailure by remember { mutableStateOf<String?>(null) }
    // How many dated snapshots to keep; pruning deletes the oldest beyond this (BackupSync.snapshotsToPrune).
    var keep by remember { mutableStateOf(BackupSyncPrefs.keepCount(context)) }
    var keepMenu by remember { mutableStateOf(false) }
    // Time-of-day the daily backup runs (minutes since midnight); default 01:00, user-adjustable.
    var backupMinute by remember { mutableStateOf(BackupSyncPrefs.backupMinute(context)) }

    // Restore-from-folder sheet state: the listed snapshots, and the one pending confirmation.
    var snapshots by remember { mutableStateOf<List<BackupSync.SnapshotDoc>>(emptyList()) }
    var showSnapshotPicker by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<Pair<String, Uri>?>(null) }
    var mergeUri by remember { mutableStateOf<Uri?>(null) }
    mergeUri?.let { selected ->
        BackupMergeDialog(selected) { mergeUri = null; busy = false }
    }

    val pickFolder = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        BackupSyncPrefs.setTreeUri(context, uri)
        treeUri = uri
        runCatching { BackupSync.reschedule(context) }
    }

    // Must-fix #1 + #3: the FILE fallback is tightened to the backup MIME types (was `*/*`). Used only
    // when the chosen folder holds no snapshots, or to restore a one-off file from elsewhere. The chosen
    // file still passes through importFrom's full validation (magic + Room/GRDB-origin) and the same
    // confirmation before starting a preview.
    val pickRestoreFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        pendingRestore = context.getString(R.string.backup_merge_selected_file) to uri
    }

    LazyScreenScaffold(
        title = uiString(R.string.l10n_backup_sync_screen_backup_sync_81758ffa),
        subtitle = "Save a full backup to a folder you choose - point it at Google Drive / Dropbox for off-device sync.",
    ) {
        // 1 · Destination folder
        item {
            NoopCard(padding = 20.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(uiString(R.string.l10n_backup_sync_screen_backup_folder_2a33df93), style = NoopType.headline, color = Palette.textPrimary)
                    Text(
                        treeUri?.let { "Saving to: ${folderLabel(it)}" }
                            ?: "No folder chosen yet. Pick one your cloud app already syncs, or any local folder.",
                        style = NoopType.footnote, color = Palette.textTertiary,
                    )
                    Text(
                        uiString(R.string.l10n_backup_sync_screen_tip_a_desktop_drive_dropbox_app_2eaff1e3),
                        style = NoopType.caption, color = Palette.accent,
                    )
                    // #644: these .noopbak snapshots are a plain, unencrypted ZIP — pointing this folder
                    // at a cloud sync app (per the tip above) also uploads that readable file there.
                    // Say so plainly next to the folder picker, before anyone turns auto-backup on.
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = Palette.statusWarning,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            uiString(R.string.l10n_backup_sync_screen_these_backups_are_unencrypted_too_if_53e70fe8),
                            style = NoopType.caption, color = Palette.statusWarning,
                        )
                    }
                    NoopButton(
                        text = if (treeUri == null) "Choose folder" else "Change folder",
                        leadingIcon = Icons.Filled.FolderOpen,
                        kind = NoopButtonKind.Secondary,
                        enabled = !busy,
                        onClick = { pickFolder.launch(null) },
                    )
                }
            }
        }

        // 2 · Auto-backup + back up now
        item {
            NoopCard(padding = 20.dp, tint = if (auto && treeUri != null) Palette.accent else null) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(uiString(R.string.l10n_backup_sync_screen_daily_auto_backup_e5627357), style = NoopType.body, color = Palette.textPrimary)
                            Text(
                                uiString(R.string.l10n_backup_sync_screen_writes_a_fresh_dated_backup_to_bd964fc5, keep),
                                style = NoopType.footnote, color = Palette.textTertiary,
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Switch(
                            checked = auto,
                            enabled = treeUri != null && !busy,
                            onCheckedChange = {
                                auto = it
                                BackupSyncPrefs.setAutoEnabled(context, it)
                                runCatching { BackupSync.reschedule(context) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Palette.surfaceBase,
                                checkedTrackColor = Palette.accent,
                                uncheckedThumbColor = Palette.textSecondary,
                                uncheckedTrackColor = Palette.surfaceInset,
                                uncheckedBorderColor = Palette.hairline,
                            ),
                        )
                    }
                    // Retention: how many dated snapshots to keep. Wired to the existing setKeepCount; the
                    // next backup (auto or "Back up now") prunes the oldest beyond this count.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(uiString(R.string.l10n_backup_sync_screen_keep_last_snapshots_cd5c9ea9), style = NoopType.body, color = Palette.textPrimary)
                            Text(
                                uiString(R.string.l10n_backup_sync_screen_older_backups_beyond_this_many_are_00b7daa6),
                                style = NoopType.footnote, color = Palette.textTertiary,
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Box {
                            TextButton(
                                enabled = treeUri != null && !busy,
                                onClick = { keepMenu = true },
                            ) {
                                Text(uiString(R.string.l10n_backup_sync_screen_keep_1addd33c, keep), style = NoopType.body, color = Palette.accent)
                            }
                            DropdownMenu(
                                expanded = keepMenu,
                                onDismissRequest = { keepMenu = false },
                            ) {
                                KEEP_OPTIONS.forEach { n ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                uiString(R.string.l10n_backup_sync_screen_n_9e03569f, n),
                                                style = NoopType.body,
                                                color = if (n == keep) Palette.accent else Palette.textPrimary,
                                            )
                                        },
                                        onClick = {
                                            keep = n
                                            BackupSyncPrefs.setKeepCount(context, n)
                                            keepMenu = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                    // Backup time-of-day. Picking a new time re-anchors the schedule immediately
                    // (BackupSync.applyTimeChange); WorkManager isn't exact so it's best-effort.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(uiString(R.string.l10n_backup_sync_screen_backup_time_81557aaa), style = NoopType.body, color = Palette.textPrimary)
                            Text(
                                uiString(R.string.l10n_backup_sync_screen_roughly_when_the_daily_backup_runs_71de04e1),
                                style = NoopType.footnote, color = Palette.textTertiary,
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        TimeChip(
                            minutes = backupMinute,
                            accessibilityLabel = "Daily backup time",
                            onPicked = { m ->
                                backupMinute = m
                                BackupSyncPrefs.setBackupMinute(context, m)
                                runCatching { BackupSync.applyTimeChange(context) }
                            },
                        )
                    }
                    Text(
                        if (lastMs > 0L) {
                            "Last backup: ${DateUtils.getRelativeTimeSpanString(lastMs)}"
                        } else {
                            "No backup yet."
                        },
                        style = NoopType.caption, color = Palette.textTertiary,
                    )
                    // Auto is ON but the last SUCCESSFUL backup is stale — the daily catch-up isn't landing
                    // (a lost folder grant, or the app hasn't been opened in a while). backupNow only stamps
                    // lastMs on success, so this surfaces a silently-failing auto-backup instead of it being
                    // discovered only at restore.
                    if (auto && treeUri != null && lastMs > 0L &&
                        BackupSync.isBackupStale(lastMs, System.currentTimeMillis())
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Palette.statusWarning,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                uiString(R.string.l10n_backup_sync_screen_auto_backup_hasn_t_run_in_e3cd484e),
                                style = NoopType.caption, color = Palette.statusWarning,
                                // weight(1f) so the long warning wraps within the Row instead of overflowing
                                // the card on a narrow screen (parity with the iOS row's fixedSize wrap).
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    NoopButton(
                        text = if (busy) "Working…" else "Back up now",
                        leadingIcon = Icons.Filled.CloudUpload,
                        fullWidth = true,
                        enabled = treeUri != null && !busy,
                        onClick = {
                            busy = true
                            scope.launch {
                                // Clear in a `finally` so it clears on ANY exit — the twin of the Apple `defer` in
                                // `BackupSyncView.backupNow`. The flag now clears after the toast rather than before it,
                                // which is the point: the screen stays disabled until the work is genuinely finished.
                                try {
                                    val ok = withContext(Dispatchers.IO) { BackupSync.backupNow(context) }
                                    lastMs = BackupSyncPrefs.lastBackupMs(context)
                                    Toast.makeText(
                                        context,
                                        if (ok) {
                                            "Backed up to your folder."
                                        } else {
                                            "Backup failed - re-pick the folder and try again."
                                        },
                                        Toast.LENGTH_LONG,
                                    ).show()
                                } finally {
                                    busy = false
                                }
                            }
                        },
                    )
                }
            }
        }

        // 3 · Restore (must-fix #1: from the chosen folder, newest-first)
        item {
            NoopCard(padding = 20.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(uiString(R.string.l10n_backup_sync_screen_restore_3cbe6d6b), style = NoopType.headline, color = Palette.textPrimary)
                    Text(
                        uiString(R.string.backup_merge_preview_note),
                        style = NoopType.footnote, color = Palette.textTertiary,
                    )
                    NoopButton(
                        text = uiString(R.string.l10n_backup_sync_screen_restore_from_a_backup_c28917c6),
                        leadingIcon = Icons.Filled.Restore,
                        kind = NoopButtonKind.Secondary,
                        enabled = !busy,
                        onClick = {
                            val tree = treeUri
                            if (tree == null) {
                                // No folder set: fall back to the tightened file picker.
                                pickRestoreFile.launch(RESTORE_MIME_TYPES)
                            } else {
                                scope.launch {
                                    val found = withContext(Dispatchers.IO) {
                                        runCatching { BackupSync.listSnapshotDocs(context, tree) }
                                            .getOrDefault(emptyList())
                                    }
                                    if (found.isEmpty()) {
                                        // Folder has no snapshots we wrote - point at a file instead.
                                        pickRestoreFile.launch(RESTORE_MIME_TYPES)
                                    } else {
                                        snapshots = found
                                        showSnapshotPicker = true
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    // Must-fix #1: the snapshot picker - the folder's backups, newest-first.
    if (showSnapshotPicker) {
        AlertDialog(
            onDismissRequest = { showSnapshotPicker = false },
            containerColor = Palette.surfaceOverlay,
            title = {
                Text(uiString(R.string.l10n_backup_sync_screen_choose_a_backup_2fbfb0d6), style = NoopType.title2, color = Palette.textPrimary)
            },
            text = {
                BackupSnapshotPickerBody(snapshots) { label, uri ->
                    showSnapshotPicker = false
                    pendingRestore = label to uri
                }
            },
            confirmButton = {
                TextButton(onClick = { showSnapshotPicker = false }) {
                    Text(uiString(R.string.l10n_backup_sync_screen_cancel_77dfd213), style = NoopType.body, color = Palette.textSecondary)
                }
            },
        )
    }

    // Always preview before asking for permission to merge.
    pendingRestore?.let { (label, uri) ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            containerColor = Palette.surfaceOverlay,
            title = {
                Text(uiString(R.string.backup_merge_preview_title), style = NoopType.title2, color = Palette.textPrimary)
            },
            text = {
                Text(
                    uiString(R.string.backup_merge_preview_body, label),
                    style = NoopType.subhead, color = Palette.textSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingRestore = null
                    busy = true
                    mergeUri = uri
                }) {
                    Text(uiString(R.string.backup_merge_preview_action), style = NoopType.body, color = Palette.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) {
                    Text(uiString(R.string.l10n_backup_sync_screen_cancel_77dfd213), style = NoopType.body, color = Palette.textSecondary)
                }
            },
        )
    }

    backupFailure?.let { failure ->
        BackupFailureDialog(message = failure, onDismiss = { backupFailure = null })
    }
}

/**
 * Must-fix #3: the restore file fallback is tightened off the all-files wildcard to the backup
 * container MIME types: the .noopbak ZIP (octet-stream / zip) and a legacy plain SQLite. Anything that
 * slips through still meets importFrom's magic-byte + Room/GRDB-origin validation before it can touch
 * the live DB.
 */
/** Retention choices for the "Keep last snapshots" menu. Each snapshot is a dated .noopbak; the daily
 *  job keeps this many and prunes the oldest. Kept modest — a few days of rollback without hoarding. */
private val KEEP_OPTIONS = listOf(1, 3, 5, 7, 10, 14)

private val RESTORE_MIME_TYPES = arrayOf(
    "application/octet-stream",
    "application/zip",
    "application/x-sqlite3",
)

/** A short, human label for a SAF tree Uri (the part after the volume colon). */
private fun folderLabel(treeUri: Uri): String {
    val seg = treeUri.lastPathSegment ?: return "selected folder"
    return seg.substringAfterLast(':').ifBlank { seg }
}



/** Shared by the folder picker and the one-off SAF import. No transaction spans user input. */
internal val mergeCompleted = kotlinx.coroutines.channels.Channel<Unit>(kotlinx.coroutines.channels.Channel.CONFLATED)

/** Each effect owns its own presentation state; a previous callback cannot update a later attempt. */
internal class BackupAttemptState {
    val result = mutableStateOf<DataBackup.ImportResult?>(null)
    val progress = mutableStateOf(BackupRecordProgress())
    val fingerprint = mutableStateOf<BackupRecordProgress?>(null)
    val cancel = java.util.concurrent.atomic.AtomicBoolean(false)
    val stopping = mutableStateOf(false)
    val startedMs = mutableStateOf<Long?>(null)
}

@Composable
internal fun rememberBackupAttemptState(
    uri: Uri, oversize: Boolean, approval: DataBackup.ImportResult.MergePreview?,
): BackupAttemptState = remember(uri, oversize, approval) { BackupAttemptState() }

@Composable
internal fun BackupMergeDialog(uri: Uri, onClose: () -> Unit) {
    val context = LocalContext.current.applicationContext
    var oversize by remember(uri) { mutableStateOf(false) }
    var approval by remember(uri) { mutableStateOf<DataBackup.ImportResult.MergePreview?>(null) }
    val attempt = rememberBackupAttemptState(uri, oversize, approval)
    var result by attempt.result
    var progress by attempt.progress
    val cancel = attempt.cancel
    var stopping by attempt.stopping
    var attemptStartedMs by attempt.startedMs

    LaunchedEffect(uri, oversize, approval) {
        val consent = approval
        val trusted = oversize
        result = null
        progress = BackupRecordProgress()
        attemptStartedMs = android.os.SystemClock.elapsedRealtime()
        try {
            result = withContext(Dispatchers.IO) {
                val task = coroutineContext
                DataBackup.importFrom(context, uri, trusted, consent, fingerprintProgress = { done, length ->
                    attempt.fingerprint.value = (attempt.fingerprint.value ?: BackupRecordProgress())
                        .observe(done, length, android.os.SystemClock.elapsedRealtime())
                }, checkCancelled = {
                    task.ensureActive()
                    if (cancel.get()) throw java.util.concurrent.CancellationException()
                }, progress = { done, total ->
                    attempt.fingerprint.value = null
                    progress = progress.observe(done, total, android.os.SystemClock.elapsedRealtime())
                }).also {
                    if (it is DataBackup.ImportResult.Merged) mergeCompleted.trySend(Unit)
                }
            }
        } catch (e: java.util.concurrent.CancellationException) {
            if (cancel.get()) onClose() else throw e
        } catch (e: Exception) {
            result = DataBackup.ImportResult.Failed(context.getString(R.string.merge_failed))
        }
    }
    val current = result
    val (done, total) = progress
    val fingerprint = attempt.fingerprint.value
    val stageFraction = if (fingerprint != null) fingerprint.recordFraction() else progress.recordFraction()
    var now by remember(uri, oversize, approval) { mutableStateOf(android.os.SystemClock.elapsedRealtime()) }
    val running = current == null && attemptStartedMs != null
    LaunchedEffect(running, uri, oversize, approval) {
        while (running) {
            now = android.os.SystemClock.elapsedRealtime()
            kotlinx.coroutines.delay(1000L)
        }
    }
    val clockMs = maxOf(now, android.os.SystemClock.elapsedRealtime())
    val elapsed = if (running) backupElapsedSeconds(attemptStartedMs, clockMs) else null
    val estimate = backupProgressEstimate(progress, fingerprint, clockMs, active = running && !stopping)
    val report = when (current) {
        is DataBackup.ImportResult.MergePreview -> current.report
        is DataBackup.ImportResult.Merged -> current.report
        else -> null
    }
    val message = when (current) {
        null -> when {
            stopping -> uiString(R.string.merge_stopping)
            fingerprint != null -> if (fingerprint.total > 0L && fingerprint.done in 0L..fingerprint.total)
                uiString(R.string.merge_fingerprint_total, fingerprint.done, fingerprint.total)
            else uiString(R.string.merge_fingerprint_bytes, fingerprint.done)
            total == -1L -> uiString(R.string.merge_reading, done)
            total == -2L -> uiString(R.string.merge_check)
            total == -4L -> uiString(R.string.merge_database_bytes, done)
            total == -5L -> uiString(R.string.merge_verifying, done)
            total == -6L -> if (done == BackupMergePolicy.tables.size.toLong())
                uiString(R.string.merge_waiting_writer, done)
            else uiString(R.string.merge_counting_tables, done, BackupMergePolicy.tables.size)
            total == -3L -> if (done > 0L) uiString(R.string.merge_snapshot_bytes, done)
                else uiString(R.string.merge_snapshot)
            else -> uiString(backupRecordMessageId(approval != null, progress.recordsProcessed), done, total)
        }
        is DataBackup.ImportResult.TooLarge -> current.message
        is DataBackup.ImportResult.Failed -> current.message
        else -> {
            val summary = checkNotNull(report)
            uiString(if (current is DataBackup.ImportResult.Merged) R.string.merge_done else R.string.merge_plan,
                summary.counts.inserted, summary.counts.duplicates, summary.counts.conflicts, summary.deferred)
        }
    }
    AlertDialog(
        onDismissRequest = { if (current != null) onClose() },
        containerColor = Palette.surfaceOverlay,
        title = { Text(uiString(R.string.merge_heading), style = NoopType.title2, color = Palette.textPrimary) },
        text = {
            BackupMergeProgressBody(
                message = message,
                elapsedText = elapsed?.let { uiString(R.string.merge_elapsed, DateUtils.formatElapsedTime(it)) },
                estimateText = estimate?.let { (label, seconds) -> uiString(label, DateUtils.formatElapsedTime(seconds)) },
                inProgress = current == null,
                stageFraction = stageFraction,
            )
        },
        confirmButton = {
            when (current) {
                null -> Unit
                is DataBackup.ImportResult.MergePreview -> TextButton(onClick = {
                    result = null
                    approval = current
                }, enabled = current.report.counts.inserted > 0L) {
                    Text(uiString(R.string.merge_action), color = Palette.accent)
                }
                is DataBackup.ImportResult.TooLarge -> TextButton(onClick = {
                    result = null
                    oversize = true
                }, enabled = !oversize) {
                    Text(uiString(R.string.backup_merge_preview_action), color = Palette.accent)
                }
                else -> TextButton(onClick = onClose) { Text(uiString(R.string.merge_close), color = Palette.accent) }
            }
        },
        dismissButton = {
            if (current == null || current is DataBackup.ImportResult.MergePreview || current is DataBackup.ImportResult.TooLarge) {
                TextButton(enabled = !stopping, onClick = {
                    if (current == null) { stopping = true; cancel.set(true) } else onClose()
                }) { Text(uiString(R.string.l10n_backup_sync_screen_cancel_77dfd213), color = Palette.textSecondary) }
            }
        },
    )
}

/** Scroll only the snapshot choices; leave the existing dialog actions and preview consent intact. */
@Composable
internal fun BackupSnapshotPickerBody(
    snapshots: List<BackupSync.SnapshotDoc>,
    onSelect: (String, Uri) -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            stringResource(R.string.backup_merge_preview_note),
            style = NoopType.footnote, color = Palette.textSecondary,
        )
        snapshots.forEach { snap ->
            // Keep the existing resolved-time label and filename fallback for unknown dates.
            val whenLabel = if (snap.timeMs > 0L) {
                DateUtils.getRelativeTimeSpanString(snap.timeMs).toString()
            } else {
                snap.name
            }
            val label = if (snap.timeMs > 0L) {
                stringResource(R.string.backup_merge_dated_snapshot, whenLabel)
            } else {
                snap.name
            }
            Text(
                text = whenLabel,
                style = NoopType.body,
                color = Palette.textPrimary,
                modifier = Modifier.fillMaxWidth()
                    .clickable {
                        onSelect(label, snap.uri)
                    }
                    .padding(vertical = 10.dp),
            )
        }
    }
}

/** Only the details scroll; the existing Material dialog action slots remain separate. */
@Composable
internal fun BackupMergeProgressBody(
    message: String,
    elapsedText: String?,
    estimateText: String?,
    inProgress: Boolean,
    stageFraction: Float?,
    still: Boolean = rememberPoseStill(),
) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Text(message, style = NoopType.subhead, color = Palette.textSecondary)
        elapsedText?.let { Text(it, style = NoopType.footnote, color = Palette.textSecondary) }
        estimateText?.let { Text(it, style = NoopType.footnote, color = Palette.textSecondary) }
        if (inProgress && stageFraction != null) {
            androidx.compose.material3.LinearProgressIndicator(
                progress = stageFraction, color = Palette.accent,
            )
        } else if (inProgress && still) {
            // Indeterminate work stays visible without continuous motion or a fabricated fraction.
            Box(Modifier.width(Metrics.sparkWidthWide).height(Metrics.space2)
                .background(Palette.textTertiary).progressSemantics())
        } else if (inProgress) androidx.compose.material3.LinearProgressIndicator(color = Palette.accent)
    }
}
