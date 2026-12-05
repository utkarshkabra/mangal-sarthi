package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Asks GitHub for the newest release. Sends nothing about the user or their plans. */
object Updates {
    private const val API = "https://api.github.com/repos/utkarshkabra/mangal-sarthi/releases/latest"

    data class Release(val versionName: String, val buildNumber: Int)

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
}
