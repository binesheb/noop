package com.noop.update

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.time.LocalDate

class NativeUpdaterTest {
    private val version = "12.1.11"
    private val tag = "v$version"
    private val url = "https://github.com/binesheb/noop/releases/download/$tag/NOOP-android-$tag.apk"
    private val hash = "a".repeat(64)
    private fun asset() = JSONObject().put("name", "NOOP-android-$tag.apk")
        .put("state", "uploaded").put("browser_download_url", url).put("size", 123L)
        .put("digest", "sha256:$hash")
    private fun release(a: JSONObject = asset()) = JSONObject()
        .put("draft", false).put("prerelease", false).put("tag_name", tag)
        .put("html_url", "https://github.com/binesheb/noop/releases/tag/$tag")
        .put("assets", JSONArray().put(a))
    private fun parse(json: JSONObject) = UpdateCheck.parse(json, "12.1.10-staging")

    @Test fun selectsOnlyStableForkApk() {
        val available = parse(release()) as UpdateCheck.Result.Available
        assertEquals(version, available.version)
        assertEquals(hash, available.apk.digest)
        assertEquals(123L, available.apk.size)
        assertEquals(UpdateCheck.Result.Failed, parse(release().put("draft", true)))
        assertEquals(UpdateCheck.Result.Failed, parse(release().put("prerelease", true)))
        assertEquals(UpdateCheck.Result.Failed, parse(release().put("tag_name", "v12.1.11-beta")))
        assertEquals(UpdateCheck.Result.Failed, parse(release().put("tag_name", "v99999999999999999.0")))
        assertTrue(UpdateCheck.parse(release(), "12.1.11-staging") is UpdateCheck.Result.UpToDate)
        assertTrue(UpdateCheck.parse(release(), "12.2.0-staging") is UpdateCheck.Result.UpToDate)
    }

    @Test fun rejectsMissingAmbiguousOrUntrustedAsset() {
        assertEquals(UpdateCheck.Result.Failed, parse(release().put("assets", JSONArray())))
        assertEquals(UpdateCheck.Result.Failed, parse(release().put("assets", JSONArray().put(asset()).put(asset()))))
        for (bad in listOf(asset().put("name", "NOOP-ios-unsigned-v12.1.11.ipa"),
            asset().put("browser_download_url", "https://evil.example/update.apk"),
            asset().put("digest", ""), asset().put("digest", "sha256:abcd"),
            asset().put("size", -1), asset().put("size", UpdateCheck.MAX_APK_BYTES + 1),
            asset().put("state", "new"))) assertEquals(UpdateCheck.Result.Failed, parse(release(bad)))
    }

    @Test fun rejectsUnsafeRedirects() {
        assertTrue(UpdateCheck.allowedRedirect("https://release-assets.githubusercontent.com/a?token=x"))
        for (bad in listOf("http://release-assets.githubusercontent.com/a",
            "https://release-assets.githubusercontent.com.evil.example/a",
            "https://release-assets.githubusercontent.com@evil.example/a",
            "https://release-assets.githubusercontent.com:444/a", "file:///data/local.apk",
            "https://github.com/other/repo/releases/download/v2/app.apk"))
            assertFalse(UpdateCheck.allowedRedirect(bad))
    }

    @Test fun exactIdentityAndSigningRequired() {
        val old = ApkTrust.Identity(ApkTrust.PACKAGE, 568, "12.1.10-staging", 26, setOf("signer"))
        val next = old.copy(code = 569, name = "$version-staging")
        assertTrue(ApkTrust.compatible(old, next, version, 34))
        for (bad in listOf(next.copy(pkg = "com.noop.whoop"), next.copy(code = 568),
            next.copy(name = "12.1.12-staging"), next.copy(minSdk = 35),
            next.copy(signers = setOf("other")), next.copy(signers = emptySet()),
            next.copy(signers = setOf("signer", "extra"))))
            assertFalse(ApkTrust.compatible(old, bad, version, 34))
        assertFalse(ApkTrust.compatible(old.copy(pkg = "com.noop.whoop"), next, version, 34))
    }

    @Test fun hashesActualBytesNotFilename() {
        val file = File.createTempFile("noop-update", ".apk")
        try {
            file.writeText("abc")
            val expected = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
            assertTrue(ApkTrust.digestMatches(file, expected))
            file.writeText("abcd")
            assertFalse(ApkTrust.digestMatches(file, expected))
        } finally { file.delete() }
    }

    @Test fun transferRateUsesMeasuredElapsedTimeAndRoundsRemainingUp() {
        val progress = ApkUpdate.Progress.measured(99, 100, 2_000_000_000L)
        assertEquals(49L, progress.bytesPerSecond)
        assertEquals(1L, progress.etaSeconds)
        assertEquals(3L, ApkUpdate.Progress(1, 10, 3).etaSeconds)
        assertEquals(4L, ApkUpdate.Progress(1, 11, 3).etaSeconds)
    }

    @Test fun transferRateIsShownOnlyDuringAnActuallyMeasuredIncompleteDownload() {
        assertEquals(49L, ApkUpdate.Progress.measured(99, 100, 2_000_000_000L).transferRate)
        assertNull(ApkUpdate.Progress(0, 100, 50).transferRate)
        assertNull(ApkUpdate.Progress(50, 100, 0).transferRate)
        assertNull(ApkUpdate.Progress(100, 100, 50).transferRate)
        assertNull(ApkUpdate.Progress(101, 100, 50).transferRate)
        assertNull(ApkUpdate.Progress(1, 0, 50).transferRate)
    }

    @Test fun downloadEtaIsAbsentBeforeMeasurementAndDuringVerification() {
        assertNull(ApkUpdate.Progress(0, 100, 0).etaSeconds)
        assertNull(ApkUpdate.Progress.measured(50, 100, 0).etaSeconds)
        assertNull(ApkUpdate.Progress.measured(100, 100, 2_000_000_000L).etaSeconds)
        assertNull(ApkUpdate.Progress(101, 100, 50).etaSeconds)
        assertNull(ApkUpdate.Progress(1, 0, 50).etaSeconds)
        assertNull(ApkUpdate.Progress.measured(50, 100, -1).etaSeconds)
    }

    @Test fun reminderIsLocalCalendarDateNotElapsedHours() {
        val day = LocalDate.of(2026, 3, 29)
        assertTrue(UpdateWatch.reminderSuppressed(day.toString(), day.toString()))
        assertFalse(UpdateWatch.reminderSuppressed(day.toString(), day.plusDays(1).toString()))
        assertFalse(UpdateWatch.reminderSuppressed(day.toString(), day.minusDays(1).toString()))
        assertFalse(UpdateWatch.reminderSuppressed(null, day.toString()))
    }
}
