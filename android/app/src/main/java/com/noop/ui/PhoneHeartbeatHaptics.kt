package com.noop.ui

import android.content.Context
import android.database.ContentObserver
import android.media.AudioAttributes
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.ViewTreeObserver
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.noop.R
import com.noop.ble.LiveHrObservation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** A gentle finite pair paced by a received BPM, never electrical beat timing. */
internal object PhoneHeartbeatPolicy {
    // Envelope ramp, quiet gap, softer second beat. No repeating actuator command.
    val timings: LongArray get() = longArrayOf(8, 22, 8, 54, 8, 16, 8)
    val amplitudes: IntArray get() = intArrayOf(22, 64, 22, 0, 16, 42, 16)
    const val PAIR_MS = 124L

    fun canEnable(
        freshBpm: Int?, gentleHardware: Boolean, screenClear: Boolean, resumed: Boolean,
        focused: Boolean, quiet: Boolean, batterySaving: Boolean, systemAllowed: Boolean,
    ): Boolean = freshBpm != null && freshBpm in 30..220 && gentleHardware && screenClear &&
        resumed && focused && !quiet && !batterySaving && systemAllowed

    fun sameLink(armed: LiveHrObservation, sample: LiveHrObservation?): Boolean =
        sample != null && armed.linkGeneration == sample.linkGeneration &&
            armed.deviceAddress.equals(sample.deviceAddress, ignoreCase = true)

    fun periodFor(
        sample: LiveHrObservation?, address: String?, activeIsWhoop: Boolean,
        connected: Boolean, nowMs: Long, allowed: Boolean,
    ): Long? {
        if (!allowed) return null
        val remaining = DeviceHeartbeatHaloPolicy.remainingMs(sample, address, activeIsWhoop, connected, nowMs)
            ?: return null
        if (remaining < PAIR_MS) return null
        return sample?.let { 60_000L / it.bpm }
    }
}

/** Re-read the gate and actual rate before each finite pair. Changes never restart a beat mid-cycle. */
internal suspend fun runPhoneHeartbeatLoop(
    nowMs: () -> Long,
    nextPeriod: () -> Long?,
    playPair: () -> Boolean,
    cancelPair: () -> Unit,
) {
    var lastStart: Long? = null
    try {
        while (currentCoroutineContext().isActive) {
            val period = nextPeriod() ?: return
            val start = nowMs()
            if (!playPair()) return
            lastStart = start
            // Do not catch up missed beats after scheduling delays.
            delay((period - (nowMs() - start).coerceAtLeast(0L)).coerceAtLeast(1L))
        }
    } finally {
        // Cancel only when this loop could still have a pulse in flight.
        if (lastStart?.let { nowMs() - it in 0L until PhoneHeartbeatPolicy.PAIR_MS } == true) cancelPair()
    }
}

@Suppress("DEPRECATION")
private fun phoneVibrator(context: Context): Vibrator? = runCatching {
    val vibrator = if (Build.VERSION.SDK_INT >= 31) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    // No amplitude fallback: unsupported devices can play a positive waveform at full volume.
    vibrator?.takeIf { it.hasVibrator() && it.hasAmplitudeControl() }
}.getOrNull()

@Suppress("DEPRECATION")
private fun legacyTouchFeedbackEnabled(context: Context): Boolean =
    Build.VERSION.SDK_INT >= 33 || runCatching {
        Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 0) != 0
    }.getOrDefault(false)

