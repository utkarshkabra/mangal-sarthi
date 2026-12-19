package com.utkarshkabra.mangalsarthi.data

/**
 * Reads the organisers' train charts: a PDF printed from Excel ("S N  NAME  M/F  AGE  Mobile  12779  SIT  TRAIN  THROUGH"),
 * the Excel workbook itself (one sheet per train), and the kurta list ("S N  NAME  Mobile  SIZE").
 * Everything is read on the phone. What comes out is shown to the person before anything is added.
 */
object Charts {

    /** One person on a chart. [no] is the member number on the master list (0 when the chart does not show it). */
    class Row(
        var no: Int = 0,
        var name: String = "",
        var gender: String = "",
        var age: Int = 0,
        var mobile: String = "",
        var coach: String = "",
        var berth: String = "",
        var type: String = "",
        var status: String = Ticket.SEAT,
        var note: String = "",
        var self: Boolean = false,
        var through: String = "",
        var size: String = "",
        var tags: List<String> = emptyList(),
    ) {
        /** The key used to carry a member number from one sheet to another. */
        val key: String get() = name.uppercase().filter { it in 'A'..'Z' } + "|" + mobile
    }

    /** One train's chart ([train] is its number), or the kurta list ([kurta]). [sheet] is the Excel sheet it came from. */
    class Table(val train: String, val kurta: Boolean, val rows: List<Row>, val sheet: String = "")

    // ---------- reading pieces ----------

    private val COACH = Regex("""^(A|B|M|S|H|C|E|G|D)\d{1,2}$""")
    private val MOBILE = Regex("""^[6-9]\d{9}$""")
    private val SMALL = Regex("""^\d{1,3}$""")
    private val TRAIN_NO = Regex("""(?<!\d)([12]\d{4})(?!\d)""")
    private val SIZE = Regex("""^(XS|S|M|L|XL|XXL|XXXL|\dXL|\d{2})$""", RegexOption.IGNORE_CASE)
    private val JOIN = mapOf("KHAND" to "KHANDWA", "OMKAR" to "OMKARESHWAR", "UJJAIN" to "UJJAIN", "JALGAON" to "JALGAON")
    private val STATUS_WORDS = setOf("BUS", "NO", "TRAIN", "CNF", "WL", "RAC", "DIRECT", "KHAND", "OMKAR")

    /** Reads the seat part starting at [tokens][i] into [r]; gives the next index, or -1 when it is not a seat. */
    private fun seat(tokens: List<String>, i: Int, r: Row): Int {
        val t = tokens[i].uppercase()
        val next = tokens.getOrElse(i + 1) { "" }
        return when {
            COACH.matches(t) && SMALL.matches(next) -> { r.coach = t; r.berth = next; i + 2 }
            t == "RAC" -> { r.status = Ticket.RAC; if (SMALL.matches(next)) { r.note = next; i + 2 } else i + 1 }
            t == "WL" -> {
                r.status = Ticket.WL
                if (Regex("""^\d{1,3}T?$""", RegexOption.IGNORE_CASE).matches(next)) { r.note = next.uppercase(); i + 2 } else i + 1
            }
            t == "CNF" -> { r.status = Ticket.CNF; i + 1 }
            t == "TRAIN" -> { r.status = Ticket.NA; i + 1 }
            t == "BUS" -> { r.status = Ticket.BUS; i + 1 }
            t == "NO" -> { r.status = Ticket.NO; if (Regex("""^\d+(\.\d+)?$""").matches(next)) i + 2 else i + 1 }
            t == "DIRECT" -> {
                r.status = Ticket.OWN; r.note = "UJJAIN"
                var j = i + 1
                while (j < tokens.size && tokens[j].startsWith("#")) j++
                j
            }
            t == "KHAND" || t == "OMKAR" -> { r.status = Ticket.OWN; r.note = JOIN.getValue(t); i + 1 }
            else -> -1
        }
    }

