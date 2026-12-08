package com.utkarshkabra.mangalsarthi.data

/**
 * Reads a guest list that someone already made: pasted text, an Excel or CSV sheet, the text of a PDF,
 * or what was read from a photo. It needs no fixed format. It looks for a mobile number, a room
 * (101, कमरा 101, Pot-1, हॉल 1), how many people ("(4)", "4 लोग") and the name, and uses the column
 * headings when there are any. A heading such as "RUNWAL TOWER" just above the column headings starts
 * a new place. Nothing is saved here: the person checks the result first.
 *
 * Plain Kotlin with no Android parts, so it can be tested on its own.
 */
object ListImport {

    /** One guest (or family) as read from the list. [room] and [place] are as written there. */
    data class Row(
        val name: String,
        val phone: String = "",
        val count: Int = 1,
        val room: String = "",
        val from: String = "",
        val place: String = "",
        val arrive: String = "",
        val leave: String = "",
    )

    /** A sheet or a page of cells. [name] is the sheet's name ("" when it has none). */
    class Table(val name: String, val rows: List<List<String>>)

    /** [rows] in the order they were found; [skipped] are lines that could not be understood. */
    class Result(val rows: List<Row>, val skipped: List<String>) {
        /** The places in the order they appear ("" for rows with no place). */
        val places: List<String> get() = rows.map { it.place }.distinct()
    }

    // ---------- Entry points ----------

    /** Pasted or extracted text. Text copied from Excel (with tabs) is read as a table. */
    fun fromText(text: String): Result {
        val lines = clean(text).lines()
        val filled = lines.filter { it.isNotBlank() }
        val tabbed = filled.count { '\t' in it }
        if (filled.isNotEmpty() && tabbed * 2 >= filled.size) {
            return fromTables(listOf(Table("", lines.map { l -> l.split('\t').map { it.trim() } })))
        }
        return LineReader().read(lines)
    }

    /** Excel sheets or CSV. The column headings decide which cell is which; otherwise each row is read like a line. */
    fun fromTables(tables: List<Table>): Result {
        val rows = ArrayList<Row>()
        val skipped = ArrayList<String>()
        for (t in tables) {
            val sheetPlace = t.name.trim().takeUnless { isDefaultSheetName(it) } ?: ""
            var cols: Columns? = null
            var place = sheetPlace
            val loose = ArrayList<String>()
            fun flushLoose() {
                if (loose.isEmpty()) return
                val r = LineReader(defaultPlace = place).read(loose)
                rows += r.rows
                skipped += r.skipped
                loose.clear()
            }
            val all = t.rows.map { r -> r.map { clean(it).trim() } }.filter { r -> r.any { it.isNotBlank() } }
            for ((index, filledCells) in all.withIndex()) {
                val heading = Columns.find(filledCells)
                if (heading != null) {
                    flushLoose()
                    cols = heading
                    continue
                }
                val c = cols
                if (c == null) {
                    loose += filledCells.filter { it.isNotBlank() }.joinToString("   ")
                    continue
                }
                // One lone piece of text in a row: a heading such as a building's name, when it is in capitals,
                // sits outside the name column, or has column headings just below it.
                val nonBlank = filledCells.filter { it.isNotBlank() }
                if (nonBlank.size == 1 && !nonBlank[0].any(Char::isDigit)) {
                    val lone = nonBlank[0]
                    val nextIsHeading = all.getOrNull(index + 1)?.let { Columns.find(it) } != null
                    val capitals = lone.filter(Char::isLetter).let { l -> l.length >= 3 && l.all { it in 'A'..'Z' } }
                    if (nextIsHeading || capitals || filledCells.getOrNull(c.name).isNullOrBlank()) {
                        place = lone
                        continue
                    }
                }
                val row = c.read(filledCells, place)
                if (row == null) {
                    if (nonBlank.any { it.any(Char::isLetter) }) skipped += nonBlank.joinToString("  ")
                    continue
                }
                if (isExample(row)) continue
                rows += row
            }
            flushLoose()
        }
        return Result(rows, skipped)
    }

