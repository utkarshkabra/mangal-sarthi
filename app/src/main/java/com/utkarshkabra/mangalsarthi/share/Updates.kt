package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.utkarshkabra.mangalsarthi.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Asks GitHub for the newest release, downloads it inside the app and opens Android's installer.
 * Sends nothing about the user or their plans.
 */
object Updates {
    private const val API = "https://api.github.com/repos/utkarshkabra/mangal-sarthi/releases/latest"
    private const val APK_NAME = "mangal-sarthi.apk"

    data class Release(val versionName: String, val buildNumber: Int) {
        /** The APK of exactly this release, so we install the version we announced. */
        val apkUrl: String get() = "https://github.com/utkarshkabra/mangal-sarthi/releases/download/v$versionName/$APK_NAME"
    }

    /** A newer release, if the last check found one (shown as a banner on the home screen). */
    val available = MutableStateFlow<Release?>(null)

    /** The release to ask about right now in the update popup. */
    val prompt = MutableStateFlow<Release?>(null)

    /** Download progress, 0 to 1. */
    val progress = MutableStateFlow(0f)

    private var lastCheck = 0L
    private var snoozedBuild = -1

    suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = URL(API).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val tag = Regex("\"tag_name\"\\s*:\\s*\"v?([0-9.]+)\"").find(body)?.groupValues?.get(1) ?: return@runCatching null
            val build = tag.substringAfterLast('.').toIntOrNull() ?: return@runCatching null
            Release(tag, build)
        }.getOrNull()
    }

    suspend fun newerThanInstalled(): Release? = latest()?.takeIf { it.buildNumber > BuildConfig.VERSION_CODE }

    /**
     * Called whenever the app comes to the front. Looks at most every 30 minutes, and asks
     * again about a version the user put off only after the app is closed and opened again.
     */
    suspend fun checkOnOpen() {
        if (System.currentTimeMillis() - lastCheck < 30 * 60 * 1000L) return
        val rel = newerThanInstalled()
        // Counted only once the answer arrived, so a check cut short by the app opening runs again.
        lastCheck = System.currentTimeMillis()
        if (rel == null) return
        available.value = rel
        if (rel.buildNumber != snoozedBuild && prompt.value == null) prompt.value = rel
    }

    /** "Later": don't ask about this version again until the app is opened afresh. */
    fun snooze(rel: Release) {
        snoozedBuild = rel.buildNumber
        prompt.value = null
    }

    /** Downloads the release APK into the app's cache. Returns null if it fails. */
    suspend fun download(context: Context, rel: Release): File? = withContext(Dispatchers.IO) {
        progress.value = 0f
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val out = File(dir, APK_NAME)

            // GitHub answers with a redirect to its file server; follow it ourselves.
            var url = URL(rel.apkUrl)
            var conn: HttpURLConnection
            var hops = 0
            while (true) {
                conn = url.openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = false
                conn.connectTimeout = 15000
                conn.readTimeout = 30000
                val code = conn.responseCode
                if (code in 300..399) {
                    val next = conn.getHeaderField("Location")
                    conn.disconnect()
                    check(next != null && ++hops <= 5) { "Too many redirects" }
                    url = URL(url, next)
                    continue
                }
                check(code == 200) { "HTTP $code" }
                break
            }
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                out.outputStream().use { output ->
                    val buf = ByteArray(64 * 1024)
                    var read = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        output.write(buf, 0, n)
                        read += n
                        if (total > 0) progress.value = (read.toFloat() / total).coerceIn(0f, 1f)
                    }
                }
            }
            conn.disconnect()

            // Make sure it really is Mangal Sarthi before handing it to the installer.
            val info = context.packageManager.getPackageArchiveInfo(out.path, 0)
            check(info?.packageName == context.packageName) { "Not our app" }
            progress.value = 1f
            out
        }.getOrNull()
    }

    /** Android asks once whether Mangal Sarthi may install updates. */
    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    fun openInstallPermission(context: Context) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: Exception) {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    /** Opens Android's own install screen; the user taps "Update" there. */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.plans", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
