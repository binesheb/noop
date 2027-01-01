package com.noop.ui

import android.app.KeyguardManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.noop.NoopApplication
import com.noop.R
import com.noop.analytics.AutoWorkoutDetector
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.TimeUnit

internal class WorkoutApprovals(private val app: NoopApplication) {
    private val prefs = app.getSharedPreferences("noop_workout_approvals", Context.MODE_PRIVATE)
    private val mutex = Mutex()
    private val retryGate = DiscoveryRetryGate()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val loaded = runCatching { read() }
    private val _entries = MutableStateFlow(loaded.getOrDefault(emptyList()))
    val entries = _entries.asStateFlow()
    private val _discovery = MutableStateFlow(DiscoveryProgress())
    val discovery = _discovery.asStateFlow()
    // Main-thread presentation gates shared with the updater and the manual/review editors.
    var foregroundReady = false
    var updaterBusy = false
    var editing by mutableStateOf(false)
    var reviewOpen = false
    private var overlay: View? = null
    private var overlayId: String? = null
    private val handler = Handler(Looper.getMainLooper())

    private fun read(): List<WorkoutApproval> {
        val json = JSONArray(prefs.getString("entries", "[]") ?: "[]")
        return (0 until json.length()).map { index ->
            val o = json.getJSONObject(index)
            WorkoutApproval(
                o.getString("device"),
                AutoWorkoutDetector.DetectedWorkout(o.getLong("start"), o.getLong("end"),
                    o.getInt("avg"), o.getInt("peak"), o.getInt("minutes")),
                ApprovalStatus.valueOf(o.getString("status")), o.getString("sport"),
                o.getLong("editedStart"), o.getLong("editedEnd"),
                if (o.isNull("decided")) null else o.getLong("decided"),
            )
        }
    }

    // Commit before publishing or alerting. No health record is created by a scan.
    private fun persist(next: List<WorkoutApproval>) {
        check(loaded.isSuccess) { "Unreadable approval journal; refusing to replace it" }
        val json = JSONArray()
        next.forEach { entry ->
            val w = entry.candidate
            json.put(JSONObject().put("device", entry.deviceId).put("start", w.startSec)
                .put("end", w.endSec).put("avg", w.avgBpm).put("peak", w.peakBpm)
                .put("minutes", w.durationMin).put("status", entry.status.name)
                .put("sport", entry.sport).put("editedStart", entry.startSec)
                .put("editedEnd", entry.endSec).put("decided", entry.decidedSec ?: JSONObject.NULL))
        }
        check(prefs.edit().putString("entries", json.toString()).commit())
        _entries.value = next
    }

    fun dismissDiscoveryError() {
        _discovery.update { it.dismissError() }
    }

    fun retryDiscovery() {
        scope.launch {
            retryGate.runIfIdle {
                try { scan(retryOnly = true) }
                catch (cancel: CancellationException) { throw cancel }
                catch (_: Exception) { /* state reports failure */ }
            }
        }
    }

    suspend fun scan() = scan(retryOnly = false)

