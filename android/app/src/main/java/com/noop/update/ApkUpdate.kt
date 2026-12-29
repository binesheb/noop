package com.noop.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Fork release identity is deliberately restricted to the package actually published. */
internal object ApkTrust {
    const val PACKAGE = "com.noop.whoop.staging"

    data class Identity(val pkg: String, val code: Long, val name: String, val minSdk: Int, val signers: Set<String>)

    fun compatible(installed: Identity, candidate: Identity, version: String, sdk: Int): Boolean =
        installed.pkg == PACKAGE && candidate.pkg == installed.pkg &&
            candidate.code > installed.code && candidate.name == "$version-staging" &&
            candidate.minSdk in 1..sdk && installed.signers.isNotEmpty() &&
            candidate.signers == installed.signers

    fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }

    @Suppress("DEPRECATION")
    private fun identity(info: PackageInfo): Identity {
        val current = if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.apkContentsSigners else info.signatures
        return Identity(info.packageName, if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong(),
            info.versionName.orEmpty(), info.applicationInfo?.minSdkVersion ?: 0,
            current.orEmpty().map { hex(MessageDigest.getInstance("SHA-256").digest(it.toByteArray())) }.toSet())
    }

    fun digestMatches(file: File, expected: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return hex(digest.digest()) == expected
    }

    @Suppress("DEPRECATION")
    fun verify(context: Context, apk: UpdateCheck.Apk, file: File) {
        require(UpdateCheck.validApk(apk) && file.length() == apk.size && digestMatches(file, apk.digest))
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val installed = identity(pm.getPackageInfo(context.packageName, flags))
        val candidate = identity(requireNotNull(pm.getPackageArchiveInfo(file.absolutePath, flags)))
        require(compatible(installed, candidate, apk.version, Build.VERSION.SDK_INT))
    }

    fun installer(context: Context, file: File): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}

/** One user-initiated private-cache download. Partial files are never shared with the installer. */
internal object ApkUpdate {
    data class Progress(val bytes: Long, val total: Long, val bytesPerSecond: Long) {
        val etaSeconds: Long? get() = if (bytesPerSecond > 0) (total - bytes) / bytesPerSecond else null
    }

    suspend fun download(context: Context, apk: UpdateCheck.Apk, progress: (Progress) -> Unit): File =
        withContext(Dispatchers.IO) {
            require(UpdateCheck.validApk(apk))
            require(context.packageName == ApkTrust.PACKAGE)
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            require(dir.isDirectory && dir.usableSpace > apk.size + 32L * 1024 * 1024)
            val partial = File(dir, "download.part")
            val ready = File(dir, "verified.apk")
            partial.delete()
            ready.delete()
            var completed = false
            try {
                var url = apk.url
                var redirects = 0
                val start = System.nanoTime()
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = false
                        connectTimeout = 8_000
                        readTimeout = 8_000
                        setRequestProperty("Accept-Encoding", "identity")
                    }
                    try {
                        val status = conn.responseCode
                        if (status in setOf(301, 302, 303, 307, 308)) {
                            val next = requireNotNull(conn.getHeaderField("Location"))
                            require(++redirects <= 4 && UpdateCheck.allowedRedirect(next))
                            url = next
                            continue
                        }
                        require(status == 200)
                        val length = conn.contentLengthLong
                        require(length < 0 || length == apk.size)
                        var count = 0L
                        var lastReport = 0L
                        conn.inputStream.use { input ->
                            partial.outputStream().use { output ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    currentCoroutineContext().ensureActive()
                                    val elapsed = System.nanoTime() - start
                                    require(elapsed < 15L * 60 * 1_000_000_000)
                                    val n = input.read(buffer)
                                    if (n < 0) break
                                    count += n
                                    require(count <= apk.size)
                                    output.write(buffer, 0, n)
                                    if (elapsed - lastReport >= 250_000_000L || count == apk.size) {
                                        lastReport = elapsed
                                        progress(Progress(count, apk.size, if (elapsed > 0) (count * 1_000_000_000L / elapsed) else 0))
                                    }
                                }
                            }
                        }
                        require(count == apk.size)
                        currentCoroutineContext().ensureActive()
                        ApkTrust.verify(context, apk, partial)
                        currentCoroutineContext().ensureActive()
                        require(partial.renameTo(ready))
                        completed = true
                        return@withContext ready
                    } finally {
                        conn.disconnect()
                    }
                }
                @Suppress("UNREACHABLE_CODE")
                error("No APK")
            } finally {
                partial.delete()
                if (!completed) ready.delete()
            }
        }
}
