package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.utkarshkabra.mangalsarthi.data.ListImport
import com.utkarshkabra.mangalsarthi.data.Xlsx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Turns a file the person picked into a guest list. Everything happens on the phone:
 * Excel, CSV and text are read directly; a PDF's text is taken out of it; a photo or a scanned PDF
 * is read with Google's text reader, which runs on the phone (the picture is not sent anywhere).
 */
object ImportReader {

    enum class Kind { PDF, SCANNED, EXCEL, CSV, TEXT, PHOTO }

    class Read(val result: ListImport.Result, val kind: Kind, val fileName: String)

    /** Why a file could not be read, for a message to the person. */
    class Problem(val reason: Reason, cause: Throwable? = null) : Exception(reason.name, cause)

    enum class Reason { OLD_EXCEL, UNKNOWN_TYPE, READER_NOT_READY, NOTHING_FOUND, FAILED }

    suspend fun read(context: Context, uri: Uri): Read = withContext(Dispatchers.IO) {
        val name = displayName(context, uri)
        val type = context.contentResolver.getType(uri).orEmpty().lowercase()
        val ext = name.substringAfterLast('.', "").lowercase()
        try {
            val read = when {
                type == "application/pdf" || ext == "pdf" -> pdf(context, uri, name)
                ext == "xls" || type == "application/vnd.ms-excel" && ext != "csv" -> throw Problem(Reason.OLD_EXCEL)
                ext == "xlsx" || type.contains("spreadsheetml") -> {
                    val tables = context.contentResolver.openInputStream(uri)!!.use { Xlsx.read(it) }
                    Read(ListImport.fromTables(tables), Kind.EXCEL, name)
                }
                ext == "csv" || ext == "tsv" || type == "text/csv" || type == "text/comma-separated-values" || type == "text/tab-separated-values" -> {
                    val text = readText(context, uri)
                    Read(ListImport.fromTables(listOf(ListImport.Table(name.substringBeforeLast('.'), ListImport.csv(text)))), Kind.CSV, name)
                }
                type.startsWith("image/") || ext in setOf("jpg", "jpeg", "png", "webp", "heic") -> {
                    val image = InputImage.fromFilePath(context, uri)
                    Read(ListImport.fromText(recognise(listOf(image))), Kind.PHOTO, name)
                }
                type.startsWith("text/") || ext == "txt" -> Read(ListImport.fromText(readText(context, uri)), Kind.TEXT, name)
                else -> throw Problem(Reason.UNKNOWN_TYPE)
            }
            if (read.result.rows.isEmpty()) throw Problem(Reason.NOTHING_FOUND)
            read
        } catch (p: Problem) {
            throw p
        } catch (t: Throwable) {
            val notReady = t is com.google.mlkit.common.MlKitException && t.errorCode == com.google.mlkit.common.MlKitException.UNAVAILABLE
            throw Problem(if (notReady) Reason.READER_NOT_READY else Reason.FAILED, t)
        }
    }

    private fun displayName(context: Context, uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment.orEmpty()

    private fun readText(context: Context, uri: Uri): String {
        val bytes = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        var text = bytes.toString(Charsets.UTF_8)
        // Old Windows files: try UTF-16 when the text is full of zero bytes.
        if (text.count { it == '\u0000' } > text.length / 4) text = bytes.toString(Charsets.UTF_16)
        return text.removePrefix("﻿")
    }

    // ---------- PDF ----------

    private suspend fun pdf(context: Context, uri: Uri, name: String): Read {
        PDFBoxResourceLoader.init(context.applicationContext)
        val text = context.contentResolver.openInputStream(uri)!!.use { input ->
            PDDocument.load(input).use { doc ->
                val stripper = PDFTextStripper()
                stripper.setSortByPosition(true)
                stripper.setLineSeparator("\n")
                stripper.getText(doc)
            }
        }
        // A PDF made from a scan or photo has no text inside: read its pages as pictures.
        if (text.count { it.isLetter() } >= 10) {
            val result = ListImport.fromText(text)
            if (result.rows.isNotEmpty()) return Read(result, Kind.PDF, name)
        }
        val pages = renderPages(context, uri)
        return Read(ListImport.fromText(recognise(pages.map { InputImage.fromBitmap(it, 0) })), Kind.SCANNED, name)
    }

    private fun renderPages(context: Context, uri: Uri): List<Bitmap> {
        // PdfRenderer needs a seekable file: copy the PDF to the app's own cache first.
        val copy = File(context.cacheDir, "import.pdf")
        context.contentResolver.openInputStream(uri)!!.use { input -> copy.outputStream().use { input.copyTo(it) } }
        val out = ArrayList<Bitmap>()
        try {
            android.os.ParcelFileDescriptor.open(copy, android.os.ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { r ->
                    for (i in 0 until minOf(r.pageCount, 15)) {
                        r.openPage(i).use { page ->
                            val scale = 2000f / page.width.coerceAtLeast(1)
                            val bmp = Bitmap.createBitmap((page.width * scale).toInt(), (page.height * scale).toInt(), Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            out += bmp
                        }
                    }
                }
            }
        } finally {
            copy.delete()
        }
        return out
    }

    // ---------- Reading pictures ----------

    /**
     * Reads the text in pictures, line by line across the page, so a table's row stays on one line.
     * Hindi (Devanagari) first; if no Hindi letters are found, English too, and the fuller result is used.
     */
    private suspend fun recognise(images: List<InputImage>): String {
        val hindi = TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
        val first = try { images.map { hindi.process(it).await() } } finally { hindi.close() }
        val firstText = first.joinToString("\n") { rows(it) }
        if (firstText.any { it in 'ऀ'..'ॿ' }) return firstText
        val latin = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val second = try { images.map { latin.process(it).await() } } finally { latin.close() }
        val secondText = second.joinToString("\n") { rows(it) }
        fun score(s: String) = s.count { it.isLetterOrDigit() }
        return if (score(secondText) > score(firstText)) secondText else firstText
    }

    /** Puts the pieces of text that sit at the same height on one line, left to right. */
    private fun rows(text: Text): String {
        val lines = text.textBlocks.flatMap { it.lines }.filter { it.boundingBox != null }
        if (lines.isEmpty()) return text.text
        val heights = lines.map { it.boundingBox!!.height() }.sorted()
        val h = heights[heights.size / 2].coerceAtLeast(8)
        val sorted = lines.sortedBy { it.boundingBox!!.centerY() }
        val groups = ArrayList<MutableList<Text.Line>>()
        var lastY = Int.MIN_VALUE
        for (l in sorted) {
            val y = l.boundingBox!!.centerY()
            if (groups.isEmpty() || y - lastY > h * 0.6) {
                groups += mutableListOf(l)
                lastY = y
            } else {
                groups.last() += l
            }
        }
        return groups.joinToString("\n") { g -> g.sortedBy { it.boundingBox!!.left }.joinToString("   ") { it.text } }
    }
}