    /** Splits CSV text into cells (commas, semicolons or tabs; quotes allowed). */
    fun csv(text: String): List<List<String>> {
        val body = clean(text)
        val first = body.lineSequence().firstOrNull { it.isNotBlank() } ?: return emptyList()
        val sep = listOf('\t', ';', ',').maxBy { c -> first.count { it == c } }
        val out = ArrayList<List<String>>()
        var row = ArrayList<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        while (i < body.length) {
            val ch = body[i]
            when {
                quoted && ch == '"' && i + 1 < body.length && body[i + 1] == '"' -> { cell.append('"'); i++ }
                ch == '"' -> quoted = !quoted
                !quoted && ch == sep -> { row += cell.toString(); cell.clear() }
                !quoted && ch == '\n' -> { row += cell.toString(); cell.clear(); out += row; row = ArrayList() }
                else -> cell.append(ch)
            }
            i++
        }
        if (cell.isNotEmpty() || row.isNotEmpty()) { row += cell.toString(); out += row }
        return out
    }

    // ---------- Template ----------

    /** Column headings and two example rows for the template, in the app's language ("hi", "mr" or "en"). */
    fun templateRows(lang: String): List<List<String>> = when (lang) {
        "hi" -> listOf(
            listOf("जगह", "कमरा", "नाम", "मोबाइल", "कितने लोग", "कहाँ से"),
            listOf("उदाहरण: होटल राज", "101", "रमेश शर्मा", "9800000001", "4", "जयपुर"),
            listOf("उदाहरण: होटल राज", "102", "सुनीता गुप्ता", "9800000002", "2", "इंदौर"),
        )
        "mr" -> listOf(
            listOf("ठिकाण", "खोली", "नाव", "मोबाईल", "किती लोक", "कुठून"),
            listOf("उदाहरण: हॉटेल राज", "101", "रमेश शर्मा", "9800000001", "4", "पुणे"),
            listOf("उदाहरण: हॉटेल राज", "102", "सुनीता गुप्ता", "9800000002", "2", "नाशिक"),
        )
        else -> listOf(
            listOf("Place", "Room", "Name", "Mobile", "How many", "Coming from"),
            listOf("Example: Hotel Raj", "101", "Ramesh Sharma", "9800000001", "4", "Jaipur"),
            listOf("Example: Hotel Raj", "102", "Sunita Gupta", "9800000002", "2", "Indore"),
        )
    }

    /** The template's example rows are never imported. */
    private fun isExample(r: Row): Boolean {
        val p = r.place.lowercase()
        return p.startsWith("उदाहरण") || p.startsWith("example")
    }

    // ---------- Pieces ----------

    private val PHONE = Regex("""(?<![\d])(?:\+?91[\s-]?|0)?([6-9]\d{4}[\s-]?\d{5})(?![\d])""")
    private val COUNT = listOf(
        Regex("""\((\d{1,2})\)"""),
        Regex("""(?<![\w\d])[xX×*]\s?(\d{1,2})(?![\d])"""),
        Regex("""(?<![\d])(\d{1,2})\s*(?:लोग|log|people|persons?|pax|जन|जण|लोक|सदस्य|members?)(?![\p{L}])""", RegexOption.IGNORE_CASE),
    )
    private val BRACKET = Regex("""\(([^()]*[\p{L}][^()]*)\)""")

    /** Words that only say "room" or "number" and are dropped from a room's name. */
    private val ROOM_WORDS = setOf("room", "rm", "rm.", "कमरा", "कमरे", "कक्ष", "खोली", "no", "no.", "नं", "नं.", "नंबर", "number", "क्र", "क्र.")

    /** Words that start a room's name and are kept (हॉल 1). */
    private val ROOM_KEEP = setOf("hall", "हॉल", "हाल", "flat", "फ्लैट", "फ्लॅट", "cottage", "tent", "टेंट", "suite", "dorm", "block", "ब्लॉक")

    private fun clean(s: String): String = s.replace("\r\n", "\n").replace('\r', '\n')
        .replace(' ', ' ').replace(' ', ' ').replace(' ', ' ')
        .replace('–', '-').replace('—', '-')