    /** One chart line (already joined when a long name wrapped onto the next line). */
    private fun record(tokens: List<String>, twoNumbers: Boolean, kurta: Boolean): Row? {
        val r = Row()
        val nums = ArrayList<Int>()
        var i = 0
        while (i < tokens.size && SMALL.matches(tokens[i]) && nums.size < 2) { nums += tokens[i].toInt(); i++ }
        if (nums.isEmpty()) return null
        when {
            kurta -> r.no = nums[0]
            twoNumbers && nums.size == 2 -> r.no = nums[1]
        }
        val name = ArrayList<String>()
        while (i < tokens.size) {
            val t = tokens[i]
            if ((t == "M" || t == "F") && name.isNotEmpty() && !kurta) { r.gender = t; i++; break }
            if (MOBILE.matches(t) || (kurta && t.first().isDigit())) break
            val next = tokens.getOrElse(i + 1) { "" }
            // "BANGADM": the M/F stuck to the surname in the PDF.
            if (!kurta && name.isNotEmpty() && t.length > 3 && t.last() in "MF" && t.all { it in 'A'..'Z' } &&
                (next.firstOrNull()?.isDigit() == true || next.uppercase() in STATUS_WORDS)
            ) { name += t.dropLast(1); r.gender = t.last().toString(); i++; break }
            name += t; i++
        }
        r.name = name.joinToString(" ").trim()
        if (r.name.isBlank() || r.name.equals("TOTAL", ignoreCase = true)) return null
        if (kurta) {
            if (i < tokens.size && MOBILE.matches(tokens[i])) { r.mobile = tokens[i]; i++ }
            if (i < tokens.size && SIZE.matches(tokens[i])) { r.size = tokens[i].uppercase(); i++ }
            if (i < tokens.size && tokens[i].equals("SELF", true)) r.self = true
            return r
        }
        if (r.gender.isBlank()) return null
        if (i < tokens.size && SMALL.matches(tokens[i]) && tokens[i].toInt() <= 110) { r.age = tokens[i].toInt(); i++ }
        if (i < tokens.size && MOBILE.matches(tokens[i])) { r.mobile = tokens[i]; i++ }
        if (i < tokens.size) seat(tokens, i, r).let { if (it >= 0) i = it }
        if (i < tokens.size && tokens[i].uppercase() in Ticket.TYPES) { r.type = tokens[i].uppercase(); i++ }
        if (i < tokens.size && tokens[i].equals("SELF", true)) { r.self = true; i++ }
        if (i < tokens.size && tokens[i].uppercase() in JOIN) {
            if (r.status == Ticket.SEAT || r.status == Ticket.NA) r.note = JOIN.getValue(tokens[i].uppercase())
            i++
        }
        if (i < tokens.size && tokens[i].uppercase() in setOf("YES", "CANCEL")) i++
        r.through = tokens.drop(i).joinToString(" ").trim().replace(Regex("""^(OMKAR|KHAND|UJJAIN|JALGAON)(?=[A-Z])"""), "")
        finish(r)
        return r
    }

    /** A row that says it travels but shows no seat has its details still to come. */
    private fun finish(r: Row) {
        if (r.status == Ticket.SEAT && r.coach.isBlank()) r.status = Ticket.NA
    }

    /** The text taken out of a PDF chart (one printed line per text line). */
    fun fromText(text: String): List<Table> {
        class Building(val train: String, val kurta: Boolean, var two: Boolean) { val rows = ArrayList<Row>() }
        val tables = ArrayList<Building>()
        var cur: Building? = null
        val pending = ArrayList<String>()
        fun flush() {
            val c = cur
            if (c != null && pending.isNotEmpty()) {
                record(pending.joinToString(" ").split(Regex("""\s+""")).filter { it.isNotBlank() }, c.two, c.kurta)?.let { c.rows += it }
            }
            pending.clear()
        }
        for (raw in text.lines()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val up = line.uppercase()
            if ("NAME" in up && ("MOBILE" in up || "M/F" in up)) {
                flush()
                val train = TRAIN_NO.find(line)?.groupValues?.get(1).orEmpty()
                val kurta = "SIZE" in up
                val two = Regex("""S\.?\s?N(?:O)?\.?""").findAll(up).count() >= 2
                val same = cur?.let { it.train == train && it.kurta == kurta } == true
                if (!same) { cur = Building(train, kurta, two).also { tables += it } } else cur!!.two = two
                continue
            }
            if (up.startsWith("TOTAL") || Regex("""^\d+\s+TOTAL""").containsMatchIn(up)) { flush(); continue }
            if (cur == null) continue
            if (Regex("""^\d{1,3}\s+(\d{1,3}\s+)?[A-Za-z]""").containsMatchIn(line)) { flush(); pending += line }
            else if (pending.isNotEmpty()) pending += line
        }
        flush()
        val out = tables.filter { it.rows.isNotEmpty() && (it.kurta || it.train.isNotBlank()) }
            .map { Table(it.train, it.kurta, it.rows) }
        fillNumbers(out, emptyList())
        return out
    }

