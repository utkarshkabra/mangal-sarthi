package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File

/**
 * The Google Play version: Play Store installs every update, so this version never looks for,
 * downloads or installs one itself. It has the same shape as the GitHub version's updater so the
 * screens build unchanged; nothing here touches the network, and no update is ever offered.
 */
object Updates {
    data class Release(val versionName: String, val buildNumber: Int)

    val available = MutableStateFlow<Release?>(null)
    val prompt = MutableStateFlow<Release?>(null)
    val progress = MutableStateFlow(0f)

    suspend fun latest(): Release? = null
    suspend fun newerThanInstalled(): Release? = null
    suspend fun checkOnOpen() {}
    fun snooze(rel: Release) { prompt.value = null }
    suspend fun download(context: Context, rel: Release): File? = null
    fun canInstall(context: Context): Boolean = false
    fun openInstallPermission(context: Context) {}
    fun install(context: Context, apk: File) {}
}