    private suspend fun scan(retryOnly: Boolean) = mutex.withLock {
        // A background scan may already have resolved the error while the UI waited.
        if (retryOnly && !_discovery.value.canRetry) return@withLock
        if (!NoopPrefs.autoDetectWorkouts(app)) return@withLock
        // A process-wide activity snapshot, not a modal visibility flag. The app shell can
        // observe an already-running scan after resuming or rotating without restarting it.
        _discovery.value = DiscoveryProgress(DiscoveryStage.PREPARING)
        try {
            check(loaded.isSuccess) { "Unreadable approval journal" }
            val fresh = withContext(Dispatchers.IO) {
                val id = app.deviceRegistry.activeDeviceId() ?: app.activeDeviceId
                val days = app.repository.daysMerged(id)
                id to autoDetectCandidates(app, id, days) { stage ->
                    _discovery.update { it.advance(stage) }
                }
            }
            if (!NoopPrefs.autoDetectWorkouts(app)) {
                _discovery.value = DiscoveryProgress()
                return@withLock
            }
            val old = _entries.value
            val next = WorkoutApprovalPolicy.enqueue(old, fresh.first, fresh.second)
            if (next != old) withContext(Dispatchers.IO) { persist(next) }
            val newCount = next.count { it.status == ApprovalStatus.PENDING && it !in old }
            _discovery.update { it.advance(DiscoveryStage.COMPLETE) }
            withContext(Dispatchers.Main.immediate) {
                if (NoopPrefs.autoDetectWorkouts(app) && newCount > 0) {
                    notifyPending()
                    // Keep the existing opt-in non-modal overlay for unlocked background use.
                    // The foreground queue and a visible editor/updater take priority.
                    if (!foregroundReady && !updaterBusy && !editing && !reviewOpen) {
                        next.firstOrNull { it.status == ApprovalStatus.PENDING && it !in old }?.let { showOverlay(it) }
                    }
                }
            }
        } catch (cancel: CancellationException) {
            _discovery.value = DiscoveryProgress()
            throw cancel
        } catch (failure: Exception) {
            _discovery.update { it.advance(DiscoveryStage.ERROR) }
            throw failure
        }
    }

