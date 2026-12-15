package com.utkarshkabra.mangalsarthi.data

import java.time.LocalDate

/**
 * A whole yatra in one Excel file: rooms, trains and buses, the work list and contacts, each on its own sheet.
 * Sheets are recognised by their column headings (Hindi or English), so their order and names don't matter.
 * Adding a pack twice updates what is already there instead of adding it again.
 */
object YatraPack {

    class RoomRow(val place: String, val floor: String, val side: String, val room: String, val bed: String,
                  val capacity: Int, val extra: Int, val bath: String, val note: String)

    class Ride(val name: String, val mode: String, val date: String, val stops: List<Stop>)

    class WorkRow(val stage: String, val task: String, val remark: String, val incharge: String, val phone: String,
                  val date: String, val time: String, val status: String)

    class ContactRow(val group: String, val role: String, val name: String, val phone: String)

    class Pack(
        val rooms: List<RoomRow>,
        val rides: List<Ride>,
        val work: List<WorkRow>,
        val contacts: List<ContactRow>,
        /** Rows that were left out, with why ("401: no capacity"). */
        val skipped: List<String>,
    ) {
        val places: List<String> get() = rooms.map { it.place }.distinct()
        val stages: List<String> get() = work.map { it.stage }.distinct()
        val isEmpty: Boolean get() = rooms.isEmpty() && rides.isEmpty() && work.isEmpty() && contacts.isEmpty()
    }

    class Added(val rooms: Int, val rides: Int, val foodStops: Int, val tasks: Int, val people: Int, val contacts: Int)

    // ---------- Reading ----------

    private val ROOM_COLS = listOf(
        "place" to listOf("place", "dharamshala", "dharmshala", "hotel", "धर्मशाला", "जगह", "स्थान"),
        "floor" to listOf("floor", "मंज़िल", "मंजिल", "माला"),
        "side" to listOf("side", "wing", "तरफ़", "तरफ", "ओर"),
        "bath" to listOf("bath", "toilet", "बाथ", "शौच"),
        "extra" to listOf("extra", "ex bed", "ex. bed", "अतिरिक्त"),
        "capacity" to listOf("capacit", "total", "क्षमता", "लोग", "people"),
        "room" to listOf("room", "कमरा", "कमरे", "रूम"),
        "bed" to listOf("bed", "बेड", "पलंग"),
        "note" to listOf("note", "remark", "नोट", "टिप्पणी"),
    )
    private val RIDE_COLS = listOf(
        "station" to listOf("station", "स्टेशन", "stop", "पड़ाव", "पडाव"),
        "arrive" to listOf("arriv", "पहुँच", "पहुंच", "आगमन"),
        "depart" to listOf("depart", "प्रस्थान", "छूट", "चले"),
        "food" to listOf("food", "refresh", "meal", "खाना", "भोजन", "नाश्ता"),
        "date" to listOf("date", "तारीख", "तारीख़", "दिनांक"),
        "mode" to listOf("mode", "type", "प्रकार"),
        "ride" to listOf("journey", "train", "bus", "ट्रेन", "बस", "सफ़र", "सफर", "गाड़ी"),
    )
    private val WORK_COLS = listOf(
        "incharge" to listOf("incharge", "in-charge", "in charge", "ज़िम्मेदार", "जिम्मेदार", "प्रभारी"),
        "phone" to listOf("contact", "phone", "mobile", "मोबाइल", "फ़ोन", "फोन", "संपर्क"),
        "stage" to listOf("stage", "part", "section", "हिस्सा", "चरण"),
        "remark" to listOf("remark", "note", "detail", "टिप्पणी", "नोट", "विवरण"),
        "status" to listOf("status", "स्थिति", "done"),
        "date" to listOf("date", "तारीख", "तारीख़", "दिनांक"),
        "time" to listOf("time", "समय"),
        "task" to listOf("task", "work", "काम", "कार्य"),
    )
    private val CONTACT_COLS = listOf(
        "phone" to listOf("contact", "phone", "mobile", "number", "मोबाइल", "फ़ोन", "फोन", "नंबर", "संपर्क"),
        "group" to listOf("group", "city", "शहर", "समूह", "जगह"),
        "role" to listOf("role", "category", "work", "काम", "पद", "प्रकार"),
        "name" to listOf("name", "नाम"),
    )

    private fun norm(s: String) = s.trim().lowercase().replace(' ', ' ')