    private fun isDefaultSheetName(n: String): Boolean =
        n.isBlank() || Regex("""(?i)^(sheet|शीट|पत्रक|table)\s*\d*$""").matches(n)

    /** "101", "Pot-1", "G-12", "12A", "A-101": a room number. Not a phone, date or plain word. */
    fun isRoomToken(t: String): Boolean {
        val x = t.trim().trimEnd(':', ',', '.', '-')
        if (x.isEmpty() || x.length > 9 || !x.any(Char::isDigit)) return false
        if (x.count(Char::isDigit) > 5) return false
        if (Regex("""\d{1,2}[-/.]\d{1,2}[-/.]\d{2,4}""").matches(x)) return false
        return Regex("""^[\p{L}]{0,6}[-/ ]?\d{1,4}[\p{L}]?$""").matches(x) || Regex("""^\d{1,4}[-/]\d{1,4}$""").matches(x)
    }

    private fun isNumber(t: String) = t.isNotEmpty() && t.all(Char::isDigit)

    fun normalizePhone(raw: String): String {
        // A number Excel shows as 9.82955139E9
        val sci = Regex("""^\s*(\d)\.(\d+)[eE]\+?(\d{1,2})\s*$""").find(raw)
        if (sci != null) return normalizePhone(runCatching { java.math.BigDecimal(raw.trim()).toBigInteger().toString() }.getOrDefault(raw))
        val m = PHONE.find(raw) ?: return ""
        return Phones.normalize(m.groupValues[1])
    }

    /** 11-12-26, 11/12/2026 or 2026-12-11 to 2026-12-11. Anything else gives "". */
    fun date(raw: String): String {
        val t = raw.trim()
        Regex("""^(\d{4})-(\d{1,2})-(\d{1,2})""").find(t)?.let { m ->
            return "%04d-%02d-%02d".format(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt())
        }
        Regex("""^(\d{1,2})[-/.](\d{1,2})[-/.](\d{2,4})$""").find(t)?.let { m ->
            val d = m.groupValues[1].toInt()
            val mo = m.groupValues[2].toInt()
            var y = m.groupValues[3].toInt()
            if (y < 100) y += 2000
            if (d in 1..31 && mo in 1..12) return "%04d-%02d-%02d".format(y, mo, d)
        }
        return ""
    }

    /** A room as written ("Room No. 101" or "कमरा 101" becomes "101"; "हॉल 1" stays). */
    fun roomName(raw: String): String {
        val parts = raw.trim().trimEnd(':', ',').split(Regex("""\s+""")).filter { it.isNotBlank() }
        val kept = parts.filter { it.lowercase() !in ROOM_WORDS }
        return kept.joinToString(" ").trim().trimEnd(':', '.', '-')
    }

    /** Same room whatever the spelling: "Room 101", "101" and "कमरा 101" match. */
    fun roomKey(raw: String): String = roomName(raw).lowercase().replace(Regex("""[\s\-_/.]"""), "")

    private fun numberCell(raw: String): Int? = Regex("""\d{1,3}""").find(raw)?.value?.toIntOrNull()?.takeIf { it in 1..200 }

    // ---------- Column headings ----------