@Suppress("DEPRECATION")
private fun playGentlePair(vibrator: Vibrator): Boolean = runCatching {
    val effect = VibrationEffect.createWaveform(
        PhoneHeartbeatPolicy.timings, PhoneHeartbeatPolicy.amplitudes, -1,
    )
    if (Build.VERSION.SDK_INT >= 33) {
        // Android applies current touch-vibration settings; no bypass flags.
        vibrator.vibrate(effect, VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build())
    } else {
        vibrator.vibrate(effect, AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
    }
}.isSuccess

/** Screen-local opt-in. It is deliberately not saved across navigation or lifecycle changes. */
@Suppress("DEPRECATION")
@Composable
internal fun PhoneHeartbeatToggle(viewModel: AppViewModel, freshBpm: Int?, screenClear: Boolean) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val view = LocalView.current
    val vibrator = remember(context) { phoneVibrator(context) }
    val power = remember(context) { context.getSystemService(PowerManager::class.java) }
    val quiet = rememberQuietMotion()
    val saving = rememberPowerSaveMode()
    var enabled by remember { mutableStateOf(false) }
    var armedObservation by remember { mutableStateOf<LiveHrObservation?>(null) }
    var resumed by remember(owner) { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    var focused by remember(view) { mutableStateOf(view.hasWindowFocus()) }
    var legacyAllowed by remember(context) { mutableStateOf(legacyTouchFeedbackEnabled(context)) }

    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, _ ->
            resumed = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (!resumed) {
                enabled = false
                armedObservation = null
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    DisposableEffect(view) {
        val listener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            focused = hasFocus
            if (!hasFocus) {
                enabled = false
                armedObservation = null
            }
        }
        val observer = view.viewTreeObserver
        observer.addOnWindowFocusChangeListener(listener)
        onDispose {
            if (observer.isAlive) observer.removeOnWindowFocusChangeListener(listener)
            else if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnWindowFocusChangeListener(listener)
        }
    }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                legacyAllowed = legacyTouchFeedbackEnabled(context)
                if (!legacyAllowed) {
                    enabled = false
                    armedObservation = null
                }
            }
        }
        val registered = Build.VERSION.SDK_INT < 33 && runCatching {
            resolver.registerContentObserver(Settings.System.getUriFor(Settings.System.HAPTIC_FEEDBACK_ENABLED), false, observer)
        }.isSuccess
        onDispose { if (registered) resolver.unregisterContentObserver(observer) }
    }

    val available = PhoneHeartbeatPolicy.canEnable(
        freshBpm, vibrator != null && power != null, screenClear, resumed, focused, quiet, saving, legacyAllowed,
    )
    val allowedNow by rememberUpdatedState(available)
    LaunchedEffect(available) {
        if (!available) {
            enabled = false
            armedObservation = null
        }
    }
    LaunchedEffect(enabled && available, vibrator, owner, view) {
        if (!enabled || !available || vibrator == null || power == null) return@LaunchedEffect
        val armed = armedObservation ?: return@LaunchedEffect
        runPhoneHeartbeatLoop(
            nowMs = SystemClock::elapsedRealtime,
            nextPeriod = {
                val sample = viewModel.ble.liveHrObservation.value
                val permitted = enabled && allowedNow && owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
                    view.hasWindowFocus() && power.isInteractive && !power.isPowerSaveMode &&
                    legacyTouchFeedbackEnabled(context) && PhoneHeartbeatPolicy.sameLink(armed, sample)
                // Check actual volatile evidence, not the last number rendered by Compose.
                PhoneHeartbeatPolicy.periodFor(
                    sample, viewModel.ble.connectedPeripheralAddress.value,
                    viewModel.activeIsWhoop.value, viewModel.live.value.connected,
                    SystemClock.elapsedRealtime(), permitted,
                )
            },
            playPair = { playGentlePair(vibrator) },
            cancelPair = { runCatching { vibrator.cancel() } },
        )
        // Returning because any gate failed requires a new explicit tap.
        enabled = false
        armedObservation = null
    }

    Row(
        modifier = Modifier.fillMaxWidth().toggleable(
            value = enabled && available, enabled = available, role = Role.Switch,
            onValueChange = { checked ->
                armedObservation = if (checked && available) viewModel.ble.liveHrObservation.value else null
                enabled = armedObservation != null
            },
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(uiString(R.string.live_feel_heartbeat), style = NoopType.headline, color = Palette.textPrimary)
            Text(
                uiString(if (available) R.string.live_feel_heartbeat_detail else R.string.live_feel_heartbeat_unavailable),
                style = NoopType.footnote, color = Palette.textTertiary,
            )
        }
        Switch(checked = enabled && available, onCheckedChange = null, enabled = available)
    }
}