    /** The organisers' Excel: a sheet per train with a header row holding "NAME" and the train number. */
    fun fromCells(sheets: List<ListImport.Table>): List<Table> {
        val tables = ArrayList<Table>()
        val everyRow = ArrayList<Row>()
        for (sheet in sheets) {
            val rows = sheet.rows
            val hi = rows.take(12).indexOfFirst { row ->
                val up = row.map { it.trim().uppercase() }
                "NAME" in up && up.any { TRAIN_NO.matchEntire(it) != null }
            }
            val kurtaHi = rows.take(12).indexOfFirst { row ->
                val up = row.map { it.trim().uppercase() }
                "NAME" in up && "SIZE" in up
            }
            if (hi < 0 && kurtaHi < 0) continue
            val head = rows[if (hi >= 0) hi else kurtaHi].map { it.trim().uppercase() }
            fun col(vararg names: String): Int {
                for (n in names) head.indexOf(n).let { if (it >= 0) return it }
                return -1
            }
            val sn = head.withIndex().filter { Regex("""S\.?\s?N(O)?\.?""").matches(it.value) }.map { it.index }
            val cName = col("NAME")
            val cMobile = head.indexOfFirst { it.startsWith("MOBILE") }
            fun cell(row: List<String>, j: Int) = if (j in row.indices) row[j].trim() else ""
            fun mobile(raw: String) = raw.filter { it.isDigit() }.takeLast(10).takeIf { MOBILE.matches(it) }.orEmpty()

            if (hi < 0) {
                // The kurta list as a sheet.
                val cNo = sn.firstOrNull() ?: -1
                val cSize = col("SIZE")
                val list = rows.drop(kurtaHi + 1).mapNotNull { row ->
                    val nm = cell(row, cName).split(Regex("""\s+""")).joinToString(" ").trim()
                    if (nm.isBlank() || nm.equals("NAME", true) || nm.equals("TOTAL", true)) return@mapNotNull null
                    Row(no = cell(row, cNo).toDoubleOrNull()?.toInt() ?: 0, name = nm, mobile = mobile(cell(row, cMobile)),
                        size = cell(row, cSize).uppercase())
                }
                if (list.isNotEmpty()) tables += Table("", true, list, sheet.name)
                continue
            }
            val train = head.first { TRAIN_NO.matchEntire(it) != null }
            val cNo = if (sn.size >= 2) sn[1] else -1
            val cGender = col("M/F")
            val cAge = col("AGE")
            val cSeat = head.indexOf(train)
            val cType = col("SIT", "SEAT", "BERTH")
            val cSelf = col("TRAIN", "RETURN", "SELF")
            val cThrough = col("THROUGH")
            val tagCols = head.withIndex().filter { it.value == "OM" || it.value == "UJ" }
            val list = ArrayList<Row>()
            val seen = HashSet<String>()
            for (row in rows.drop(hi + 1)) {
                val nm = cell(row, cName).split(Regex("""\s+""")).joinToString(" ").trim()
                if (nm.isBlank() || nm.uppercase() in setOf("TOTAL", "BUS SEAT", "NAME")) continue
                val g = cell(row, cGender).uppercase().take(1)
                if (g != "M" && g != "F") continue // the coach totals under the list
                val r = Row(no = cell(row, cNo).toDoubleOrNull()?.toInt() ?: 0, name = nm, gender = g)
                cell(row, cAge).toDoubleOrNull()?.toInt()?.takeIf { it in 1..110 }?.let { r.age = it }
                r.mobile = mobile(cell(row, cMobile))
                val seatTokens = cell(row, cSeat).split(Regex("""\s+""")).filter { it.isNotBlank() }
                if (seatTokens.isNotEmpty()) seat(seatTokens + "", 0, r)
                cell(row, cType).uppercase().takeIf { it in Ticket.TYPES }?.let { r.type = it }
                val s = cell(row, cSelf).uppercase()
                if (s == "SELF") r.self = true
                else if (s in JOIN && (r.status == Ticket.SEAT || r.status == Ticket.NA)) r.note = JOIN.getValue(s)
                r.through = cell(row, cThrough)
                r.tags = tagCols.filter { cell(row, it.index).uppercase() in setOf(it.value, "YES", "Y") }.map { it.value }
                finish(r)
                val k = if (r.no > 0) "#${r.no}" else r.key
                if (seen.add(k)) list += r
            }
            everyRow += list
            val t = Table(train, false, list, sheet.name)
            // The same train on two sheets: the DETAIL sheet is the fuller one (the charts are printed from it).
            val old = tables.indexOfFirst { it.train == train && !it.kurta }
            if (old >= 0) {
                if ("DETAIL" in sheet.name.uppercase() && "DETAIL" !in tables[old].sheet.uppercase()) tables[old] = t
                continue
            }
            tables += t
        }
        fillNumbers(tables, everyRow)
        return tables.filter { it.rows.isNotEmpty() }
    }

    /** A row without a member number takes it from another row with the same name and mobile. */
    fun fillNumbers(tables: List<Table>, extra: List<Row>) {
        val nos = HashMap<String, Int>()
        (tables.flatMap { it.rows } + extra).forEach { if (it.no > 0) nos.putIfAbsent(it.key, it.no) }
        tables.flatMap { it.rows }.forEach { if (it.no == 0) nos[it.key]?.let { n -> it.no = n } }
    }
}
