package com.noop.update

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noop.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Activity-scoped single flight: rotation, Settings and startup share the same state. */
class UpdateController(application: Application) : AndroidViewModel(application) {
    internal sealed interface State {
        data object Idle : State
        data object Checking : State
        data object Offline : State
        data object Failed : State
        data object Unsupported : State
        data class Current(val version: String) : State
        data class Available(val release: UpdateCheck.Result.Available) : State
        data class Downloading(val release: UpdateCheck.Result.Available, val progress: ApkUpdate.Progress) : State
        data class DownloadFailed(val release: UpdateCheck.Result.Available) : State
        data class Ready(val release: UpdateCheck.Result.Available, val file: File) : State
        data class Permission(val ready: Ready) : State
        data class InstallFailed(val release: UpdateCheck.Result.Available) : State
        data object Installing : State
    }

    internal var state by mutableStateOf<State>(State.Idle)
        private set
    private val app = application
    private var job: Job? = null
    private var autoStarted = false

    private fun online(): Boolean = runCatching {
        val cm = app.getSystemService(ConnectivityManager::class.java) ?: return@runCatching false
        val capabilities = cm.getNetworkCapabilities(cm.activeNetwork)
        capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }.getOrDefault(false)

    fun automatic() {
        if (autoStarted) return
        autoStarted = true
        UpdateWatch.prune(app, BuildConfig.VERSION_NAME)
        if (job?.isActive == true || !UpdateWatch.isEnabled(app) || !online()) return
        val suppressed = UpdateWatch.remindedToday(app)
        if (!suppressed && UpdateWatch.due(app)) state = State.Checking
        job = viewModelScope.launch {
            val result = UpdateWatch.runIfDue(app, BuildConfig.VERSION_NAME)
            if (!UpdateWatch.isEnabled(app) || suppressed) {
                state = State.Idle
                return@launch
            }
            show(result, automatic = true)
            if (state is State.Current || state == State.Failed) {
                delay(1600)
                state = State.Idle
            }
        }
    }

    fun manual() {
        if (job?.isActive == true) return
        if (!online()) { state = State.Offline; return }
        state = State.Checking
        job = viewModelScope.launch {
            val result = UpdateCheck.check(BuildConfig.VERSION_NAME)
            UpdateWatch.rememberAvailable(app, result as? UpdateCheck.Result.Available)
            show(result, automatic = false)
        }
    }

    private fun show(result: UpdateCheck.Result?, automatic: Boolean) {
        state = when (result) {
            is UpdateCheck.Result.Available -> if (app.packageName == ApkTrust.PACKAGE)
                State.Available(result) else if (automatic) State.Idle else State.Unsupported
            is UpdateCheck.Result.UpToDate -> State.Current(result.version)
            UpdateCheck.Result.Failed -> State.Failed
            null -> State.Idle
        }
    }

    internal fun download(release: UpdateCheck.Result.Available) {
        if (job?.isActive == true) return
        state = State.Downloading(release, ApkUpdate.Progress(0, release.apk.size, 0))
        job = viewModelScope.launch {
            try {
                val file = ApkUpdate.download(app, release.apk) { progress ->
                    // Snapshot state is thread safe; only this active download writes progress.
                    state = State.Downloading(release, progress)
                }
                state = State.Ready(release, file)
            } catch (cancelled: CancellationException) {
                state = State.Available(release)
                throw cancelled
            } catch (_: Exception) {
                state = State.DownloadFailed(release)
            }
        }
    }

    fun cancelDownload() {
        if (state is State.Downloading) job?.cancel()
    }

    fun later() {
        if (job?.isActive == true) {
            if (state is State.Downloading) cancelDownload()
            else if (state == State.Checking || state is State.Current || state == State.Failed) { job?.cancel(); state = State.Idle }
            return
        }
        if (state is State.Available || state is State.DownloadFailed || state is State.Ready ||
            state is State.Permission || state is State.InstallFailed) UpdateWatch.remindLater(app)
        state = State.Idle
    }

    internal fun install(ready: State.Ready) {
        if (job?.isActive == true) return
        if (!app.packageManager.canRequestPackageInstalls()) {
            state = State.Permission(ready)
            return
        }
        state = State.Installing
        job = viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { ApkTrust.verify(app, ready.release.apk, ready.file) }
                val intent = ApkTrust.installer(app, ready.file)
                // Always require a visible, user-confirmed OS installer; never attempt silent install.
                app.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                state = State.Ready(ready.release, ready.file)
            } catch (cancelled: CancellationException) {
                state = ready
                throw cancelled
            } catch (_: Exception) {
                state = State.InstallFailed(ready.release)
            }
        }
    }

    internal fun permissionReturned() {
        val waiting = state as? State.Permission ?: return
        if (app.packageManager.canRequestPackageInstalls()) state = waiting.ready
    }

    internal fun openPermission(ready: State.Ready, context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${app.packageName}")))
        } catch (_: Exception) {
            state = State.Permission(ready)
        }
    }
}
