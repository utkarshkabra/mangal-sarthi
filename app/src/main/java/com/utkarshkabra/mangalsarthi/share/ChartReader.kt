package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.utkarshkabra.mangalsarthi.data.Charts
import com.utkarshkabra.mangalsarthi.data.Xlsx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads train charts and kurta lists from PDFs and Excel files, on the phone. */
object ChartReader {

    /** Files picked on another screen (a chart picked under "फ़ाइल से भरें") for the chart screen to read. */
    val pending = kotlinx.coroutines.flow.MutableStateFlow<List<Uri>>(emptyList())

    fun isPdf(bytes: ByteArray) = bytes.size > 4 && String(bytes, 0, 4, Charsets.ISO_8859_1) == "%PDF"

    class Read(val tables: List<Charts.Table>, val files: List<String>)

    suspend fun read(context: Context, uris: List<Uri>): Read = withContext(Dispatchers.IO) {
        val names = ArrayList<String>()
        val tables = uris.flatMap { uri ->
            val name = displayName(context, uri)
            names += name
            runCatching { readOne(context, uri) }.getOrDefault(emptyList()).map { t ->
                Charts.Table(t.train, t.kurta, t.rows, t.sheet.ifBlank { name })
            }
        }
        Read(tables, names)
    }

    private fun readOne(context: Context, uri: Uri): List<Charts.Table> {
        val bytes = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        return when {
            isPdf(bytes) -> {
                PDFBoxResourceLoader.init(context.applicationContext)
                val text = PDDocument.load(bytes).use { doc ->
                    PDFTextStripper().apply { setSortByPosition(true); setLineSeparator("\n") }.getText(doc)
                }
                Charts.fromText(text)
            }
            bytes.size > 2 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte() -> Charts.fromCells(Xlsx.read(bytes.inputStream()))
            else -> emptyList()
        }
    }

    private fun displayName(context: Context, uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment.orEmpty()
}
