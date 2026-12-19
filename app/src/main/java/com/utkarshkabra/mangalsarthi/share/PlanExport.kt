package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.utkarshkabra.mangalsarthi.data.AppJson
import com.utkarshkabra.mangalsarthi.data.Occasion
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.File

/**
 * The whole plan as one readable file, for the organiser to keep as a copy or to hand to someone who prepares
 * updates (like a plan file). It goes only where the organiser sends it; the app sends it nowhere by itself.
 * Live-sync keys are not part of a plan, so they are never in this file.
 */
object PlanExport {

    fun share(context: Context, o: Occasion, chooserTitle: String) {
        val plan = AppJson.encodeToJsonElement(Occasion.serializer(), o)
        val doc = JsonObject(mapOf(
            "mangalSarthiExport" to JsonPrimitive(1),
            "exportedAt" to JsonPrimitive(System.currentTimeMillis()),
            "plan" to plan,
        ))
        val dir = File(context.cacheDir, "plans").apply { mkdirs() }
        val dayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        dir.listFiles()?.filter { it.lastModified() < dayAgo }?.forEach { it.delete() }
        val safeName = o.name.replace(Regex("""[\\/:*?"<>|\r\n]"""), " ").trim().ifBlank { "plan" }
        val file = File(dir, "$safeName - copy.json")
        file.writeText(doc.toString())
        val uri = FileProvider.getUriForFile(context, context.packageName + ".plans", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
