package com.noop.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.resume

/** Public, unauthenticated fork metadata. Automatic and manual callers share the same bounded read. */
object UpdateCheck {
    internal const val ENDPOINT = "https://api.github.com/repos/binesheb/noop/releases/latest"
    internal const val MAX_APK_BYTES = 512L * 1024 * 1024
    private const val MAX_METADATA_BYTES = 1024 * 1024
    private val stableVersion = Regex("[0-9]{1,9}(\\.[0-9]{1,9}){1,2}")
    private val requestRunning = java.util.concurrent.atomic.AtomicBoolean(false)
    private val sha256 = Regex("[0-9a-f]{64}")

    data class Apk(val version: String, val url: String, val size: Long, val digest: String)

    sealed interface Result {
        data class UpToDate(val version: String) : Result
        data class Available(val version: String, val url: String, val notes: String, val apk: Apk) : Result
        object Failed : Result
    }

    // The waiter times out independently of the blocking socket. The worker has short socket
    // timeouts and a bounded response, and never modifies UI or preferences.
    suspend fun check(currentVersion: String): Result = withTimeoutOrNull(10_000L) {
        suspendCancellableCoroutine<Result> { continuation ->
            if (!requestRunning.compareAndSet(false, true)) {
                continuation.resume(Result.Failed)
            } else {
                Dispatchers.IO.dispatch(EmptyCoroutineContext, Runnable {
                    val result = try {
                        runCatching { fetch(currentVersion) }.getOrDefault(Result.Failed)
                    } finally {
                        requestRunning.set(false)
                    }
                    if (continuation.isActive) continuation.resume(result)
                })
            }
        }
    } ?: Result.Failed

    private fun fetch(currentVersion: String): Result {
        val conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = 4_000
            readTimeout = 4_000
            setRequestProperty("Accept", "application/vnd.github+json")
        }
        try {
            if (conn.responseCode != 200) return Result.Failed
            val deadline = System.nanoTime() + 9_000_000_000L
            val bytes = conn.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                while (true) {
                    if (System.nanoTime() > deadline) return Result.Failed
                    val n = input.read(buf)
                    if (n < 0) break
                    if (out.size() + n > MAX_METADATA_BYTES) return Result.Failed
                    out.write(buf, 0, n)
                }
                out.toByteArray()
            }
            return parse(JSONObject(String(bytes, Charsets.UTF_8)), currentVersion)
        } finally {
            conn.disconnect()
        }
    }

    internal fun parse(json: JSONObject, currentVersion: String): Result {
        if (json.optBoolean("draft", true) || json.optBoolean("prerelease", true)) return Result.Failed
        val tag = json.optString("tag_name")
        val version = tag.removePrefix("v")
        if (!stableVersion.matches(version) || tag != "v$version") return Result.Failed
        val page = "https://github.com/binesheb/noop/releases/tag/$tag"
        if (json.optString("html_url") != page) return Result.Failed
        if (!isNewer(version, currentVersion)) return Result.UpToDate(currentVersion)
        val assets = json.optJSONArray("assets") ?: return Result.Failed
        val name = "NOOP-android-$tag.apk"
        val matches = (0 until assets.length()).mapNotNull { assets.optJSONObject(it) }
            .filter { it.optString("name") == name }
        val asset = matches.singleOrNull() ?: return Result.Failed
        val apk = Apk(version, asset.optString("browser_download_url"), asset.optLong("size"),
            asset.optString("digest").removePrefix("sha256:"))
        if (asset.optString("state") != "uploaded" ||
            !asset.optString("digest").startsWith("sha256:") || !validApk(apk)) return Result.Failed
        return Result.Available(version, page, cleanNotes(json.optString("body")), apk)
    }

    internal fun validApk(apk: Apk): Boolean =
        stableVersion.matches(apk.version) && apk.size in 1..MAX_APK_BYTES &&
            sha256.matches(apk.digest) &&
            apk.url == "https://github.com/binesheb/noop/releases/download/v${apk.version}/NOOP-android-v${apk.version}.apk"

    /** Only HTTPS GitHub's release object hosts; no userinfo, arbitrary port or other origins. */
    internal fun allowedRedirect(url: String): Boolean = runCatching {
        val uri = URI(url)
        uri.scheme == "https" && uri.rawUserInfo == null && uri.port == -1 &&
            uri.rawFragment == null && uri.host in setOf(
                "release-assets.githubusercontent.com", "objects.githubusercontent.com",
                "github-releases.githubusercontent.com",
            )
    }.getOrDefault(false)

    /** Numeric versions, with installed build suffixes tolerated. Invalid versions never win. */
    fun isNewer(latest: String, current: String): Boolean {
        val a = segments(latest) ?: return false
        val b = segments(current) ?: return false
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private fun segments(s: String): List<Int>? {
        val number = s.trim().removePrefix("v").removePrefix("V").substringBefore('-').substringBefore('+')
        if (!stableVersion.matches(number)) return null
        return number.split(".").map { it.toInt() }
    }

    fun cleanNotes(body: String): String {
        var s = body.substringBefore("Downloads")
        for (marker in listOf("**", "## ", "# ")) s = s.replace(marker, "")
        s = s.trim()
        return if (s.length > 700) s.take(700).trim() + "…" else s
    }
}
