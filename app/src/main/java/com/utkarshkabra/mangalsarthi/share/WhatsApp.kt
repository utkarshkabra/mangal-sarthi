package com.utkarshkabra.mangalsarthi.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Samples
import com.utkarshkabra.mangalsarthi.i18n.Langs
import com.utkarshkabra.mangalsarthi.i18n.sampleNumber

object WhatsApp {
    private val packages = listOf("com.whatsapp", "com.whatsapp.w4b")

    private fun installed(context: Context): String? = packages.firstOrNull { pkg ->
        try {
            context.packageManager.getPackageInfo(pkg, 0); true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Opens WhatsApp with the text ready; the user picks the group or person and taps Send.
     * A big plan inside the text goes as an attached file instead (see [PlanFile]).
     * [jid] opens a chat with one person straight away.
     */
    fun share(context: Context, text: String, chooserTitle: String = "", jid: String? = null) {
        val file = if (text.contains(PlanLink.MARKER)) PlanFile.prepare(context, text) else null
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, file?.second ?: text)
            if (file != null) {
                putExtra(Intent.EXTRA_STREAM, file.first)
                clipData = ClipData.newRawUri("", file.first)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (jid != null) putExtra("jid", jid)
        }
        val pkg = installed(context)
        val intent = if (pkg != null) send.setPackage(pkg) else Intent.createChooser(send, chooserTitle)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent.createChooser(send, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    /** A sample plan's number may belong to someone real: say so instead of calling or messaging it. */
    private fun invented(context: Context, phone: String): Boolean {
        if (!Samples.isInvented(phone)) return false
        Toast.makeText(context, Langs.of(Prefs.profile.value.lang).sampleNumber, Toast.LENGTH_LONG).show()
        return true
    }

    /** Opens a chat with one person (10-digit Indian number) with the text ready. */
    fun chat(context: Context, phone: String, text: String) {
        if (invented(context, phone)) return
        if ((text.contains(PlanLink.MARKER) || text.length > 1800) && installed(context) != null) {
            share(context, text, jid = "91$phone@s.whatsapp.net")
            return
        }
        val uri = Uri.parse("https://wa.me/91$phone?text=" + Uri.encode(text))
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        installed(context)?.let { intent.setPackage(it) }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun sms(context: Context, phone: String, text: String) {
        if (invented(context, phone)) return
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone")).putExtra("sms_body", text)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(intent) } catch (_: ActivityNotFoundException) { }
    }

    fun call(context: Context, phone: String) {
        if (phone.isBlank() || invented(context, phone)) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(intent) } catch (_: ActivityNotFoundException) { }
    }

    fun openUrl(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, url, Toast.LENGTH_LONG).show()
        }
    }
}
