package com.utkarshkabra.mangalsarthi.data

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.math.BigDecimal
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Just enough of Excel's .xlsx format: reading the cells of every sheet (for the guest list import)
 * and writing one small sheet (the template). No library needed; plain Kotlin.
 */
object Xlsx {

    /** Every sheet with its name and rows of cell text. */
    fun read(input: InputStream): List<ListImport.Table> {
        val files = HashMap<String, String>()
        ZipInputStream(input).use { zip ->
            while (true) {
                val e = zip.nextEntry ?: break
                val n = e.name.removePrefix("/")
                val wanted = n == "xl/workbook.xml" || n == "xl/sharedStrings.xml" || n == "xl/_rels/workbook.xml.rels" ||
                    (n.startsWith("xl/worksheets/") && n.endsWith(".xml") && !n.contains("_rels"))
                if (wanted) files[n] = zip.readBytes().toString(Charsets.UTF_8)
            }
        }
        val shared = files["xl/sharedStrings.xml"]?.let { sharedStrings(it) }.orEmpty()

        // Sheet names in the workbook's order, with the file each one is stored in.
        val rels = HashMap<String, String>()
        files["xl/_rels/workbook.xml.rels"]?.let { x ->
            Regex("""<Relationship\b[^>]*>""").findAll(x).forEach { m ->
                val id = attr(m.value, "Id")
                val target = attr(m.value, "Target")
                if (id != null && target != null) rels[id] = "xl/" + target.removePrefix("/xl/").removePrefix("/")
            }
        }
        val order = ArrayList<Pair<String, String>>()
        files["xl/workbook.xml"]?.let { x ->
            Regex("""<sheet\b[^>]*>""").findAll(x).forEach { m ->
                val name = attr(m.value, "name")?.let(::unescape) ?: ""
                val rid = attr(m.value, "r:id") ?: Regex("""\b\w+:id="([^"]*)"""").find(m.value)?.groupValues?.get(1)
                val path = rid?.let { rels[it] }
                if (path != null && files.containsKey(path)) order += name to path
            }
        }
        if (order.isEmpty()) {
            files.keys.filter { it.startsWith("xl/worksheets/") }.sortedBy { k -> Regex("""\d+""").find(k)?.value?.toIntOrNull() ?: 0 }
                .forEach { order += "" to it }
        }
        return order.map { (name, path) -> ListImport.Table(name, sheet(files.getValue(path), shared)) }
    }

    private fun sharedStrings(x: String): List<String> =
        Regex("""<si\b[^>]*>(.*?)</si>""", RegexOption.DOT_MATCHES_ALL).findAll(x).map { si ->
            // Plain text, or text split into styled runs. Phonetic hints (<rPh>) are left out.
            val body = si.groupValues[1].replace(Regex("""<rPh\b.*?</rPh>""", RegexOption.DOT_MATCHES_ALL), "")
            Regex("""<t\b[^>]*>(.*?)</t>""", RegexOption.DOT_MATCHES_ALL).findAll(body).joinToString("") { unescape(it.groupValues[1]) }
        }.toList()

    private fun sheet(x: String, shared: List<String>): List<List<String>> {
        val rows = ArrayList<List<String>>()
        Regex("""<row\b[^>]*?(?:/>|>(.*?)</row>)""", RegexOption.DOT_MATCHES_ALL).findAll(x).forEach { rowMatch ->
            val cells = ArrayList<String>()
            val body = rowMatch.groupValues.getOrNull(1).orEmpty()
            Regex("""<c\b([^>]*?)(?:/>|>(.*?)</c>)""", RegexOption.DOT_MATCHES_ALL).findAll(body).forEach { c ->
                val attrs = c.groupValues[1]
                val inner = c.groupValues.getOrNull(2).orEmpty()
                val col = attr(attrs, "r")?.let(::columnIndex) ?: cells.size
                val type = attr(attrs, "t")
                val v = Regex("""<v>(.*?)</v>""", RegexOption.DOT_MATCHES_ALL).find(inner)?.groupValues?.get(1)?.let(::unescape)
                val text = when (type) {
                    "s" -> v?.trim()?.toIntOrNull()?.let { shared.getOrNull(it) } ?: ""
                    "inlineStr" -> Regex("""<t\b[^>]*>(.*?)</t>""", RegexOption.DOT_MATCHES_ALL).findAll(inner).joinToString("") { unescape(it.groupValues[1]) }
                    "str", "e" -> v ?: ""
                    "b" -> if (v == "1") "TRUE" else "FALSE"
                    else -> v?.let(::number) ?: ""
                }
                while (cells.size < col) cells += ""
                if (cells.size == col) cells += text else cells[col] = text
            }
            rows += cells
        }
        return rows
    }

    /** 9829551390, 101 and 1.5 as Excel stores them, shown the way a person typed them. */
    private fun number(v: String): String = runCatching {
        val d = BigDecimal(v.trim())
        d.stripTrailingZeros().let { if (it.scale() < 0) it.setScale(0) else it }.toPlainString()
    }.getOrDefault(v)

    private fun columnIndex(ref: String): Int? {
        val letters = ref.takeWhile { it.isLetter() }.uppercase()
        if (letters.isEmpty()) return null
        return letters.fold(0) { acc, ch -> acc * 26 + (ch - 'A' + 1) } - 1
    }

    private fun attr(tag: String, name: String): String? =
        Regex("""(?:^|\s)${Regex.escape(name)}="([^"]*)"""").find(tag)?.groupValues?.get(1)

    private fun unescape(s: String): String = s
        .replace(Regex("""&#x([0-9a-fA-F]+);""")) { m -> m.groupValues[1].toInt(16).let { String(Character.toChars(it)) } }
        .replace(Regex("""&#(\d+);""")) { m -> String(Character.toChars(m.groupValues[1].toInt())) }
        .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&")

    private fun escape(s: String): String = s
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    // ---------- Writing ----------

    /** A one-sheet workbook. The first row is bold; every cell is text, so mobile numbers stay as typed. */
    fun write(out: OutputStream, sheetName: String, rows: List<List<String>>, widths: List<Int>) {
        fun ref(col: Int, row: Int): String {
            var c = col + 1
            val sb = StringBuilder()
            while (c > 0) { val r = (c - 1) % 26; sb.insert(0, ('A' + r)); c = (c - 1) / 26 }
            return "$sb$row"
        }
        val sheet = buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
            append("""<sheetViews><sheetView workbookViewId="0"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>""")
            append("<cols>")
            widths.forEachIndexed { i, w -> append("""<col min="${i + 1}" max="${i + 1}" width="$w" customWidth="1"/>""") }
            append("</cols><sheetData>")
            rows.forEachIndexed { r, cells ->
                append("""<row r="${r + 1}">""")
                cells.forEachIndexed { c, text ->
                    val style = if (r == 0) 1 else 2
                    append("""<c r="${ref(c, r + 1)}" t="inlineStr" s="$style"><is><t xml:space="preserve">${escape(text)}</t></is></c>""")
                }
                append("</row>")
            }
            append("</sheetData></worksheet>")
        }
        val files = linkedMapOf(
            "[Content_Types].xml" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/><Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/></Types>""",
            "_rels/.rels" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""",
            "xl/workbook.xml" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="${escape(sheetName.take(31))}" sheetId="1" r:id="rId1"/></sheets></workbook>""",
            "xl/_rels/workbook.xml.rels" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/></Relationships>""",
            "xl/styles.xml" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><numFmts count="0"/><fonts count="2"><font><sz val="12"/><name val="Calibri"/></font><font><b/><sz val="12"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font></fonts><fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill><fill><patternFill patternType="solid"><fgColor rgb="FFB3261E"/><bgColor indexed="64"/></patternFill></fill></fills><borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs><cellXfs count="3"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/><xf numFmtId="49" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1" applyNumberFormat="1"/><xf numFmtId="49" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/></cellXfs><cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles></styleSheet>""",
            "xl/worksheets/sheet1.xml" to sheet,
        )
        ZipOutputStream(out).use { zip ->
            for ((name, body) in files) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(body.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }

    fun bytes(sheetName: String, rows: List<List<String>>, widths: List<Int>): ByteArray =
        ByteArrayOutputStream().also { write(it, sheetName, rows, widths) }.toByteArray()
}
