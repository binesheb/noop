package com.noop.ui

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.noop.BuildConfig
import com.noop.R
import com.noop.update.UpdateCheck
import com.noop.update.UpdateController

internal val LocalUpdateController = compositionLocalOf<UpdateController?> { null }

@Composable
internal fun AndroidUpdateDialog(controller: UpdateController) {
    val state = controller.state
    if (state == UpdateController.State.Idle) return
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) controller.permissionReturned()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    val release = when (state) {
        is UpdateController.State.Available -> state.release
        is UpdateController.State.Downloading -> state.release
        is UpdateController.State.DownloadFailed -> state.release
        is UpdateController.State.Ready -> state.release
        is UpdateController.State.Permission -> state.ready.release
        is UpdateController.State.InstallFailed -> state.release
        else -> null
    }
    AlertDialog(
        onDismissRequest = controller::later,
        containerColor = Palette.surfaceBase,
        title = {
            Text(stringResource(R.string.l10n_settings_screen_check_for_updates_736b9062),
                style = NoopType.title2, color = Palette.textPrimary)
        },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (release != null) {
                    Text(stringResource(R.string.updater_versions, BuildConfig.VERSION_NAME, release.version),
                        style = NoopType.subhead, color = Palette.textPrimary)
                    Text(Formatter.formatFileSize(context, release.apk.size),
                        style = NoopType.caption, color = Palette.textSecondary)
                }
                when (state) {
                    UpdateController.State.Checking -> {
                        UpdateActivityIndicator()
                        Text(stringResource(R.string.updater_checking), color = Palette.textSecondary)
                    }
                    UpdateController.State.Offline -> Text(stringResource(R.string.updater_offline), color = Palette.textSecondary)
                    UpdateController.State.Failed -> Text(stringResource(R.string.l10n_settings_screen_couldn_t_check_try_again_b3c885d9), color = Palette.statusWarning)
                    UpdateController.State.Unsupported -> Text(stringResource(R.string.updater_incompatible), color = Palette.statusWarning)
                    is UpdateController.State.Current -> Text(stringResource(R.string.l10n_settings_screen_you_re_on_the_latest_r_027a82be, state.version), color = Palette.textSecondary)
                    is UpdateController.State.Available -> {
                        if (state.release.notes.isNotBlank()) Text(state.release.notes, style = NoopType.footnote, color = Palette.textSecondary)
                    }
                    is UpdateController.State.Downloading -> {
                        val p = state.progress
                        LinearProgressIndicator(progress = (p.bytes.toFloat() / p.total).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxWidth(), color = Palette.accent)
                        Text(stringResource(R.string.updater_progress, Formatter.formatFileSize(context, p.bytes),
                            Formatter.formatFileSize(context, p.total)), color = Palette.textPrimary)
                        p.transferRate?.let { rate ->
                            Text(stringResource(R.string.updater_speed, Formatter.formatFileSize(context, rate)),
                                color = Palette.textSecondary)
                        }
                        p.etaSeconds?.let { Text(stringResource(R.string.updater_eta, it), color = Palette.textSecondary) }
                        if (p.bytes == p.total) Text(stringResource(R.string.updater_verifying), color = Palette.textSecondary)
                    }
                    is UpdateController.State.Ready -> Text(stringResource(R.string.updater_ready), color = Palette.textPrimary)
                    is UpdateController.State.Permission -> Text(stringResource(R.string.updater_permission), color = Palette.textPrimary)
                    is UpdateController.State.DownloadFailed, is UpdateController.State.InstallFailed ->
                        Text(stringResource(R.string.updater_failed), color = Palette.statusWarning)
                    UpdateController.State.Installing -> {
                        UpdateActivityIndicator()
                        Text(stringResource(R.string.updater_verifying), color = Palette.textPrimary)
                    }
                    UpdateController.State.Idle -> Unit
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateController.State.Available -> NoopButton(stringResource(R.string.l10n_settings_screen_download_a479c9c3)) { controller.download(state.release) }
                is UpdateController.State.DownloadFailed -> NoopButton(stringResource(R.string.l10n_add_device_wizard_try_again_042c862e)) { controller.download(state.release) }
                is UpdateController.State.InstallFailed -> NoopButton(stringResource(R.string.l10n_add_device_wizard_try_again_042c862e)) { controller.download(state.release) }
                is UpdateController.State.Ready -> NoopButton(stringResource(R.string.updater_install)) { controller.install(state) }
                is UpdateController.State.Permission -> NoopButton(stringResource(R.string.l10n_settings_screen_settings_c7f73bb5)) { controller.openPermission(state.ready, context) }
                UpdateController.State.Offline, UpdateController.State.Failed -> NoopButton(stringResource(R.string.l10n_add_device_wizard_try_again_042c862e)) { controller.manual() }
                else -> Unit
            }
        },
        dismissButton = {
            if (state != UpdateController.State.Installing) {
                val label = when (state) {
                    is UpdateController.State.Available, is UpdateController.State.Ready,
                    is UpdateController.State.Permission, is UpdateController.State.DownloadFailed,
                    is UpdateController.State.InstallFailed -> R.string.updater_later
                    is UpdateController.State.Downloading, UpdateController.State.Checking -> R.string.l10n_settings_screen_cancel_77dfd213
                    else -> R.string.l10n_components_close_bbfa773e
                }
                NoopButton(stringResource(label), kind = NoopButtonKind.Tertiary, onClick = controller::later)
            }
        }
    )
}

/** An indeterminate update stage remains visible and accessible without continuous motion. */
@Composable
internal fun UpdateActivityIndicator(still: Boolean = rememberPoseStill()) {
    if (still) {
        // Same static indeterminate cue as the app-shell background sync host.
        Box(Modifier.width(Metrics.sparkWidthWide).height(Metrics.space2)
            .background(Palette.textTertiary).progressSemantics())
    } else {
        CircularProgressIndicator(color = Palette.accent)
    }
}
