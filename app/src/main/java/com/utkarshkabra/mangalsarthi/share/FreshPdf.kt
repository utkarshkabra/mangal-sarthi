package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import androidx.core.content.FileProvider
import java.io.File

/**
 * Moves a made PDF into a folder of its own, so each one has a new link while keeping its plain name.
 * WhatsApp and PDF viewers remember a file by its link; with the same link every time they could show
 * an older copy (old room slips after guests were removed). Folders older than a day are cleared.
 */
object FreshPdf {
    fun move(context: Context, r: PlanPdf.Result): PlanPdf.Result = runCatching {
        val root = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val dayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        root.listFiles()?.filter { it.isDirectory && it.lastModified() < dayAgo }?.forEach { it.deleteRecursively() }
        val dir = File(root, System.currentTimeMillis().toString()).apply { mkdirs() }
        val file = File(dir, r.file.name)
        if (!r.file.renameTo(file)) { r.file.copyTo(file, overwrite = true); r.file.delete() }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".plans", file)
        PlanPdf.Result(file, uri, r.pages, r.title)
    }.getOrDefault(r)
}