    private fun headerMap(row: List<String>, cols: List<Pair<String, List<String>>>): Map<String, Int> {
        val out = HashMap<String, Int>()
        row.forEachIndexed { i, raw ->
            val c = norm(raw)
            if (c.isEmpty() || c.length > 40) return@forEachIndexed
            val f = cols.firstOrNull { (field, kws) -> field !in out && kws.any { c.contains(it) } }?.first
            if (f != null) out[f] = i
        }
        return out
    }

    private enum class Kind { RIDE, ROOMS, WORK, CONTACTS }

    /** Which kind of sheet this is, where its heading row is, and its columns. */
    private fun detect(rows: List<List<String>>): Triple<Kind, Int, Map<String, Int>>? {
        for (i in 0 until minOf(rows.size, 12)) {
            val r = rows[i]
            headerMap(r, RIDE_COLS).let { if ("station" in it && ("arrive" in it || "depart" in it)) return Triple(Kind.RIDE, i, it) }
            headerMap(r, ROOM_COLS).let { if ("room" in it && "capacity" in it) return Triple(Kind.ROOMS, i, it) }
            headerMap(r, WORK_COLS).let { if ("task" in it && it.size >= 2) return Triple(Kind.WORK, i, it) }
            headerMap(r, CONTACT_COLS).let { if ("name" in it && "phone" in it) return Triple(Kind.CONTACTS, i, it) }
        }
        return null
    }

    private fun isExample(v: String) = norm(v).let { it.startsWith("उदाहरण") || it.startsWith("example") || it.startsWith("e.g") }

    /** A number in a cell ("5", "4 bed", "Double" = 2); null when there is none. */
    private fun count(raw: String): Int? {
        val t = norm(raw)
        Regex("""\d+""").find(t)?.let { return it.value.toIntOrNull() }
        return when {
            t.startsWith("double") || t.startsWith("डबल") -> 2
            t.startsWith("single") || t.startsWith("सिंगल") -> 1
            else -> null
        }
    }

    /** 2026-12-20, 20/12/2026 or an Excel day number (46376) to 2026-12-20. */
    fun date(raw: String): String {
        val t = raw.trim()
        ListImport.date(t).takeIf { it.isNotBlank() }?.let { return it }
        t.toDoubleOrNull()?.let { n -> if (n in 30000.0..70000.0) return Dates.fmt(LocalDate.of(1899, 12, 30).plusDays(n.toLong())) }
        return ""
    }

    fun read(tables: List<ListImport.Table>): Pack {
        val rooms = ArrayList<RoomRow>()
        val rideRows = LinkedHashMap<String, MutableList<Pair<List<String>, Map<String, Int>>>>()
        val work = ArrayList<WorkRow>()
        val contacts = ArrayList<ContactRow>()
        val skipped = ArrayList<String>()

        for (t in tables) {
            val (kind, at, cols) = detect(t.rows) ?: continue
            fun cell(r: List<String>, f: String) = cols[f]?.let { r.getOrNull(it) }?.trim().orEmpty()
            var lastPlace = ""
            var lastStage = ""
            var lastRide = t.name.trim()
            for (r in t.rows.drop(at + 1)) {
                if (r.all { it.isBlank() }) continue
                if (r.any { isExample(it) }) continue
                when (kind) {
                    Kind.ROOMS -> {
                        val room = cell(r, "room")
                        val place = cell(r, "place").ifBlank { lastPlace }.ifBlank { t.name.trim() }
                        lastPlace = place
                        if (room.isBlank() || norm(room).startsWith("total") || norm(room).startsWith("कुल")) continue
                        val bed = cell(r, "bed")
                        val cap = count(cell(r, "capacity")) ?: count(bed)
                        if (cap == null || cap <= 0) { skipped += "$place · $room"; continue }
                        rooms += RoomRow(place, cell(r, "floor"), cell(r, "side"), room, bed, cap, count(cell(r, "extra")) ?: 0, cell(r, "bath"), cell(r, "note"))
                    }
                    Kind.RIDE -> {
                        val name = cell(r, "ride").ifBlank { lastRide }.ifBlank { "सफ़र" }
                        lastRide = name
                        if (cell(r, "station").isBlank()) continue
                        rideRows.getOrPut(name) { ArrayList() } += r to cols
                    }
                    Kind.WORK -> {
                        val task = cell(r, "task")
                        val stage = cell(r, "stage").ifBlank { lastStage }
                        lastStage = stage
                        if (task.isBlank() || task.none { it.isLetter() }) continue
                        work += WorkRow(stage, task, cell(r, "remark"), cell(r, "incharge"), ListImport.normalizePhone(cell(r, "phone")),
                            date(cell(r, "date")), Journeys.time(cell(r, "time")), cell(r, "status"))
                    }
                    Kind.CONTACTS -> {
                        val name = cell(r, "name")
                        val phone = ListImport.normalizePhone(cell(r, "phone"))
                        if (name.isBlank() && phone.isBlank()) continue
                        val group = cell(r, "group").ifBlank { lastPlace }
                        lastPlace = group
                        contacts += ContactRow(group, cell(r, "role"), name, phone)
                    }
                }
            }
        }

        val rides = rideRows.map { (name, rows) ->
            fun cell(p: Pair<List<String>, Map<String, Int>>, f: String) = p.second[f]?.let { p.first.getOrNull(it) }?.trim().orEmpty()
            val modeText = norm(rows.firstNotNullOfOrNull { cell(it, "mode").ifBlank { null } } ?: name)
            val mode = if (modeText.contains("bus") || modeText.contains("बस")) Journey.BUS else Journey.TRAIN
            val day = rows.firstNotNullOfOrNull { date(cell(it, "date")).ifBlank { null } }.orEmpty()
            val stops = rows.map { p ->
                Stop(Ids.new(), cell(p, "station"), arrive = Journeys.time(cell(p, "arrive")), depart = Journeys.time(cell(p, "depart")), food = cell(p, "food"))
            }
            Ride(name, mode, day, Journeys.withDays(stops))
        }
        return Pack(rooms, rides, work, contacts, skipped)
    }