    private class Columns(
        val name: Int, val phone: Int, val room: Int, val count: Int, val from: Int,
        val place: Int, val arrive: Int, val leave: Int,
    ) {
        fun read(c: List<String>, defaultPlace: String): Row? {
            fun at(i: Int) = if (i >= 0) c.getOrNull(i).orEmpty().trim() else ""
            var name = at(name)
            val phoneCell = at(phone)
            var phone = normalizePhone(phoneCell)
            if (phone.isEmpty()) phone = normalizePhone(name)
            if (phone.isNotEmpty()) name = PHONE.replace(name, " ")
            var count = numberCell(at(count)) ?: 1
            for (re in COUNT) re.find(name)?.let { m -> count = m.groupValues[1].toInt(); name = name.replace(m.value, " ") }
            var from = at(from)
            BRACKET.find(name)?.let { m -> if (from.isBlank()) from = m.groupValues[1].trim(); name = name.replace(m.value, " ") }
            name = name.replace(Regex("""\s+"""), " ").trim().trim('-', ',', ':', '.').trim()
            if (!name.any(Char::isLetter)) return null
            val place = at(place).ifBlank { defaultPlace }
            return Row(
                name = name, phone = phone, count = count.coerceIn(1, 200), room = roomName(at(room)), from = from,
                place = place, arrive = date(at(arrive)), leave = date(at(leave)),
            )
        }

        companion object {
            private val NAME = listOf("नाम", "name", "naam", "guest", "मेहमान", "पाहुणे", "नाव")
            private val PHONE_W = listOf("mobile", "phone", "मोबाइल", "मोबाईल", "फ़ोन", "फोन", "contact", "संपर्क", "whatsapp", "cell")
            private val ROOM = listOf("room", "कमरा", "कक्ष", "खोली", "hall", "हॉल")
            private val COUNT_W = listOf("कितने", "किती", "लोग", "लोक", "count", "people", "persons", "pax", "सदस्य", "members", "no. of", "qty", "संख्या")
            private val FROM = listOf("कहाँ से", "कहां से", "कुठून", "from", "city", "शहर", "गाँव", "गांव", "town", "village")
            private val PLACE = listOf("जगह", "स्थान", "ठिकाण", "place", "venue", "hotel", "होटल", "building", "भवन", "dharamshala", "धर्मशाला")
            private val ARRIVE = listOf("आने", "arrival", "arrive", "check in", "check-in", "checkin", "येण्या")
            private val LEAVE = listOf("जाने", "departure", "leave", "check out", "check-out", "checkout", "जाण्या")

            /** The column headings if this row is the heading row (it must have a name column and one more). */
            fun find(cells: List<String>): Columns? {
                if (cells.count { it.isNotBlank() } < 2) return null
                if (cells.any { normalizePhone(it).isNotEmpty() }) return null
                var name = -1; var phone = -1; var room = -1; var count = -1; var from = -1; var place = -1; var arrive = -1; var leave = -1
                cells.forEachIndexed { i, raw ->
                    val t = raw.lowercase().trim()
                    if (t.isEmpty() || t.length > 30) return@forEachIndexed
                    fun has(words: List<String>) = words.any { t.contains(it) }
                    when {
                        place < 0 && has(PLACE) && !has(FROM) -> place = i
                        room < 0 && has(ROOM) -> room = i
                        phone < 0 && has(PHONE_W) -> phone = i
                        arrive < 0 && has(ARRIVE) -> arrive = i
                        leave < 0 && has(LEAVE) -> leave = i
                        from < 0 && has(FROM) -> from = i
                        count < 0 && has(COUNT_W) -> count = i
                        name < 0 && has(NAME) -> name = i
                    }
                }
                if (name < 0) return null
                if (listOf(phone, room, count, from, place).all { it < 0 }) return null
                return Columns(name, phone, room, count, from, place, arrive, leave)
            }
        }
    }

    // ---------- Line by line ----------

    /**
     * Reads one line at a time. Remembers the column order from a heading line ("No. Name Room Phone"),
     * a room written on its own line (for the names below it), and the place.
     */
    private class LineReader(defaultPlace: String = "") {
        private var place = defaultPlace
        private var room = ""
        private var serialFirst = false
        private var roomFirst = false
        private var sawHeader = false
        private var pendingHeading: String? = null
        private val rows = ArrayList<Row>()
        private val skipped = ArrayList<String>()

