package com.noop.ui

import android.os.SystemClock
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.noop.ble.LiveHrObservation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Pure eligibility and cadence for a decorative live-HR cue, not measured beat timing. */
internal object DeviceHeartbeatHaloPolicy {
    private const val FRESH_MS = 5_000L

    fun remainingMs(
        sample: LiveHrObservation?,
        connectedAddress: String?,
        activeIsWhoop: Boolean,
        connected: Boolean,
        nowElapsedMs: Long,
    ): Long? {
        if (!connected || !activeIsWhoop || sample == null || connectedAddress.isNullOrBlank() ||
            !sample.deviceAddress.equals(connectedAddress, ignoreCase = true) ||
            sample.bpm !in 30..220 || sample.receivedElapsedMs < 0L ||
            nowElapsedMs < sample.receivedElapsedMs
        ) return null
        val age = nowElapsedMs - sample.receivedElapsedMs
        return (FRESH_MS - age).takeIf { it > 0L }
    }

    // Keep the rim gentle, even at very high HR: at most 2.5 low-contrast cycles per second.
    fun periodMs(bpm: Int): Int = (60_000 / bpm.coerceIn(30, 220)).coerceAtLeast(400)
}

private data class DeviceHeartbeatInput(
    val sample: LiveHrObservation?,
    val connectedAddress: String?,
    val activeIsWhoop: Boolean,
    val connected: Boolean,
)

/** Collect only in the visible device control. Stable BPM renews the expiry without restarting motion. */
@Composable
internal fun rememberDeviceHeartbeatBpm(viewModel: AppViewModel): Int? {
    val owner = LocalLifecycleOwner.current
    val bpm by produceState<Int?>(null, viewModel, owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            try {
                combine(
                    viewModel.ble.liveHrObservation,
                    viewModel.ble.connectedPeripheralAddress,
                    viewModel.activeIsWhoop,
                    viewModel.live.map { it.connected }.distinctUntilChanged(),
                ) { sample, address, active, connected ->
                    DeviceHeartbeatInput(sample, address, active, connected)
                }.collectLatest { input ->
                    val remaining = DeviceHeartbeatHaloPolicy.remainingMs(
                        input.sample, input.connectedAddress, input.activeIsWhoop,
                        input.connected, SystemClock.elapsedRealtime(),
                    )
                    value = if (remaining != null) input.sample?.bpm else null
                    if (remaining != null) {
                        delay(remaining)
                        value = null
                    }
                }
            } finally {
                // A suspended collector must never leave a stale pulse visible when the activity resumes.
                value = null
            }
        }
    }
    return bpm
}

/** Quiet inner rim, with no layout, input or accessibility-announcement surface of its own. */
@Composable
internal fun DeviceHeartbeatHalo(bpm: Int, modifier: Modifier = Modifier) {
    val still = rememberPoseStill()
    val phase = if (still) null else {
        val transition = rememberInfiniteTransition()
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(DeviceHeartbeatHaloPolicy.periodMs(bpm) / 2, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        )
    }
    Canvas(modifier) {
        // Read animation state in draw, not in composition. Never obscure the charge arc or label.
        val alpha = if (still) 0.28f else 0.10f + (phase?.value ?: 0f) * 0.20f
        val stroke = 1.5.dp.toPx()
        val radius = size.minDimension / 2f - 1.4.dp.toPx()
        if (radius > 0f) {
            drawCircle(Color.White.copy(alpha = alpha), radius = radius, style = Stroke(width = stroke))
        }
    }
}