    // ---------- Adding to a plan ----------

    private fun same(a: String, b: String) = a.trim().equals(b.trim(), ignoreCase = true)

    private fun status(raw: String): String {
        val t = norm(raw)
        return when {
            t.isEmpty() -> ""
            listOf("ok", "done", "yes", "हो गया", "हुआ", "पूरा", "✓").any { t.startsWith(it) } -> Duty.DONE
            listOf("check", "देख", "जाँच", "जांच", "?").any { t.startsWith(it) } -> Duty.CHECK
            else -> ""
        }
    }

    /** Adds the chosen parts in one change. Places, rooms, rides, stages, tasks and contacts already there are updated. */
    fun apply(occId: String, p: Pack, rooms: Boolean, rides: Boolean, work: Boolean, contacts: Boolean): Added {
        var nRooms = 0; var nRides = 0; var nFood = 0; var nTasks = 0; var nPeople = 0; var nContacts = 0
        Repo.update(occId) { start ->
            val t = System.currentTimeMillis()
            var o = start
            val removed = ArrayList<String>()

            if (rooms) {
                val stays = o.stays.toMutableList()
                for ((place, list) in p.rooms.groupBy { it.place }) {
                    var si = stays.indexOfFirst { same(it.name, place) }
                    if (si < 0) { stays += Stay(Ids.new(), place, updatedAt = t); si = stays.lastIndex }
                    var st = stays[si]
                    for (r in list) {
                        val key = ListImport.roomKey(r.room)
                        val features = listOf(r.bed, r.side, r.bath).map { it.trim() }
                            .filter { it.isNotBlank() && norm(it) !in setOf("no", "नहीं", "-") }
                        val old = st.rooms.firstOrNull { ListImport.roomKey(it.name) == key }
                        val room = (old ?: Room(Ids.new(), ListImport.roomName(r.room).ifBlank { r.room.trim() })).copy(
                            capacity = r.capacity,
                            floor = r.floor.ifBlank { old?.floor.orEmpty() },
                            features = (features + (old?.features ?: emptyList())).distinct(),
                            mattresses = if (r.extra > 0) r.extra else old?.mattresses ?: 0,
                            notes = r.note.ifBlank { old?.notes.orEmpty() },
                            updatedAt = t,
                        )
                        st = st.copy(rooms = if (old != null) st.rooms.map { if (it.id == old.id) room else it } else st.rooms + room, updatedAt = t)
                        nRooms++
                    }
                    stays[si] = st
                }
                o = o.copy(stays = stays)
            }

            if (rides) {
                val events = o.events.toMutableList()
                for (ride in p.rides) {
                    val j = Journey(ride.mode, Regex("""\b\d{4,5}\b""").find(ride.name)?.value.orEmpty(), ride.stops)
                    val i = events.indexOfFirst { e -> e.journey != null && (same(e.name, ride.name) || (j.number.isNotBlank() && e.journey.number == j.number)) }
                    val old = events.getOrNull(i)
                    // Keep the stop ids already there, so food duties stay linked to their stations.
                    val stops = j.stops.map { s -> old?.journey?.stops?.firstOrNull { same(it.name, s.name) }?.let { s.copy(id = it.id) } ?: s }
                    val first = stops.firstOrNull()
                    val base = (old ?: Event(Ids.new(), "")).copy(
                        name = ride.name,
                        date = ride.date.ifBlank { old?.date.orEmpty() },
                        time = first?.let { it.depart.ifBlank { it.arrive } }.orEmpty(),
                        venue = first?.name.orEmpty(),
                        journey = j.copy(stops = stops),
                        updatedAt = t,
                    )
                    val (e, gone) = Journeys.syncFood(base, t)
                    removed += gone
                    if (old != null) events[i] = e else events += e
                    nRides++
                    nFood += stops.count { it.food.isNotBlank() }
                }
                o = o.copy(events = events)
            }

            if (work) {
                val events = o.events.toMutableList()
                val people = o.people.toMutableList()
                fun personFor(name: String, phone: String): String {
                    val byPhone = if (phone.isNotBlank()) people.firstOrNull { it.phone == phone } else null
                    val found = byPhone ?: people.firstOrNull { same(it.name, name) || (it.nameEn.isNotBlank() && same(it.nameEn, name)) }
                    if (found != null) return found.id
                    val np = HindiNames.newPerson(name, phone).copy(updatedAt = t)
                    people += np; nPeople++
                    return np.id
                }
                for ((stage, list) in p.work.groupBy { it.stage }) {
                    var ei = events.indexOfFirst { if (stage.isBlank()) it.general else same(it.name, stage) }
                    if (ei < 0) {
                        events += Event(Ids.new(), stage.ifBlank { "सामान्य" }, general = stage.isBlank(), updatedAt = t)
                        ei = events.lastIndex
                    }
                    var e = events[ei]
                    for (w in list) {
                        val names = w.incharge.split(Regex("""[,/&]|\s+और\s+|\s+and\s+""")).map { it.trim() }.filter { it.isNotBlank() }
                        val ids = names.mapIndexed { k, n -> personFor(n, if (names.size == 1 || k == 0) w.phone else "") }
                        val parts = w.remark.split(',').map { it.trim() }.filter { it.isNotBlank() }
                        val asItems = parts.size >= 4
                        val old = e.duties.firstOrNull { same(it.title, w.task) }
                        val d = (old ?: Duty(Ids.new(), w.task.trim())).copy(
                            date = w.date.ifBlank { old?.date.orEmpty() },
                            time = w.time.ifBlank { old?.time.orEmpty() },
                            items = if (asItems) (old?.items.orEmpty() + parts).distinct() else old?.items.orEmpty(),
                            notes = if (!asItems && w.remark.isNotBlank()) w.remark.trim() else old?.notes.orEmpty(),
                            personIds = (old?.personIds.orEmpty() + ids).distinct(),
                            status = status(w.status).ifBlank { old?.status.orEmpty() },
                            updatedAt = t,
                        )
                        e = e.copy(duties = if (old != null) e.duties.map { if (it.id == old.id) d else it } else e.duties + d, updatedAt = t)
                        nTasks++
                    }
                    events[ei] = e
                }
                o = o.copy(events = events, people = people)
            }

            if (contacts) {
                val vendors = o.vendors.toMutableList()
                for (c in p.contacts) {
                    val category = listOf(c.role, c.group).map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(" · ").ifBlank { c.name }
                    val i = vendors.indexOfFirst { (c.phone.isNotBlank() && it.phone == c.phone) || (same(it.category, category) && same(it.name, c.name)) }
                    val v = (vendors.getOrNull(i) ?: Vendor(Ids.new(), category)).copy(category = category, name = c.name.trim(), phone = c.phone, updatedAt = t)
                    if (i >= 0) vendors[i] = v else vendors += v
                    nContacts++
                }
                o = o.copy(vendors = vendors)
            }

            o.copy(deleted = o.deleted + removed)
        }
        return Added(nRooms, nRides, nFood, nTasks, nPeople, nContacts)
    }
}
