package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.i18n.Langs
import com.utkarshkabra.mangalsarthi.i18n.copyPlanHelp
import com.utkarshkabra.mangalsarthi.i18n.fileHelp
import com.utkarshkabra.mangalsarthi.i18n.fileIntro
import java.io.File

/**
 * Big plans travel as a small text file attached to the WhatsApp message.
 * WhatsApp delivers files exactly as sent, while long text can arrive or be copied only in part.
 * Tapping the file in WhatsApp opens it in Mangal Sarthi; in any other app it shows how to get Mangal Sarthi.
 */
object PlanFile {
    private val BLOCK = Regex("""${PlanLink.MARKER}([A-Za-z0-9_\-.]+)""")
    private const val MAX_BYTES = 4 * 1024 * 1024

    /** The file to attach and the message to send with it, or null if [text] carries no plan. */
    fun prepare(context: Context, text: String): Pair<Uri, String>? = runCatching {
        val m = BLOCK.find(text) ?: return null
        val data = m.groupValues[1]
        val plan = PlanLink.decode(data) ?: return null
        val s = Langs.of(Prefs.profile.value.lang)

        val dir = File(context.cacheDir, "plans").apply { mkdirs() }
        val dayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        dir.listFiles()?.filter { it.lastModified() < dayAgo }?.forEach { it.delete() }
        val safeName = plan.name.replace(Regex("""[\\/:*?"<>|\r\n]"""), " ").trim().ifBlank { "plan" }
        val file = File(dir, "$safeName - Mangal Sarthi.txt")
        file.writeText(s.fileIntro(plan.name, PlanLink.APK) + "\n\n" + PlanLink.MARKER + data + "\n")
        val uri = FileProvider.getUriForFile(context, context.packageName + ".plans", file)

        val withHelp = s.copyPlanHelp + "\n\n" + m.value
        val message = if (text.contains(withHelp)) text.replace(withHelp, s.fileHelp) else text.replace(m.value, s.fileHelp)
        uri to message
    }.getOrNull()

    /** Reads a plan file (or any shared text file) that another app handed to us. */
    fun read(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val bytes = input.readNBytesCompat(MAX_BYTES)
            String(bytes, Charsets.UTF_8)
        }
    }.getOrNull()

    private fun java.io.InputStream.readNBytesCompat(max: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (out.size() < max) {
            val n = read(buf)
            if (n < 0) break
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }
}