    fun decide(
        id: String, approve: Boolean, sport: String? = null, start: Long? = null, end: Long? = null,
        onDone: (Boolean) -> Unit = {},
    ) {
        scope.launch {
            val success = try {
                mutex.withLock {
                    withContext(Dispatchers.IO) {
                        val entry = _entries.value.firstOrNull { it.id == id && it.status == ApprovalStatus.PENDING }
                            ?: return@withContext true
                        val now = System.currentTimeMillis() / 1000L
                        val label = sport ?: entry.sport
                        val s = start ?: entry.startSec
                        val e = end ?: entry.endSec
                        val status = if (!approve) ApprovalStatus.REJECTED else {
                            val row = WorkoutEditing.buildManualRowFromSpan(
                                entry.deviceId, s, e, label, entry.candidate.avgBpm, null, now,
                            ) ?: return@withContext false
                            if (app.repository.saveApprovedWorkoutIfNew(row, entry.candidate.startSec, entry.candidate.endSec))
                                ApprovalStatus.APPROVED else ApprovalStatus.ALREADY_RECORDED
                        }
                        persist(WorkoutApprovalPolicy.decide(_entries.value, id, status, label, s, e, now))
                        true
                    }
                }
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { false }
            if (success) {
                if (overlayId == id) hideOverlay()
                notifyPending()
            }
            onDone(success)
        }
    }

    fun stopAlerts() {
        _discovery.value = DiscoveryProgress()
        hideOverlay()
        runCatching { NotificationManagerCompat.from(app).cancel(NOTIFICATION_ID) }
    }

    fun hideOverlay() {
        val view = overlay ?: return
        overlay = null
        overlayId = null
        runCatching { (app.getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(view) }
    }

    private fun notifyPending() {
        val count = _entries.value.count { it.status == ApprovalStatus.PENDING }
        val manager = NotificationManagerCompat.from(app)
        if (count == 0 || !NoopPrefs.autoDetectWorkouts(app)) {
            manager.cancel(NOTIFICATION_ID)
            return
        }
        if (!manager.areNotificationsEnabled()) return
        runCatching {
            val system = app.getSystemService(NotificationManager::class.java)
            system?.createNotificationChannel(NotificationChannel(CHANNEL, app.getString(R.string.workout_approval_title), NotificationManager.IMPORTANCE_HIGH))
            val intent = PendingIntent.getActivity(app, 0, Intent(app, WorkoutApprovalActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            manager.notify(NOTIFICATION_ID, NotificationCompat.Builder(app, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_heart)
                .setContentTitle(app.getString(R.string.workout_approval_title))
                .setContentText(app.getString(R.string.workout_approval_pending_count, count))
                .setContentIntent(intent).setOnlyAlertOnce(true).setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(NotificationCompat.Builder(app, CHANNEL)
                    .setSmallIcon(R.drawable.ic_stat_heart).setContentTitle(app.getString(R.string.app_name)).build())
                .build())
        }
    }

    private fun showOverlay(entry: WorkoutApproval) {
        if (!Settings.canDrawOverlays(app) ||
            app.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked != false ||
            app.getSystemService(PowerManager::class.java)?.isInteractive != true) return
        if (overlay != null) return
        val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val density = app.resources.displayMetrics.density
        val pad = (Metrics.cardPadding.value * density).toInt()
        val panel = LinearLayout(app).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply {
                setColor(Palette.surfaceOverlay.toArgb())
                cornerRadius = Metrics.cardRadius.value * density
            }
        }
        fun label(value: String, primary: Boolean) = TextView(app).apply {
            text = value
            setTextColor((if (primary) Palette.textPrimary else Palette.textSecondary).toArgb())
            textSize = (if (primary) NoopType.headline else NoopType.footnote).fontSize.value
        }
        panel.addView(label(app.getString(R.string.workout_approval_title), true))
        panel.addView(label(approvalSummary(app, entry), false))
        fun action(resource: Int, click: () -> Unit) = Button(app).apply {
            setText(resource)
            setTextColor(Palette.textPrimary.toArgb())
            backgroundTintList = android.content.res.ColorStateList.valueOf(Palette.surfaceRaised.toArgb())
            filterTouchesWhenObscured = true
            setOnClickListener { click() }
        }
        val row = LinearLayout(app).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(
            action(R.string.workout_approval_reject) { decide(entry.id, false) },
            action(R.string.workout_approval_edit) {
                runCatching {
                    app.startActivity(Intent(app, WorkoutApprovalActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("edit", entry.id))
                }
                hideOverlay()
            },
            action(R.string.workout_approval_approve) { decide(entry.id, true) },
        ).forEach { row.addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
        panel.addView(row)
        panel.addView(action(R.string.workout_approval_later) { hideOverlay() })
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_SECURE,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP }
        runCatching { wm.addView(panel, params) }.onSuccess {
            overlay = panel
            overlayId = entry.id
            handler.postDelayed({ if (overlay === panel) hideOverlay() }, 20_000L)
        }
    }

    companion object {
        private const val CHANNEL = "noop.workout.approvals"
        private const val NOTIFICATION_ID = 9147
    }
}

internal fun approvalSummary(context: Context, entry: WorkoutApproval): String {
    val formatter = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    return context.getString(R.string.workout_approval_summary,
        formatter.format(Date(entry.startSec * 1000L)), formatter.format(Date(entry.endSec * 1000L)),
        ((entry.endSec - entry.startSec) / 60L).toInt(), entry.candidate.avgBpm)
}

class WorkoutApprovalWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        (applicationContext as NoopApplication).workoutApprovals.scan()
        Result.success()
    } catch (cancel: CancellationException) { throw cancel }
    catch (_: Exception) { Result.retry() }

    companion object {
        private const val PERIODIC = "noop.workoutApproval.periodic"
        private const val IMMEDIATE = "noop.workoutApproval.sync"
        fun reschedule(context: Context) {
            val wm = WorkManager.getInstance(context)
            if (!NoopPrefs.autoDetectWorkouts(context)) {
                wm.cancelUniqueWork(PERIODIC)
                wm.cancelUniqueWork(IMMEDIATE)
                return
            }
            wm.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<WorkoutApprovalWorker>(15, TimeUnit.MINUTES).build())
            enqueueAfterSync(context)
        }
        fun enqueueAfterSync(context: Context) {
            if (!NoopPrefs.autoDetectWorkouts(context)) return
            WorkManager.getInstance(context).enqueueUniqueWork(IMMEDIATE, ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<WorkoutApprovalWorker>().build())
        }
    }
}
