package com.noop.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.noop.NoopApplication
import com.noop.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkoutApprovalActivity : ComponentActivity() {
    private val approvals get() = (application as NoopApplication).workoutApprovals
    private var overlayAllowed by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        AppearancePrefs.load(this)
        AccentPrefs.load(this)
        setContent {
            NoopTheme {
                ReviewScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        approvals.hideOverlay()
        overlayAllowed = Settings.canDrawOverlays(this)
    }

    @Composable
    private fun ReviewScreen() {
        val entries by approvals.entries.collectAsState()
        var editId by remember { mutableStateOf(intent.getStringExtra("edit")) }
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf(false) }
        val pending = entries.filter { it.status == ApprovalStatus.PENDING }.sortedByDescending { it.startSec }
        val history = entries.filter { it.status != ApprovalStatus.PENDING }.sortedByDescending { it.decidedSec }
        fun decide(entry: WorkoutApproval, approve: Boolean, sport: String? = null, start: Long? = null, end: Long? = null) {
            busy = true
            error = false
            approvals.decide(entry.id, approve, sport, start, end) { ok ->
                busy = false
                error = !ok
                if (ok) editId = null
            }
        }
        LazyColumn(
            modifier = Modifier.padding(Metrics.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Metrics.gap),
        ) {
            item {
                Text(stringResource(R.string.workout_approval_title), style = NoopType.headline, color = Palette.textPrimary)
                TextButton(onClick = { finish() }) { Text(stringResource(android.R.string.cancel)) }
                Text(stringResource(if (overlayAllowed) R.string.workout_approval_overlay_granted else R.string.workout_approval_overlay_explain),
                    style = NoopType.footnote, color = Palette.textSecondary)
                Button(onClick = {
                    runCatching { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }
                        .onFailure { error = true }
                }) { Text(stringResource(R.string.workout_approval_overlay_settings)) }
                if (error) Text(stringResource(R.string.workout_approval_error), color = Palette.statusCritical)
                Text(stringResource(R.string.workout_approval_pending_count, pending.size), style = NoopType.headline, color = Palette.textPrimary)
            }
            items(pending, key = { it.id }) { entry ->
                NoopCard(tint = Palette.accent) {
                    Column(verticalArrangement = Arrangement.spacedBy(Metrics.space8)) {
                        Text(entry.sport, style = NoopType.headline, color = Palette.textPrimary)
                        Text(approvalSummary(this@WorkoutApprovalActivity, entry), color = Palette.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(Metrics.space4)) {
                            TextButton(enabled = !busy, onClick = { decide(entry, false) }) {
                                Text(stringResource(R.string.workout_approval_reject))
                            }
                            TextButton(enabled = !busy, onClick = { editId = entry.id }) {
                                Text(stringResource(R.string.workout_approval_edit))
                            }
                            Button(enabled = !busy, onClick = { decide(entry, true) }) {
                                Text(stringResource(R.string.workout_approval_approve))
                            }
                        }
                    }
                }
            }
            item {
                Text(stringResource(R.string.workout_approval_history), style = NoopType.headline, color = Palette.textPrimary)
                if (history.isEmpty()) Text(stringResource(R.string.workout_approval_no_history), color = Palette.textSecondary)
            }
            items(history, key = { it.id }) { entry ->
                NoopCard {
                    Column {
                        Text(stringResource(when (entry.status) {
                            ApprovalStatus.APPROVED -> R.string.workout_approval_approved
                            ApprovalStatus.REJECTED -> R.string.workout_approval_rejected
                            else -> R.string.workout_approval_duplicate
                        }), style = NoopType.headline, color = Palette.textPrimary)
                        Text(entry.sport, color = Palette.textPrimary)
                        Text(approvalSummary(this@WorkoutApprovalActivity, entry), color = Palette.textSecondary)
                        entry.decidedSec?.let {
                            Text(java.text.DateFormat.getDateTimeInstance().format(Date(it * 1000L)), color = Palette.textSecondary)
                        }
                    }
                }
            }
        }
        pending.firstOrNull { it.id == editId }?.let { entry ->
            EditApproval(entry, busy, error, { editId = null }) { sport, start, end -> decide(entry, true, sport, start, end) }
        }
    }

    @Composable
    private fun EditApproval(entry: WorkoutApproval, busy: Boolean, error: Boolean, dismiss: () -> Unit, approve: (String, Long, Long) -> Unit) {
        val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).apply { isLenient = false } }
        val originalStart = remember(entry.id) { formatter.format(Date(entry.startSec * 1000L)) }
        val originalEnd = remember(entry.id) { formatter.format(Date(entry.endSec * 1000L)) }
        var sport by remember(entry.id) { mutableStateOf(entry.sport) }
        var start by remember(entry.id) { mutableStateOf(originalStart) }
        var end by remember(entry.id) { mutableStateOf(originalEnd) }
        var invalid by remember(entry.id) { mutableStateOf(false) }
        fun parse(value: String): Long? {
            val position = java.text.ParsePosition(0)
            val parsed = formatter.parse(value, position) ?: return null
            return if (position.index == value.length) parsed.time / 1000L else null
        }
        AlertDialog(onDismissRequest = { if (!busy) dismiss() },
            title = { Text(stringResource(R.string.workout_approval_edit)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Metrics.space8)) {
                    OutlinedTextField(sport, { sport = it }, label = { Text(stringResource(R.string.workout_approval_sport)) }, singleLine = true)
                    OutlinedTextField(start, { start = it }, label = { Text(stringResource(R.string.workout_approval_start)) }, singleLine = true)
                    OutlinedTextField(end, { end = it }, label = { Text(stringResource(R.string.workout_approval_end)) }, singleLine = true)
                    if (invalid || error) Text(stringResource(R.string.workout_approval_error), color = Palette.statusCritical)
                }
            },
            confirmButton = {
                Button(enabled = !busy, onClick = {
                    val s = if (start == originalStart) entry.startSec else parse(start)
                    val e = if (end == originalEnd) entry.endSec else parse(end)
                    if (s == null || e == null || WorkoutEditing.buildManualRowFromSpan(
                            entry.deviceId, s, e, sport, entry.candidate.avgBpm, null) == null) invalid = true
                    else approve(sport, s, e)
                }) { Text(stringResource(R.string.workout_approval_approve)) }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = dismiss) { Text(stringResource(android.R.string.cancel)) } },
        )
    }

    companion object {
        fun open(context: Context) {
            context.startActivity(Intent(context, WorkoutApprovalActivity::class.java))
        }
    }
}
