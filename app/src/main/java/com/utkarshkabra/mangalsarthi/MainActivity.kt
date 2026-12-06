package com.utkarshkabra.mangalsarthi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.IntentCompat
import com.utkarshkabra.mangalsarthi.share.PlanFile
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.AppRoot
import kotlinx.coroutines.flow.MutableStateFlow

/** Things that arrive from outside the app (links, shares, notification taps) for the UI to act on. */
object AppEvents {
    val incomingText = MutableStateFlow<String?>(null)
    data class DutyRef(val occ: String, val event: String, val duty: String)
    val openDuty = MutableStateFlow<DutyRef?>(null)
    val openOccasion = MutableStateFlow<String?>(null)
}

class MainActivity : ComponentActivity() {
    companion object {
        const val ACTION_OPEN_DUTY = "com.utkarshkabra.mangalsarthi.OPEN_DUTY"
        const val ACTION_SHARE_TEXT = "com.utkarshkabra.mangalsarthi.SHARE_TEXT"
        const val ACTION_OPEN_OCCASION = "com.utkarshkabra.mangalsarthi.OPEN_OCCASION"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Every screen has a coloured bar at the top, so the clock and battery icons are always white.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        if (savedInstanceState == null) handle(intent)
        setContent { AppRoot() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        when (intent?.action) {
            ACTION_SHARE_TEXT -> intent.getStringExtra("text")?.let { WhatsApp.share(this, it) }
            ACTION_OPEN_DUTY -> {
                val occ = intent.getStringExtra("occ")
                val ev = intent.getStringExtra("event")
                val duty = intent.getStringExtra("duty")
                if (occ != null && ev != null && duty != null) AppEvents.openDuty.value = AppEvents.DutyRef(occ, ev, duty)
            }
            ACTION_OPEN_OCCASION -> intent.getStringExtra("occ")?.let { AppEvents.openOccasion.value = it }
            Intent.ACTION_VIEW -> {
                val uri = intent.data
                if (uri != null && uri.scheme == "content") readFile(uri, null) else AppEvents.incomingText.value = intent.dataString
            }
            Intent.ACTION_SEND -> {
                val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                val stream = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                if (stream != null) readFile(stream, text) else AppEvents.incomingText.value = text
            }
        }
    }

    /** A plan file tapped in WhatsApp, or shared to us. Read off the main thread; it is small. */
    private fun readFile(uri: Uri, fallback: String?) {
        Thread {
            val content = PlanFile.read(applicationContext, uri)
            AppEvents.incomingText.value = content ?: fallback ?: ""
        }.start()
    }
}
