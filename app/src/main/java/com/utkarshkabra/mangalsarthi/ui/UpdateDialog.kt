package com.utkarshkabra.mangalsarthi.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.later
import com.utkarshkabra.mangalsarthi.i18n.tryAgain
import com.utkarshkabra.mangalsarthi.i18n.updateAllow
import com.utkarshkabra.mangalsarthi.i18n.updateAllowHelp
import com.utkarshkabra.mangalsarthi.i18n.updateBody
import com.utkarshkabra.mangalsarthi.i18n.updateDownloading
import com.utkarshkabra.mangalsarthi.i18n.updateFailed
import com.utkarshkabra.mangalsarthi.i18n.updateInstallHint
import com.utkarshkabra.mangalsarthi.i18n.updateNow
import com.utkarshkabra.mangalsarthi.i18n.updateOpenInstaller
import com.utkarshkabra.mangalsarthi.i18n.updateTitle
import com.utkarshkabra.mangalsarthi.share.PlanLink
import com.utkarshkabra.mangalsarthi.share.Updates
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import kotlinx.coroutines.launch
import java.io.File

private enum class Stage { ASK, DOWNLOADING, NEED_PERMISSION, READY, FAILED }

/**
 * "A new version is ready": downloads the update inside the app and opens Android's installer.
 * Android always shows its own install screen; an app cannot update itself silently.
 */
@Composable
fun UpdateDialog(rel: Updates.Release, onLater: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val progress by Updates.progress.collectAsState()
    var stage by remember(rel) { mutableStateOf(Stage.ASK) }
    var apk by remember(rel) { mutableStateOf<File?>(null) }

    fun install(f: File) {
        if (Updates.canInstall(context)) {
            Updates.install(context, f)
            stage = Stage.READY
        } else {
            stage = Stage.NEED_PERMISSION
        }
    }

    fun start() {
        stage = Stage.DOWNLOADING
        scope.launch {
            val f = Updates.download(context, rel)
            if (f == null) stage = Stage.FAILED else { apk = f; install(f) }
        }
    }

    // Back from Android's "install unknown apps" setting: carry on if it was allowed.
    LifecycleResumeEffect(stage, apk) {
        val f = apk
        if (stage == Stage.NEED_PERMISSION && f != null && Updates.canInstall(context)) {
            Updates.install(context, f)
            stage = Stage.READY
        }
        onPauseOrDispose { }
    }

    AlertDialog(
        onDismissRequest = { if (stage != Stage.DOWNLOADING) onLater() },
        properties = DialogProperties(dismissOnClickOutside = false),
        icon = { Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(s.updateTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (stage) {
                    Stage.ASK -> Text(s.updateBody(rel.versionName))
                    Stage.DOWNLOADING -> {
                        Text(s.updateDownloading)
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    }
                    Stage.NEED_PERMISSION -> Text(s.updateAllowHelp)
                    Stage.READY -> Text(s.updateInstallHint)
                    Stage.FAILED -> Text(s.updateFailed)
                }
            }
        },
        confirmButton = {
            when (stage) {
                Stage.ASK -> Button(onClick = { start() }) { Text(s.updateNow) }
                Stage.DOWNLOADING -> {}
                Stage.NEED_PERMISSION -> Button(onClick = { Updates.openInstallPermission(context) }) { Text(s.updateAllow) }
                Stage.READY -> Button(onClick = { apk?.let { Updates.install(context, it) } }) { Text(s.updateOpenInstaller) }
                Stage.FAILED -> Button(onClick = { start() }) { Text(s.tryAgain) }
            }
        },
        dismissButton = {
            when (stage) {
                Stage.DOWNLOADING -> {}
                Stage.FAILED -> TextButton(onClick = { WhatsApp.openUrl(context, PlanLink.APK); onLater() }) { Text(s.download) }
                else -> TextButton(onClick = onLater) { Text(s.later) }
            }
        },
    )
}