        fun read(lines: List<String>): Result {
            val shouting = lines.filter { it.any(Char::isLetter) }.let { ls -> ls.count { isShouting(it) } * 2 > ls.size }
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty()) continue
                if (header(line)) {
                    pendingHeading?.let { place = it }
                    pendingHeading = null
                    continue
                }
                explicitPlace(line)?.let { place = it; room = ""; pendingHeading = null; continue }
                // A short line in capitals with no number: a heading. It names a place if column headings follow.
                if (!shouting && isShouting(line) && !line.any(Char::isDigit)) {
                    pendingHeading?.let { skipped += it }
                    pendingHeading = line
                    continue
                }
                pendingHeading?.let { skipped += it }
                pendingHeading = null
                parse(line)
            }
            pendingHeading?.let { skipped += it }
            return Result(rows, skipped)
        }

        private fun isShouting(line: String): Boolean {
            val letters = line.filter(Char::isLetter)
            return letters.length >= 3 && letters.all { it in 'A'..'Z' } && line.split(' ').size <= 5
        }

        /** "जगह: होटल राज", "Place - Runwal Tower". */
        private fun explicitPlace(line: String): String? {
            val m = Regex("""^(?:जगह|स्थान|ठिकाण|place|venue|hotel|होटल|भवन|building)\s*[:\-]\s*(.+)$""", RegexOption.IGNORE_CASE).find(line) ?: return null
            if (normalizePhone(line).isNotEmpty()) return null
            return m.groupValues[1].trim()
        }

        private fun header(line: String): Boolean {
            val l = line.lowercase()
            val name = listOf("name", "नाम", "naam", "नाव").map { l.indexOf(it) }.filter { it >= 0 }.minOrNull() ?: return false
            val room = listOf("room", "कमरा", "खोली", "कक्ष").map { l.indexOf(it) }.filter { it >= 0 }.minOrNull()
            val phone = listOf("phone", "mobile", "मोबाइल", "मोबाईल", "फ़ोन", "फोन", "contact").map { l.indexOf(it) }.filter { it >= 0 }.minOrNull()
            if (room == null && phone == null) return false
            if (normalizePhone(line).isNotEmpty()) return false
            val firstWord = l.split(Regex("""\s+""")).first().trimEnd('.', ':')
            serialFirst = l.indexOf(firstWord) < name && firstWord in setOf("number", "no", "s.no", "sno", "sr", "sr.no", "sl", "sl.no", "#", "क्र", "क्रमांक", "क्रम", "s", "serial")
            roomFirst = room != null && room < name
            sawHeader = true
            return true
        }

        private fun parse(original: String) {
            var line = original
            // Mobile numbers (the first one is kept).
            val phone = normalizePhone(line)
            line = PHONE.replace(line, " ")
            var count = 1
            for (re in COUNT) re.find(line)?.let { m -> count = m.groupValues[1].toInt(); line = line.replace(m.value, " ") }
            var from = ""
            BRACKET.find(line)?.let { m -> from = m.groupValues[1].trim(); line = line.replace(m.value, " ") }

            // "कमरा 101: शर्मा परिवार, वर्मा परिवार" or "101 - Sharma ji"
            var lineRoom = ""
            val prefix = Regex("""^((?:[\p{L}.]+\s+){0,2}[\p{L}]{0,6}[-/]?\d{1,4}[\p{L}]?)\s*[:\-–|]\s*(.*)$""").find(line.trim())
            if (prefix != null && prefix.groupValues[1].split(Regex("""\s+""")).let { ws -> ws.dropLast(1).all { it.lowercase() in ROOM_WORDS || it.lowercase() in ROOM_KEEP } } &&
                isRoomToken(prefix.groupValues[1].split(Regex("""\s+""")).last()) && !(serialFirst && isNumber(prefix.groupValues[1]))
            ) {
                lineRoom = roomName(prefix.groupValues[1])
                line = prefix.groupValues[2]
            }

            val tokens = line.split(Regex("""[\s|]+""")).map { it.trim(';') }.filter { it.isNotBlank() && it != "-" && it != ":" && it != "." && it != "," }
            if (tokens.isEmpty()) {
                if (lineRoom.isNotEmpty()) room = lineRoom
                return
            }
            // A room on its own line: the names below are in it.
            if (lineRoom.isEmpty() && phone.isEmpty() && roomOnly(tokens)) {
                room = roomName(tokens.joinToString(" "))
                return
            }

            val t = tokens.toMutableList()
            // Leading serial number or room number.
            var leadNumber: String? = null
            // "1." or "1)" numbering a list.
            if (t.size > 1 && Regex("""^\d{1,3}[.)]$""").matches(t.first())) t.removeAt(0)
            if (isNumber(t.first()) && t.size > 1) leadNumber = t.removeAt(0)
            // Room word + number anywhere: "Room 101", "Room No. 101", "कमरा 101", "हॉल 2".
            var tokenRoom = ""
            run {
                for (i in t.indices) {
                    val w = t[i].lowercase().trimEnd(':', '.')
                    val isWord = w in ROOM_KEEP || w in setOf("room", "rm", "कमरा", "कक्ष", "खोली")
                    if (!isWord) continue
                    var j = i + 1
                    while (j < t.size && t[j].lowercase().trimEnd('.', ':') in setOf("no", "नं", "number", "नंबर")) j++
                    if (j < t.size && isRoomToken(t[j])) {
                        tokenRoom = roomName((if (w in ROOM_KEEP) t[i] + " " else "") + t[j])
                        repeat(j - i + 1) { t.removeAt(i) }
                        break
                    }
                }
            }
            if (t.isEmpty()) {
                if (tokenRoom.isNotEmpty()) room = tokenRoom
                return
            }
            // A room number after the name (the usual Excel column order).
            var trailing: String? = null
            if (tokenRoom.isEmpty()) {
                val idx = t.indexOfFirst { isRoomToken(it) }
                if (idx > 0) {
                    trailing = t[idx]
                    // Words after the room (a stray note like "AFTERNOON") are dropped.
                    while (t.size > idx) t.removeAt(idx)
                }
            }
            var rowRoom = lineRoom.ifEmpty { tokenRoom }
            if (rowRoom.isEmpty()) {
                when {
                    leadNumber != null && trailing != null -> {
                        val lead = leadNumber.toInt()
                        val trailNum = trailing.toIntOrNull()
                        if (sawHeader && serialFirst) rowRoom = roomName(trailing)
                        else if (sawHeader && roomFirst) { rowRoom = leadNumber; trailNum?.takeIf { it in 1..50 }?.let { count = it } }
                        else if (trailNum == null || lead < trailNum) rowRoom = roomName(trailing)
                        else { rowRoom = leadNumber; if (trailNum in 1..50) count = trailNum }
                    }
                    trailing != null -> rowRoom = roomName(trailing)
                    leadNumber != null && !(sawHeader && serialFirst) -> rowRoom = leadNumber
                }
            }
            if (rowRoom.isEmpty()) rowRoom = room

            // The name is what is left. "Name, Town" gives the town as where they come from.
            var name = t.joinToString(" ").trim().trim('-', ',', ':', '.').trim()
            if (!name.any(Char::isLetter)) {
                if (original.any(Char::isLetter)) skipped += original
                return
            }
            val parts = name.split(',').map { it.trim().trim('.', '-') }.filter { it.any(Char::isLetter) }
            val names: List<String> = when {
                parts.size == 2 && parts[1].split(' ').size == 1 && parts[0].split(' ').size >= 2 -> {
                    if (from.isEmpty()) from = parts[1]
                    listOf(parts[0])
                }
                parts.size >= 2 && phone.isEmpty() -> parts
                else -> listOf(parts.joinToString(", ").ifEmpty { name })
            }
            for (n in names) {
                if (!n.any(Char::isLetter)) continue
                rows += Row(name = n, phone = if (names.size == 1) phone else "", count = count.coerceIn(1, 200), room = rowRoom, from = from, place = place)
            }
        }

        /** "कमरा 101", "Room 5", "101", "Pot-1", "हॉल 2" with nothing else on the line. */
        private fun roomOnly(tokens: List<String>): Boolean {
            if (tokens.size > 3) return false
            val last = tokens.last()
            if (!isRoomToken(last)) return false
            if (tokens.size == 1 && isNumber(last) && sawHeader && serialFirst) return false   // an empty serial number
            return tokens.dropLast(1).all { it.lowercase().trimEnd('.', ':') in ROOM_WORDS || it.lowercase() in ROOM_KEEP }
        }
    }
}
