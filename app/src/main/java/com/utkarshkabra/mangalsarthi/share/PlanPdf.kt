package com.utkarshkabra.mangalsarthi.share

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.utkarshkabra.mangalsarthi.R
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.Journeys
import com.utkarshkabra.mangalsarthi.data.Ticket
import com.utkarshkabra.mangalsarthi.data.Yatris
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Role
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Strings
import com.utkarshkabra.mangalsarthi.i18n.pdfByDuty
import com.utkarshkabra.mangalsarthi.i18n.pdfByPerson
import com.utkarshkabra.mangalsarthi.i18n.pdfColDayTime
import com.utkarshkabra.mangalsarthi.i18n.pdfColDuties
import com.utkarshkabra.mangalsarthi.i18n.pdfColDuty
import com.utkarshkabra.mangalsarthi.i18n.pdfColMobile
import com.utkarshkabra.mangalsarthi.i18n.pdfColName
import com.utkarshkabra.mangalsarthi.i18n.pdfColPlace
import com.utkarshkabra.mangalsarthi.i18n.pdfColRole
import com.utkarshkabra.mangalsarthi.i18n.pdfColSamagri
import com.utkarshkabra.mangalsarthi.i18n.pdfColTeam
import com.utkarshkabra.mangalsarthi.i18n.pdfColTime
import com.utkarshkabra.mangalsarthi.i18n.pdfColWork
import com.utkarshkabra.mangalsarthi.i18n.pdfContacts
import com.utkarshkabra.mangalsarthi.i18n.pdfDaily
import com.utkarshkabra.mangalsarthi.i18n.pdfDutiesOf
import com.utkarshkabra.mangalsarthi.i18n.pdfKaryakarta
import com.utkarshkabra.mangalsarthi.i18n.pdfMadeOn
import com.utkarshkabra.mangalsarthi.i18n.pdfNoDate
import com.utkarshkabra.mangalsarthi.i18n.pdfNoDuties
import com.utkarshkabra.mangalsarthi.i18n.pdfNoOne
import com.utkarshkabra.mangalsarthi.i18n.pdfPage
import com.utkarshkabra.mangalsarthi.i18n.pdfPeopleCount
import com.utkarshkabra.mangalsarthi.i18n.pdfProgram
import com.utkarshkabra.mangalsarthi.i18n.pdfSummary
import com.utkarshkabra.mangalsarthi.i18n.pdfVendors
import com.utkarshkabra.mangalsarthi.i18n.pdfWithoutDuty
import com.utkarshkabra.mangalsarthi.i18n.colNo
import com.utkarshkabra.mangalsarthi.i18n.inchargeShort
import com.utkarshkabra.mangalsarthi.i18n.roomLabel
import com.utkarshkabra.mangalsarthi.i18n.slipsCut
import com.utkarshkabra.mangalsarthi.i18n.slipsPdf
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.data.Sevas
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Stay
import com.utkarshkabra.mangalsarthi.ui.theme.Skin
import java.io.File
import java.time.LocalDate
import java.time.LocalTime

/**
 * Printable A4 PDFs of a plan, drawn on the phone: the whole programme, a duty checklist,
 * each person's duties, and the contact list. Each one is made fresh from the plan as it is now.
 */
object PlanPdf {
    /**
     * ROOM_SLIPS takes a scope in place of a person: null for every room, "s:<place id>" or "r:<room id>".
     * STAY_LIST takes a [StayList.Choice], encoded.
     */
    enum class Kind { PROGRAM, BY_DUTY, BY_PERSON, CONTACTS, ROOM_SLIPS, COACHES, GROUPS, KURTA, YATRIS, SEVA, SEVA_PEOPLE, STAY_LIST }

    class Result(val file: File, val uri: Uri, val pages: Int, val title: String)

    fun title(kind: Kind, o: Occasion, s: Strings, personId: String?): String = when (kind) {
        Kind.PROGRAM -> s.pdfProgram
        Kind.BY_DUTY -> s.pdfByDuty
        Kind.BY_PERSON -> personId?.let { o.person(it) }?.let { s.pdfDutiesOf(it.name) } ?: s.pdfByPerson
        Kind.CONTACTS -> s.pdfContacts
        Kind.ROOM_SLIPS -> personId?.takeIf { it.startsWith("s:") }?.let { o.stay(it.drop(2)) }?.let { s.slipsPdf + " · " + it.name }
            ?: personId?.takeIf { it.startsWith("r:") }?.let { o.room(it.drop(2)) }?.let { (_, r) -> s.slipsPdf + " · " + s.roomLabel(r.name, Stays.isNumberLike(r.name)) }
            ?: s.slipsPdf
        // COACHES takes a ride's id in place of a person (null: every train with seats).
        Kind.COACHES -> personId?.let { id -> o.events.firstOrNull { it.id == id } }?.let { s.coachList + " · " + it.name } ?: s.coachList
        Kind.GROUPS -> s.pdfGroups
        Kind.KURTA -> s.kurtaListTitle
        Kind.YATRIS -> s.pdfYatris
        Kind.SEVA -> personId?.let { id -> o.events.firstOrNull { it.id == id } }?.let { s.pdfSeva + " · " + it.name } ?: s.pdfSeva
        Kind.SEVA_PEOPLE -> s.pdfSevaPeople
        Kind.STAY_LIST -> StayList.decode(personId).let { ch ->
            val where = o.stay(ch.hotel)?.name ?: StayList.cities(o).firstOrNull { c -> c.any { it.id == ch.stopOf } }?.let { c -> c.first().city.trim().ifBlank { c.first().name } }
            listOfNotNull(s.stayListPdf, where).joinToString(" · ")
        }
    }

    fun make(context: Context, o: Occasion, kind: Kind, s: Strings, skin: Skin, personId: String? = null): Result {
        val title = title(kind, o, s, personId)
        // Drawn twice: the first time only counts the pages, so every footer can say "page 2 of 5".
        val counter = Writer(context, skin, o, s, title, 0)
        draw(counter, o, kind, s, personId)
        val pages = counter.close()

        val w = Writer(context, skin, o, s, title, pages)
        draw(w, o, kind, s, personId)
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val dayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        dir.listFiles()?.filter { it.lastModified() < dayAgo }?.forEach { it.delete() }
        val safe = "${o.name} - $title".replace(Regex("""[\\/:*?"<>|\r\n]"""), " ").replace(Regex("""\s+"""), " ").trim()
        val file = File(dir, "$safe.pdf")
        w.save(file)
        val uri = FileProvider.getUriForFile(context, context.packageName + ".plans", file)
        return Result(file, uri, pages, title)
    }

    private fun draw(w: Writer, o: Occasion, kind: Kind, s: Strings, personId: String?) {
        if (kind == Kind.ROOM_SLIPS) { slips(w, o, s, personId); return }
        w.newPage()
        when (kind) {
            Kind.PROGRAM -> program(w, o, s)
            Kind.BY_DUTY -> byDuty(w, o, s)
            Kind.BY_PERSON -> byPerson(w, o, s, personId)
            Kind.CONTACTS -> contacts(w, o, s)
            Kind.ROOM_SLIPS -> {}
            Kind.COACHES -> coaches(w, o, s, personId)
            Kind.GROUPS -> groups(w, o, s)
            Kind.KURTA -> kurta(w, o, s)
            Kind.YATRIS -> yatris(w, o, s)
            Kind.SEVA -> seva(w, o, s, personId)
            Kind.SEVA_PEOPLE -> sevaPeople(w, o, s)
            Kind.STAY_LIST -> stayList(w, o, s, StayList.decode(personId))
        }
    }

    // ---------- ठहरने की सूची ----------

    /** Everyone staying in each city (a new page per city), hotel by hotel or as one list, in the order chosen. */
    private fun stayList(w: Writer, o: Occasion, s: Strings, ch: StayList.Choice) {
        val hotel = o.stay(ch.hotel)
        val cities = if (hotel != null) listOf(listOf(hotel))
            else StayList.cities(o).let { all -> all.filter { c -> c.any { it.id == ch.stopOf } }.ifEmpty { all } }
        val waiting = cities.map { c -> if (hotel != null) emptyList() else StayList.waiting(o, c) }
        val everyone = cities.flatMapIndexed { i, c -> c.flatMap { StayList.rowsOf(o, it) } + waiting[i] }.map { it.guest }
        if (everyone.isEmpty()) { w.note(s.stayListNobody); return }

        // A detail nobody has is left out of the whole PDF.
        val hasNo = everyone.any { it.no > 0 }
        val hasPhone = everyone.any { it.phone.isNotBlank() }
        val hasCount = everyone.any { it.count > 1 }
        val hasMf = everyone.any { mf(it).isNotBlank() }
        val hasGroup = everyone.any { it.through.isNotBlank() }
        // "From where" gets a column only when a fair number have it; otherwise it goes under the name.
        val hasFrom = everyone.count { it.from.isNotBlank() } * 5 >= everyone.size
        val bySurname = ch.sort == StayList.Sort.SURNAME
        // The name in the letters the list is ordered by comes first, the other spelling beside it.
        fun hindi(g: Guest) = if (bySurname) StayList.surnameFirst(g.name) else g.name
        fun english(g: Guest) = StayList.english(g).let { if (bySurname) StayList.surnameFirst(it) else it }
        val hasTwo = everyone.any { StayList.english(it) != it.name }
        fun cols(withRoom: Boolean) = listOfNotNull(
            if (ch.tick) Col("", 0.4f, checkbox = true) else null,
            Col(s.colNo, 0.58f),
            if (hasNo) Col("#", 0.58f) else null,
            Col(s.pdfColName, 2.4f),
            if (hasTwo) Col("", 2.15f) else null,
            if (withRoom) Col(s.colRoom, if (ch.flat) 1.8f else 1.5f) else null,
            if (hasPhone) Col(s.pdfColMobile, 1.35f) else null,
            if (hasCount) Col(s.stayListColPeople, 0.62f) else null,
            if (hasMf) Col(s.colMF, 0.7f) else null,
            if (hasGroup) Col(s.colGroup, 1.3f) else null,
            if (hasFrom) Col(s.stayListColFrom, 1.15f) else null,
        )
        fun cells(no: Int, r: StayList.Row, withRoom: Boolean): List<Cell> {
            val g = r.guest
            val hotelName = if (ch.flat) r.stay?.name.orEmpty() else ""
            return listOfNotNull(
                if (ch.tick) Cell("") else null,
                Cell(no.toString()),
                if (hasNo) Cell(if (g.no > 0) g.no.toString() else "") else null,
                Cell(if (ch.abc) english(g) else hindi(g), if (hasFrom) "" else g.from, bold = true),
                if (hasTwo) Cell(if (ch.abc) hindi(g) else english(g).takeIf { it != hindi(g) }.orEmpty(), small = true) else null,
                if (withRoom) Cell(r.room?.name.orEmpty(), listOf(r.room?.floor.orEmpty(), hotelName).filter { it.isNotBlank() }.joinToString(" · "), bold = true, beside = true) else null,
                if (hasPhone) Cell(Phones.pretty(g.phone).ifBlank { "—" }) else null,
                if (hasCount) Cell(g.count.toString()) else null,
                if (hasMf) Cell(mf(g)) else null,
                if (hasGroup) Cell(g.through) else null,
                if (hasFrom) Cell(g.from) else null,
            )
        }
        fun table(rows: List<StayList.Row>, firstNo: Int, withRoom: Boolean) {
            var no = firstNo
            // By surname: a band above each family with how many they are.
            val lines = if (bySurname) StayList.families(rows, ch.abc).flatMap { f ->
                listOf(listOf(Cell(f.title + "  ·  " + f.rows.sumOf { it.guest.count }))) + f.rows.map { cells(no++, it, withRoom) }
            } else StayList.sorted(rows, ch.sort, ch.abc).map { cells(no++, it, withRoom) }
            w.table(cols(withRoom), lines, compact = true)
        }
        fun incharge(st: Stay) = if (st.inchargeName.isBlank() && st.inchargePhone.isBlank()) ""
            else (s.inchargeShort + ": " + st.inchargeName + "  " + Phones.pretty(st.inchargePhone)).trim()
        fun hotelHeading(st: Stay, rows: List<StayList.Row>, withDates: Boolean) = w.heading(
            st.name,
            listOf(s.roomsCount(st.rooms.size), s.pdfPeopleCount(rows.sumOf { it.guest.count }), if (withDates) StayList.dates(s, st) else "").filter { it.isNotBlank() }.joinToString("  ·  "),
            listOf(st.address, incharge(st)).filter { it.isNotBlank() }.joinToString("  ·  "),
        )

        cities.forEachIndexed { i, city ->
            if (i > 0) w.newPage()
            val perHotel = city.map { it to StayList.rowsOf(o, it) }
            val staying = perHotel.flatMap { it.second }
            // A city heading where a city is written; a wedding's hotels just follow one another.
            val named = city.first().city.isNotBlank()
            if (named || (ch.flat && city.size > 1)) w.section(StayList.cityTitle(s, city), s.pdfPeopleCount(staying.sumOf { it.guest.count }))
            val only = city.singleOrNull()
            // A city's one hotel by the same name: its heading would only say everything again.
            val same = only != null && named && (only.name.contains(only.city.trim(), true) || only.city.contains(only.name.trim(), true))
            val sortedBy = s.stayListSortedBy(s.stayListSort(ch.sort) + if (ch.sort in StayList.nameSorts) " (" + s.stayListAlphabet(ch.abc) + ")" else "")
            w.note(if (same) listOf(sortedBy, s.roomsCount(only!!.rooms.size), only.address, incharge(only)).filter { it.isNotBlank() }.joinToString("  ·  ") else sortedBy)
            var no = 1
            if (ch.flat && city.size > 1) {
                perHotel.forEach { (st, rows) -> hotelHeading(st, rows, withDates = false) }
                if (staying.isEmpty()) w.note(s.stayListNobody) else table(staying, no, withRoom = true)
                no += staying.size
            } else perHotel.forEach { (st, rows) ->
                if (!same) hotelHeading(st, rows, withDates = true)
                if (rows.isEmpty()) w.note(s.stayListNobody) else table(rows, no, withRoom = true)
                no += rows.size
            }
            if (waiting[i].isNotEmpty()) {
                w.heading(s.stayListNoRoom(), s.pdfPeopleCount(waiting[i].sumOf { it.guest.count }))
                table(waiting[i], no, withRoom = false)
            }
        }
    }

    // ---------- सेवा पारी ----------

    private fun turnRange(e: Event, d: Duty, s: Strings): String {
        val a = Sevas.turnStart(d) ?: return ""
        val b = Sevas.turnEnd(e, d) ?: return Fmt.time(a.toLocalTime(), s)
        return Fmt.time(a.toLocalTime(), s) + " – " + Fmt.time(b.toLocalTime(), s)
    }

    /** Each seva (or the one given), day by day and turn by turn; turns short of people get lines to write names. */
    private fun seva(w: Writer, o: Occasion, s: Strings, eventId: String?) {
        val list = o.sevas().filter { eventId == null || it.id == eventId }
        list.forEachIndexed { i, e ->
            if (i > 0) w.newPage()
            val sv = e.seva ?: return@forEachIndexed
            val len = if (sv.turnMin % 60 == 0) s.sevaHours(sv.turnMin / 60) else s.sevaMinutesLabel(sv.turnMin)
            w.section(e.name, e.venue)
            w.note(s.sevaEvery(len, sv.need) + " · " + s.sevaFilled(e.duties.size - Sevas.short(e).size, e.duties.size))
            val cols = listOf(Col(s.colTurn, 1.5f), Col(s.colSevaPeople, 3.0f), Col(s.pdfColMobile, 1.7f))
            for ((day, turns) in Sevas.turnsOf(e).groupBy { Sevas.turnStart(it)?.toLocalDate() }) {
                w.heading(day?.let { Fmt.dayLong(it, s) } ?: s.pdfNoDate, "")
                w.table(cols, turns.map { d ->
                    val people = d.personIds.mapNotNull { o.person(it) }
                    val blanks = List((sv.need - people.size).coerceAtLeast(0)) { "____________" }
                    listOf(
                        Cell(turnRange(e, d, s), bold = true),
                        Cell((people.map { it.name } + blanks).joinToString("\n"), warn = people.isEmpty()),
                        Cell((people.map { Phones.pretty(it.phone).ifBlank { "—" } } + blanks.map { "" }).joinToString("\n")),
                    )
                })
            }
        }
    }

    /** Everyone who sits in a सेवा पारी, with all their turns in time order. */
    private fun sevaPeople(w: Writer, o: Occasion, s: Strings) {
        val turns = o.sevas().flatMap { e -> e.duties.map { e to it } }.sortedBy { Sevas.turnStart(it.second) }
        val byPerson = o.people.mapNotNull { p ->
            val mine = turns.filter { p.id in it.second.personIds }
            if (mine.isEmpty()) null else p to mine
        }.sortedBy { it.first.name }
        val cols = listOf(Col(s.pdfColName, 1.9f), Col(s.pdfColMobile, 1.3f), Col(s.colSeva, 3.6f))
        w.table(cols, byPerson.map { (p, mine) ->
            listOf(
                Cell(p.name, bold = true),
                Cell(Phones.pretty(p.phone).ifBlank { "—" }),
                Cell(mine.joinToString("\n") { (e, d) ->
                    e.name + " · " + (Sevas.turnStart(d)?.let { Fmt.dateShort(it.toLocalDate(), s) } ?: "") + " " + turnRange(e, d, s)
                }),
            )
        })
    }

    // ---------- Yatra lists ----------

    /** Rides that have seats on them, in the order of the yatra. */
    private fun seatedRides(o: Occasion): List<Event> = Journeys.of(o).filter { e -> o.guests.any { it.ticket(e.id) != null } }

    /** "12779" rather than the ride's whole name, for a column heading. */
    private fun rideShort(e: Event): String = e.journey?.number?.takeIf { it.isNotBlank() && it.any(Char::isDigit) } ?: e.name

    private fun seatText(t: Ticket, s: Strings): String = s.ticketText(t)

    private fun mf(g: Guest): String = listOf(g.gender, if (g.age > 0) g.age.toString() else "").filter { it.isNotBlank() }.joinToString(" ")

    /** The stops of a yatra that have rooms, when there is more than one: each gets its own room column. */
    private fun roomStops(o: Occasion): List<Stay> =
        o.stops().filter { stop -> stop.any { it.rooms.isNotEmpty() } }.map { it.first() }.takeIf { it.size > 1 }.orEmpty()

    /** One "Room" column, or one per stop headed by its city ("उज्जैन 26 Dec"). */
    private fun roomCols(o: Occasion, s: Strings, weight: Float): List<Col> {
        val stops = roomStops(o)
        if (stops.isEmpty()) return listOf(Col(s.colRoom, weight))
        return stops.map { st ->
            val day = Dates.parseDate(st.fromDate)?.let { " " + Fmt.dateShort(it, s) }.orEmpty()
            Col(st.city.trim().ifBlank { st.name.substringBefore(" (").trim() } + day, weight * 0.9f)
        }
    }

    /** The guest's room in each of [roomCols]: the room in bold, the hotel under it. */
    private fun roomCells(o: Occasion, g: Guest): List<Cell> {
        val stops = roomStops(o)
        if (stops.isEmpty()) {
            val (st, r) = o.roomsOf(g).firstOrNull() ?: return listOf(Cell("—"))
            return listOf(Cell(st.name.substringBefore(" (").trim() + " · " + r.name))
        }
        return stops.map { stop ->
            o.roomAt(g, stop)?.let { (st, r) -> Cell(r.name, st.name.substringBefore(" (").trim(), bold = true) } ?: Cell("—", warn = true)
        }
    }

    private val byNumber = compareBy<Guest>({ if (it.no > 0) it.no else Int.MAX_VALUE }, { it.nameEn.ifBlank { it.name } })

    /** Each train coach by coach (with the coach leader), then RAC, confirmed, waiting, details to come, joining later, bus, not coming. */
    private fun coaches(w: Writer, o: Occasion, s: Strings, rideId: String?) {
        val rides = seatedRides(o).filter { rideId == null || it.id == rideId }
        if (rides.isEmpty()) { w.note(s.noTicketsYet); return }
        val cols = listOf(Col(s.colSeat, 1.0f), Col("#", 0.5f), Col(s.pdfColName, 2.6f), Col(s.colMF, 0.7f), Col(s.pdfColMobile, 1.55f), Col(s.colGroup, 1.3f))
        rides.forEachIndexed { i, e ->
            if (i > 0) w.newPage()
            val groups = Yatris.groups(o, e.id)
            val tickets = o.guests.mapNotNull { it.ticket(e.id) }
            val leaders = e.journey?.leaders.orEmpty()
            w.section(e.name, tickets.count { it.onRide }.toString())
            w.note(s.onRideLine(tickets.count { it.onRide }, tickets.count { it.seated }) + "\n" +
                groups.joinToString("  ·  ") { g -> (if (g.coach.isNotBlank()) g.coach else s.groupTitle("", g.status, g.note)) + " " + g.people.size })
            groups.forEach { g ->
                val leader = leaders[g.coach]?.let { id -> o.guests.firstOrNull { it.id == id } }
                w.heading(
                    s.groupTitle(g.coach, g.status, g.note) + "  ·  " + g.people.size,
                    leader?.let { s.coachLeader + ": " + it.name + "  " + Phones.pretty(it.phone) }.orEmpty(),
                )
                w.table(cols, g.people.map { (guest, t) ->
                    val seat = when {
                        t.seated -> listOf(t.berth, t.type).filter { it.isNotBlank() }.joinToString(" ")
                        t.status == Ticket.OWN -> s.placeName(t.note).ifBlank { "—" }
                        t.note.isNotBlank() -> t.note
                        else -> "—"
                    }
                    listOf(
                        Cell(seat, bold = true),
                        Cell(if (guest.no > 0) guest.no.toString() else ""),
                        Cell(guest.name, guest.nameEn.takeIf { it.isNotBlank() && it != guest.name }.orEmpty(), bold = leader?.id == guest.id),
                        Cell(mf(guest)),
                        Cell(Phones.pretty(guest.phone).ifBlank { "—" }),
                        Cell(guest.through),
                    )
                })
            }
        }
    }

    /** One page for each group head (the "through" on the lists): their yatris, seats on every train, and room. */
    private fun groups(w: Writer, o: Occasion, s: Strings) {
        val rides = seatedRides(o)
        val cols = listOf(Col("#", 0.45f), Col(s.pdfColName, 2.2f), Col(s.pdfColMobile, 1.35f)) +
            rides.map { Col(rideShort(it), 1.05f) } + roomCols(o, s, 1.1f)
        val byGroup = o.guests.groupBy { it.through.trim() }.toList().sortedWith(compareBy({ it.first.isBlank() }, { it.first }))
        w.note(s.pdfGroupsCount(byGroup.count { it.first.isNotBlank() }, o.guests.size))
        byGroup.forEachIndexed { i, (name, list) ->
            if (i > 0) w.newPage()
            w.section(name.ifBlank { s.noGroup }, list.size.toString())
            w.table(cols, list.sortedWith(byNumber).map { g ->
                listOf(
                    Cell(if (g.no > 0) g.no.toString() else ""),
                    Cell(g.name, mf(g), bold = true),
                    Cell(Phones.pretty(g.phone).ifBlank { "—" }),
                ) + rides.map { e -> g.ticket(e.id)?.let { Cell(seatText(it, s)) } ?: Cell("—") } + roomCells(o, g)
            })
        }
    }

    /** Totals by size, then every name with a box to tick when the kurta is given. */
    private fun kurta(w: Writer, o: Occasion, s: Strings) {
        val list = o.guests.filter { it.kurta.isNotBlank() }.sortedBy { it.nameEn.ifBlank { it.name } }
        val noSize = list.count { it.kurta == Ticket.KURTA_NO_SIZE }
        w.note(s.kurtaSummary(list.size, list.size - noSize, list.count { it.kurtaGiven }))
        val sizes = list.filter { it.kurta != Ticket.KURTA_NO_SIZE }.groupingBy { it.kurta }.eachCount().toSortedMap()
        if (sizes.isNotEmpty() || noSize > 0) {
            w.table(
                listOf(Col(s.kurtaSize, 1f), Col(s.colCount, 1f)),
                sizes.map { listOf(Cell(it.key, bold = true), Cell(it.value.toString())) } +
                    (if (noSize > 0) listOf(listOf(Cell(s.kurtaNoSize, warn = true), Cell(noSize.toString()))) else emptyList()),
            )
        }
        w.section(s.kurtaListTitle, list.size.toString())
        val cols = listOf(Col("", 0.32f, checkbox = true), Col("#", 0.45f), Col(s.pdfColName, 2.6f), Col(s.kurtaSize, 0.8f), Col(s.pdfColMobile, 1.5f), Col(s.colGroup, 1.3f))
        w.table(cols, list.map { g ->
            listOf(
                Cell(""),
                Cell(if (g.no > 0) g.no.toString() else ""),
                Cell(g.name, g.nameEn.takeIf { it.isNotBlank() && it != g.name }.orEmpty(), bold = true),
                if (g.kurta == Ticket.KURTA_NO_SIZE) Cell("—", warn = true) else Cell(g.kurta, if (g.kurtaGiven) "✓ " + s.kurtaGiven else "", bold = true),
                Cell(Phones.pretty(g.phone).ifBlank { "—" }),
                Cell(g.through),
            )
        })
    }

    /** Everyone by member number: M/F, age, mobile, group, seat on each train, room. */
    private fun yatris(w: Writer, o: Occasion, s: Strings) {
        val rides = seatedRides(o)
        val list = o.guests.sortedWith(byNumber)
        w.note(s.pdfYatrisCount(list.size, list.count { it.gender == "M" }, list.count { it.gender == "F" }))
        val cols = listOf(Col("#", 0.45f), Col(s.pdfColName, 2.0f), Col(s.colMF, 0.6f), Col(s.pdfColMobile, 1.3f), Col(s.colGroup, 1.0f)) +
            rides.map { Col(rideShort(it), 0.95f) } + roomCols(o, s, 0.95f)
        w.table(cols, list.map { g ->
            listOf(
                Cell(if (g.no > 0) g.no.toString() else ""),
                Cell(g.name, g.nameEn.takeIf { it.isNotBlank() && it != g.name }.orEmpty(), bold = true),
                Cell(mf(g)),
                Cell(Phones.pretty(g.phone).ifBlank { "—" }),
                Cell(g.through),
            ) + rides.map { e -> g.ticket(e.id)?.let { Cell(seatText(it, s)) } ?: Cell("—") } + roomCells(o, g)
        })
    }

    // ---------- The four reports ----------

    private fun program(w: Writer, o: Occasion, s: Strings) {
        w.note(s.pdfSummary(o.events.count { it.seva == null }, o.workDuties().size, o.people.size))
        val cols = listOf(Col(s.pdfColTime, 1.25f), Col(s.pdfColDuty, 2.3f), Col(s.pdfColTeam, 2.2f), Col(s.pdfColSamagri, 2.2f))
        val (general, dated, undated) = eventGroups(o)
        fun events(list: List<Event>) {
            for (e in list) {
                val sub = listOf(
                    e.localTime()?.let { Fmt.time(it, s) } ?: "",
                    e.venue,
                ).filter { it.isNotBlank() }.joinToString(" · ")
                w.heading(e.name, sub, e.notes)
                val duties = e.duties.sortedWith(compareBy<Duty>({ it.startDate() ?: e.localDate() ?: LocalDate.MIN }, { timeOf(e, it) ?: LocalTime.MAX }))
                if (duties.isEmpty()) {
                    w.note(s.pdfNoDuties)
                    continue
                }
                w.table(cols, duties.map { d ->
                    listOf(
                        Cell(whenInEvent(e, d, s)),
                        Cell(d.title, listOf(d.family, d.venue.takeIf { it != e.venue } ?: "", d.notes).filter { it.isNotBlank() }.joinToString(" · "), bold = true),
                        team(o, d, s, phones = false),
                        Cell(d.items.joinToString(", ")),
                    )
                })
            }
        }
        if (general.isNotEmpty()) { w.section(s.throughoutOccasion); events(general) }
        for ((day, list) in dated) { w.section(Fmt.dayLong(day, s), day.year.toString()); events(list) }
        if (undated.isNotEmpty()) { w.section(s.pdfNoDate); events(undated) }
    }

    private fun byDuty(w: Writer, o: Occasion, s: Strings) {
        w.note(s.pdfSummary(o.events.count { it.seva == null }, o.workDuties().size, o.people.size))
        val cols = listOf(Col("", 0.32f, checkbox = true), Col(s.pdfColTime, 1.15f), Col(s.pdfColDuty, 2.3f), Col(s.pdfColTeam, 2.6f), Col(s.pdfColSamagri, 2.0f))
        val all = o.workDuties()
        val daily = all.filter { (e, d) -> d.days().size > 1 || (d.startDate() == null && e.localDate() == null && e.general) }
        val byDay = all.filter { it !in daily && (it.second.startDate() ?: it.first.localDate()) != null }
            .groupBy { (e, d) -> d.startDate() ?: e.localDate()!! }.toSortedMap()
        val undated = all.filter { it !in daily && (it.second.startDate() ?: it.first.localDate()) == null }
        fun rows(list: List<Pair<Event, Duty>>, showDays: Boolean) = list
            .sortedWith(compareBy({ timeOf(it.first, it.second) ?: LocalTime.MAX }, { it.first.name }))
            .map { (e, d) ->
                val t = timeOf(e, d)?.let { Fmt.time(it, s) } ?: ""
                val time = if (showDays) listOf(dailyRange(d, s), t).filter { it.isNotBlank() }.joinToString("\n") else t
                listOf(
                    Cell(""),
                    Cell(time),
                    Cell(d.title, listOf(if (e.general) "" else e.name, d.family).filter { it.isNotBlank() }.joinToString(" · "), bold = true),
                    team(o, d, s, phones = true),
                    Cell(d.items.joinToString(", ")),
                )
            }
        if (daily.isNotEmpty()) { w.section(s.pdfDaily); w.table(cols, rows(daily, true)) }
        for ((day, list) in byDay) { w.section(Fmt.dayLong(day, s), day.year.toString()); w.table(cols, rows(list, false)) }
        if (undated.isNotEmpty()) { w.section(s.pdfNoDate); w.table(cols, rows(undated, false)) }
    }

    private fun byPerson(w: Writer, o: Occasion, s: Strings, personId: String?) {
        val cols = listOf(Col(s.pdfColDayTime, 1.7f), Col(s.pdfColDuty, 2.5f), Col(s.pdfColPlace, 1.5f), Col(s.pdfColSamagri, 2.1f))
        val dutiesOf = { p: Person ->
            o.allDuties().filter { p.id in it.second.personIds }
                .sortedWith(compareBy({ it.second.startDate() ?: it.first.localDate() ?: LocalDate.MAX }, { timeOf(it.first, it.second) ?: LocalTime.MAX }))
        }
        val people = if (personId != null) listOfNotNull(o.person(personId)) else o.people.sortedBy { it.name }
        val withDuties = people.filter { dutiesOf(it).isNotEmpty() || personId != null }
        if (personId == null) w.note(s.pdfPeopleCount(withDuties.size))
        for (p in withDuties) {
            val list = dutiesOf(p)
            w.person(p.name, Phones.pretty(p.phone), list.size)
            if (list.isEmpty()) { w.note(s.pdfNoDuties); continue }
            w.table(cols, list.map { (e, d) ->
                listOf(
                    Cell(dayAndTime(e, d, s)),
                    Cell(d.title, listOf(if (e.general) "" else e.name, d.family).filter { it.isNotBlank() }.joinToString(" · "), bold = true),
                    Cell(d.venue.ifBlank { e.venue }),
                    Cell(d.items.joinToString(", "), d.notes),
                )
            })
        }
        if (personId == null) {
            val free = o.people.filter { dutiesOf(it).isEmpty() }.sortedBy { it.name }
            if (free.isNotEmpty()) {
                w.section(s.pdfWithoutDuty, free.size.toString())
                w.paragraph(free.joinToString(",  ") { it.name })
            }
        }
    }

    private fun contacts(w: Writer, o: Occasion, s: Strings) {
        val cols = listOf(Col("#", 0.42f), Col(s.pdfColName, 2.9f), Col(s.pdfColMobile, 1.7f), Col(s.pdfColRole, 1.2f), Col(s.pdfColDuties, 0.9f))
        val count = { p: Person -> o.allDuties().count { p.id in it.second.personIds } }
        val people = o.people.sortedWith(compareByDescending<Person> { it.role }.thenBy { it.name })
        w.note(s.pdfPeopleCount(people.size))
        w.table(cols, people.mapIndexed { i, p ->
            listOf(
                Cell((i + 1).toString()),
                Cell(p.name, p.nameEn.takeIf { it.isNotBlank() && it != p.name } ?: "", bold = true),
                Cell(Phones.pretty(p.phone).ifBlank { "—" }),
                Cell(when (p.role) { Role.ORGANIZER -> s.roleOrganizer; Role.COLLABORATOR -> s.roleCollaborator; else -> s.pdfKaryakarta }),
                Cell(count(p).toString()),
            )
        })
        if (o.vendors.isNotEmpty()) {
            w.section(s.pdfVendors, o.vendors.size.toString())
            val vcols = listOf(Col("#", 0.42f), Col(s.pdfColWork, 2.4f), Col(s.pdfColName, 2.4f), Col(s.pdfColMobile, 1.9f))
            w.table(vcols, o.vendors.sortedBy { it.category }.mapIndexed { i, v ->
                listOf(Cell((i + 1).toString()), Cell(v.category, bold = true), Cell(v.name), Cell(Phones.pretty(v.phone).ifBlank { "—" }))
            })
        }
    }

    /** Slips to cut out and stick on each room's door: the room, who stays there and their numbers. */
    private fun slips(w: Writer, o: Occasion, s: Strings, scope: String?) {
        val rooms = o.stops().flatten().flatMap { st -> st.rooms.map { st to it } }.filter { (st, r) ->
            when {
                scope == null -> true
                scope.startsWith("s:") -> st.id == scope.drop(2)
                scope.startsWith("r:") -> r.id == scope.drop(2)
                else -> true
            }
        }
        val list = ArrayList<Slip>()
        for ((st, r) in rooms) {
            val rows = o.guestsIn(r.id).map { it.name to Phones.pretty(it.phone) }
            val label = s.roomLabel(r.name, Stays.isNumberLike(r.name))
            val incharge = if (st.inchargeName.isBlank() && st.inchargePhone.isBlank()) ""
            else (s.inchargeShort + ": " + st.inchargeName + "  " + Phones.pretty(st.inchargePhone)).trim()
            // A big room (a hall) may need more than one slip; numbering carries on.
            val pieces = if (rows.isEmpty()) listOf(emptyList<Pair<String, String>>()) else rows.chunked(SLIP_ROWS)
            // On a yatra the slip says which city it is for, and that stop's own dates.
            val place = if (st.city.isNotBlank() && !st.name.contains(st.city.trim(), ignoreCase = true)) st.city.trim() + " · " + st.name else st.name
            val dates = Dates.parseDate(st.fromDate)?.let { a ->
                val b = Dates.parseDate(st.toDate)?.takeIf { it.isAfter(a) }
                if (b == null) Fmt.dateShort(a, s) else Fmt.dateShort(a, s) + " – " + Fmt.dateShort(b, s)
            }
            pieces.forEachIndexed { i, piece ->
                list += Slip(place, if (pieces.size > 1) "$label (${i + 1})" else label, piece, i * SLIP_ROWS, incharge, dates)
            }
        }
        w.slips(list)
    }

    private class Slip(val place: String, val room: String, val rows: List<Pair<String, String>>, val firstNo: Int, val incharge: String, val dates: String? = null)

    private const val SLIP_ROWS = 8

    // ---------- Helpers ----------

    private fun eventGroups(o: Occasion): Triple<List<Event>, Map<LocalDate, List<Event>>, List<Event>> {
        val byTime = compareBy<Event>({ it.localTime() ?: LocalTime.MAX }, { it.name })
        // सेवा पारी have their own PDF.
        val events = o.events.filter { it.seva == null }
        val general = events.filter { it.general }.sortedWith(byTime)
        val dated = events.filter { !it.general && it.localDate() != null }.groupBy { it.localDate()!! }.toSortedMap()
            .mapValues { (_, v) -> v.sortedWith(byTime) }
        val undated = events.filter { !it.general && it.localDate() == null }.sortedWith(byTime)
        return Triple(general, dated, undated)
    }

    private fun timeOf(e: Event, d: Duty): LocalTime? = d.localTime() ?: if (d.endDate.isBlank()) e.localTime() else null

    private fun dailyRange(d: Duty, s: Strings): String {
        val days = d.days()
        return if (days.size > 1) s.everyDay(Fmt.dateShort(days.first(), s), Fmt.dateShort(days.last(), s)) else ""
    }

    /** Time of a duty inside its event's block: just the time, or its own day when it differs from the event's. */
    private fun whenInEvent(e: Event, d: Duty, s: Strings): String {
        val t = timeOf(e, d)?.let { Fmt.time(it, s) } ?: ""
        val daily = dailyRange(d, s)
        if (daily.isNotBlank()) return listOf(daily, t).filter { it.isNotBlank() }.joinToString("\n")
        val day = d.startDate()
        return if (day != null && day != e.localDate()) listOf(Fmt.dateShort(day, s), t).filter { it.isNotBlank() }.joinToString("\n") else t
    }

    private fun dayAndTime(e: Event, d: Duty, s: Strings): String {
        val daily = dailyRange(d, s)
        val t = timeOf(e, d)?.let { Fmt.time(it, s) } ?: ""
        if (daily.isNotBlank()) return listOf(daily, t).filter { it.isNotBlank() }.joinToString("\n")
        val day = d.startDate() ?: e.localDate()
        val dayText = day?.let { Fmt.dateShort(it, s) + ", " + Fmt.weekdayShort(it, s) } ?: if (e.general) s.throughoutOccasion else ""
        return listOf(dayText, t).filter { it.isNotBlank() }.joinToString("\n")
    }

    private fun team(o: Occasion, d: Duty, s: Strings, phones: Boolean): Cell {
        val people = d.personIds.mapNotNull { o.person(it) }
        if (people.isEmpty()) return Cell(s.pdfNoOne, warn = true)
        val text = if (phones) people.joinToString("\n") { p -> if (p.phone.isBlank()) p.name else p.name + "  " + Phones.pretty(p.phone) }
        else people.joinToString(", ") { it.name }
        return Cell(text)
    }

    // ---------- Drawing ----------

    private class Col(val title: String, val weight: Float, val checkbox: Boolean = false)

    /** [small]: the text in the small grey letters of [sub]. [beside]: [sub] on the same line where it fits. */
    private class Cell(
        val text: String, val sub: String = "", val bold: Boolean = false, val warn: Boolean = false,
        val small: Boolean = false, val beside: Boolean = false,
    )

    private class Writer(
        context: Context,
        skin: Skin,
        val o: Occasion,
        val s: Strings,
        val title: String,
        val totalPages: Int,
    ) {
        val doc = PdfDocument()
        private var page: PdfDocument.Page? = null
        private lateinit var c: Canvas
        var y = 0f
        var pageNo = 0

        private val regular: Typeface = ResourcesCompat.getFont(context, R.font.mukta_regular) ?: Typeface.DEFAULT
        private val semibold: Typeface = ResourcesCompat.getFont(context, R.font.mukta_semibold) ?: Typeface.DEFAULT_BOLD
        private val bold: Typeface = ResourcesCompat.getFont(context, R.font.mukta_bold) ?: Typeface.DEFAULT_BOLD
        private val display: Typeface =
            ResourcesCompat.getFont(context, if (s.code == "mr") R.font.tiro_marathi else R.font.tiro_hindi) ?: regular

        private val primary = skin.primary.toArgb()
        private val deep = skin.deep.toArgb()
        private val accent = skin.accent.toArgb()
        private val tint = skin.tint.toArgb()
        private val tint2 = skin.tint2.toArgb()
        private val ink = 0xFF2B1A1A.toInt()
        private val muted = 0xFF6E5E5E.toInt()
        private val rule = 0xFFE7DAD4.toInt()
        private val warnColor = 0xFFB3261E.toInt()
        private val white = 0xFFFFFFFF.toInt()

        private val made = s.pdfMadeOn(Fmt.dateShort(LocalDate.now(), s) + " " + LocalDate.now().year + ", " + Fmt.time(LocalTime.now(), s))

        private fun paint(tf: Typeface, size: Float, color: Int) =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = size; this.color = color }

        private fun layout(
            text: CharSequence, p: TextPaint, width: Float,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL, maxLines: Int = Int.MAX_VALUE,
            spacing: Float = 1.0f,
        ): StaticLayout =
            StaticLayout.Builder.obtain(text, 0, text.length, p, width.toInt().coerceAtLeast(1))
                .setAlignment(align)
                .setLineSpacing(0f, spacing)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setEllipsize(if (maxLines == Int.MAX_VALUE) null else TextUtils.TruncateAt.END)
                .build()

        private fun put(l: StaticLayout, x: Float, top: Float) {
            c.save(); c.translate(x, top); l.draw(c); c.restore()
        }

        private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        private fun rect(l: Float, t: Float, r: Float, b: Float, color: Int, radius: Float = 0f) {
            fill.shader = null; fill.color = color; fill.style = Paint.Style.FILL
            if (radius > 0f) c.drawRoundRect(RectF(l, t, r, b), radius, radius, fill) else c.drawRect(l, t, r, b, fill)
        }

        /** Room slips fill the whole sheet: no header, and a short footer. */
        private var slipMode = false

        fun newPage() {
            page?.let { footer(); doc.finishPage(it) }
            pageNo++
            val p = doc.startPage(PdfDocument.PageInfo.Builder(W, H, pageNo).create())
            page = p
            c = p.canvas
            if (slipMode) y = 0f else if (pageNo == 1) bigHeader() else smallHeader()
        }

        /** Six slips to a page (two across, three down), with dashed lines to cut along. */
        fun slips(list: List<Slip>) {
            slipMode = true
            val edge = 16f
            val foot = 18f
            val sw = (W - 2 * edge) / 2f
            val sh = (H - 2 * edge - foot) / 3f
            val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 0.8f; color = muted
                pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
            }
            val dates = Fmt.occasionRange(o, s)
            val pages = list.chunked(6).ifEmpty { listOf(emptyList()) }
            for (group in pages) {
                newPage()
                // Cut lines: around the six slips and between them.
                c.drawRect(edge, edge, W - edge, edge + 3 * sh, dash)
                c.drawLine(W / 2f, edge, W / 2f, edge + 3 * sh, dash)
                for (k in 1..2) c.drawLine(edge, edge + k * sh, W - edge, edge + k * sh, dash)
                group.forEachIndexed { i, slip ->
                    slip(slip, edge + (i % 2) * sw, edge + (i / 2) * sh, sw, sh, slip.dates ?: dates)
                }
            }
        }

        private fun slip(sl: Slip, x0: Float, y0: Float, sw: Float, sh: Float, dates: String) {
            val pad = 12f
            val l = x0 + pad
            val r = x0 + sw - pad
            val wd = r - l
            var yy = y0 + pad
            // Coloured band: the occasion and its dates.
            val band = 30f
            fill.style = Paint.Style.FILL
            fill.shader = LinearGradient(l, yy, r, yy + band, primary, deep, Shader.TileMode.CLAMP)
            c.drawRoundRect(RectF(l, yy, r, yy + band), 6f, 6f, fill)
            fill.shader = null
            val dl = if (dates.isNotBlank()) layout(dates, paint(semibold, 8.5f, white), 90f, Layout.Alignment.ALIGN_OPPOSITE, 1) else null
            val nl = layout(o.name, paint(semibold, 12f, white), wd - 16f - (dl?.let { 96f } ?: 0f), maxLines = 1)
            put(nl, l + 8f, yy + (band - nl.height) / 2f)
            dl?.let { put(it, r - 8f - 90f, yy + (band - it.height) / 2f) }
            yy += band + 6f
            // The place, then the room in big letters.
            val pl = layout(sl.place, paint(semibold, 11f, muted), wd, Layout.Alignment.ALIGN_CENTER, 1)
            put(pl, l, yy); yy += pl.height + 1f
            val rl = layout(sl.room, paint(bold, 30f, deep), wd, Layout.Alignment.ALIGN_CENTER, 1)
            put(rl, l, yy); yy += rl.height + 6f
            // Table: serial number, name, mobile.
            val inchargeH = if (sl.incharge.isNotBlank()) 20f else 0f
            val cw = listOf(wd * 0.13f, wd * 0.52f, wd * 0.35f)
            val headH = 18f
            rect(l, yy, r, yy + headH, primary, 3f)
            val hp = paint(semibold, 9f, white)
            var cx = l
            listOf(s.colNo, s.pdfColName, s.pdfColMobile).forEachIndexed { i, h ->
                val hl = layout(h, hp, cw[i] - 8f, maxLines = 1)
                put(hl, cx + 4f, yy + (headH - hl.height) / 2f); cx += cw[i]
            }
            yy += headH
            val bottom = y0 + sh - pad - inchargeH
            // Empty rooms get blank lines to write names by hand.
            val shown: List<Pair<String, String>?> = if (sl.rows.isEmpty()) List(5) { null } else sl.rows
            val rowH = ((bottom - yy) / maxOf(shown.size, 5)).coerceAtMost(22f)
            val np = paint(semibold, if (rowH < 17f) 9.5f else 10.5f, ink)
            val mp = paint(regular, if (rowH < 17f) 9f else 10f, ink)
            shown.forEachIndexed { i, row ->
                if (i % 2 == 1) rect(l, yy, r, yy + rowH, tint)
                cx = l
                val cells = listOf((sl.firstNo + i + 1).toString(), row?.first ?: "", row?.second ?: "")
                cells.forEachIndexed { k, text ->
                    if (text.isNotBlank()) {
                        val tl = layout(text, if (k == 1) np else mp, cw[k] - 8f, maxLines = 1)
                        put(tl, cx + 4f, yy + (rowH - tl.height) / 2f)
                    }
                    cx += cw[k]
                }
                rect(l, yy + rowH - 0.6f, r, yy + rowH, rule)
                yy += rowH
            }
            if (sl.incharge.isNotBlank()) {
                val il = layout(sl.incharge, paint(semibold, 9.5f, primary), wd, Layout.Alignment.ALIGN_CENTER, 1)
                put(il, l, y0 + sh - pad - il.height)
            }
        }

        /** Starts a new page when [h] points would not fit. Returns true if it did. */
        fun ensure(h: Float): Boolean {
            if (y + h <= H - BOTTOM) return false
            newPage()
            return true
        }

        private fun bigHeader() {
            val band = 112f
            fill.style = Paint.Style.FILL
            fill.shader = LinearGradient(0f, 0f, W.toFloat(), band, primary, deep, Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, W.toFloat(), band, fill)
            fill.shader = null
            // A string of marigold beads along the top, like a toran.
            var x = 10f
            var i = 0
            while (x < W) {
                fill.color = if (i % 3 == 2) white else accent
                c.drawCircle(x, 7f, 3.2f, fill)
                x += 13f; i++
            }
            rect(0f, band, W.toFloat(), band + 3f, accent)

            val right = layout(listOf(Fmt.occasionRange(o, s), s.appName).filter { it.isNotBlank() }.joinToString("\n"), paint(semibold, 10f, white), 150f, Layout.Alignment.ALIGN_OPPOSITE)
            put(right, W - M - 150f, 30f)
            // This font's matras reach outside its line, so it gets room above, between and below.
            val name = layout(o.name, paint(display, 24f, white), CW - 165f, maxLines = 2, spacing = 1.42f)
            put(name, M, 28f)
            val sub = layout(title, paint(semibold, 13f, white), CW - 165f, maxLines = 1)
            put(sub, M, 28f + name.height + 5f)
            y = band + 20f
        }

        private fun smallHeader() {
            val l = layout(o.name + "  ·  " + title, paint(semibold, 9.5f, primary), CW, maxLines = 1)
            put(l, M, 22f)
            rect(M, 22f + l.height + 5f, W - M, 22f + l.height + 6f, rule)
            y = 22f + l.height + 16f
        }

        private fun footer() {
            if (slipMode) {
                val p = paint(regular, 8f, muted)
                put(layout(s.slipsCut + "  ·  " + o.name, p, CW * 0.7f, maxLines = 1), 16f, H - 26f)
                put(layout(s.pdfPage(pageNo, totalPages), p, CW * 0.3f, Layout.Alignment.ALIGN_OPPOSITE, 1), W - 16f - CW * 0.3f, H - 26f)
                return
            }
            rect(M, H - 30f, W - M, H - 29.5f, rule)
            val p = paint(regular, 8.5f, muted)
            put(layout(s.appName + "  ·  " + made, p, CW * 0.7f, maxLines = 1), M, H - 25f)
            put(layout(s.pdfPage(pageNo, totalPages), p, CW * 0.3f, Layout.Alignment.ALIGN_OPPOSITE, 1), W - M - CW * 0.3f, H - 25f)
        }

        fun note(text: String) {
            val l = layout(text, paint(regular, 10f, muted), CW)
            ensure(l.height + 8f)
            put(l, M, y)
            y += l.height + 10f
        }

        fun paragraph(text: String) {
            val l = layout(text, paint(regular, 10.5f, ink), CW)
            // A long paragraph is split line by line across pages.
            var line = 0
            while (line < l.lineCount) {
                val h = (l.getLineBottom(line) - l.getLineTop(line)).toFloat()
                ensure(h)
                val sub = layout(text.substring(l.getLineStart(line), l.getLineEnd(line)), paint(regular, 10.5f, ink), CW)
                put(sub, M, y)
                y += h
                line++
            }
            y += 8f
        }

        /** A day or group heading: a soft band with a coloured edge. */
        fun section(text: String, side: String = "") {
            ensure(34f + 70f)
            y += 4f
            rect(M, y, W - M, y + 26f, tint2, 6f)
            rect(M, y, M + 4f, y + 26f, primary, 2f)
            val l = layout(text, paint(bold, 12.5f, deep), CW - 90f, maxLines = 1)
            put(l, M + 12f, y + (26f - l.height) / 2f)
            if (side.isNotBlank()) {
                val r = layout(side, paint(semibold, 10f, muted), 80f, Layout.Alignment.ALIGN_OPPOSITE, 1)
                put(r, W - M - 88f, y + (26f - r.height) / 2f)
            }
            y += 34f
        }

        /** An event's name with its time and place, and its note. */
        fun heading(text: String, sub: String, note: String = "") {
            val t = layout(text, paint(bold, 12f, ink), CW)
            val sl = if (sub.isNotBlank()) layout(sub, paint(regular, 10f, primary), CW) else null
            val nl = if (note.isNotBlank()) layout(note, paint(regular, 9.5f, muted), CW) else null
            val h = t.height + (sl?.height ?: 0) + (nl?.height ?: 0) + 6f
            ensure(h + 50f)
            put(t, M, y); y += t.height
            sl?.let { put(it, M, y); y += it.height }
            nl?.let { put(it, M, y); y += it.height }
            y += 6f
        }

        /** A person's name, number and how many duties they have. */
        fun person(name: String, phone: String, count: Int) {
            ensure(36f + 60f)
            y += 4f
            rect(M, y, W - M, y + 28f, tint2, 6f)
            fill.color = primary
            c.drawCircle(M + 15f, y + 14f, 9f, fill)
            val initial = layout(name.trim().take(1), paint(bold, 10f, white), 18f, Layout.Alignment.ALIGN_CENTER, 1)
            put(initial, M + 6f, y + 14f - initial.height / 2f)
            val l = layout(name + if (phone.isNotBlank()) "   $phone" else "", paint(bold, 12f, deep), CW - 110f, maxLines = 1)
            put(l, M + 32f, y + (28f - l.height) / 2f)
            val r = layout(s.pdfColDuties + ": " + count, paint(semibold, 10f, muted), 90f, Layout.Alignment.ALIGN_OPPOSITE, 1)
            put(r, W - M - 98f, y + (28f - r.height) / 2f)
            y += 36f
        }

        /** A row with a single cell is a band across the table (a surname with its people under it). [compact]: lower rows. */
        fun table(cols: List<Col>, rows: List<List<Cell>>, compact: Boolean = false) {
            val total = cols.sumOf { it.weight.toDouble() }.toFloat()
            val widths = cols.map { CW * it.weight / total }
            val pad = 5f
            val padY = if (compact) 2f else pad
            val bandPaint = paint(semibold, 10.5f, primary)
            val headPaint = paint(semibold, 9.5f, white)
            val mainPaint = paint(regular, 10f, ink)
            val boldPaint = paint(semibold, 10.5f, ink)
            val subPaint = paint(regular, 9f, muted)
            val warnPaint = paint(semibold, 10f, warnColor)

            fun header() {
                val ls = cols.mapIndexed { i, col -> layout(col.title, headPaint, widths[i] - 2 * pad, maxLines = 2) }
                val h = (ls.maxOf { it.height } + 2 * pad).toFloat()
                rect(M, y, W - M, y + h, primary, 4f)
                var x = M
                ls.forEachIndexed { i, l -> put(l, x + pad, y + pad); x += widths[i] }
                y += h
            }

            val headH = 9.5f * 1.4f + 2 * pad
            ensure(headH + 40f)
            header()
            var stripe = 0
            rows.forEach { row ->
                if (row.size == 1 && cols.size > 1) {
                    val l = layout(row[0].text, bandPaint, CW - 2 * pad, maxLines = 1)
                    val h = l.height + 1f
                    // Never the last line of a page: room for the first person under it too.
                    if (ensure(h + 26f)) header()
                    rect(M, y, W - M, y + h, tint2)
                    put(l, M + pad, y + 0.5f)
                    y += h
                    stripe = 0
                    return@forEach
                }
                val mains = row.mapIndexed { i, cell ->
                    val p = when { cell.warn -> warnPaint; cell.small -> subPaint; cell.bold -> boldPaint; else -> mainPaint }
                    if (cols[i].checkbox || cell.text.isBlank()) null else layout(cell.text, p, widths[i] - 2 * pad)
                }
                // How far right a "beside" sub starts, or null when it goes underneath.
                val besideAt = row.mapIndexed { i, cell ->
                    val start = if (cell.beside && cell.sub.isNotBlank() && mains[i] != null) boldPaint.measureText(cell.text) + 5f else return@mapIndexed null
                    start.takeIf { it + subPaint.measureText(cell.sub) <= widths[i] - 2 * pad }
                }
                val subs = row.mapIndexed { i, cell ->
                    if (cell.sub.isBlank()) null else layout(cell.sub, subPaint, widths[i] - 2 * pad + if (besideAt[i] != null) 2f else 0f)
                }
                val h = row.indices.maxOf { i ->
                    if (besideAt[i] != null) maxOf(mains[i]?.height ?: 0, subs[i]?.height ?: 0)
                    else (mains[i]?.height ?: 0) + (subs[i]?.height ?: 0) + if (subs[i] != null && mains[i] != null && !compact) 2 else 0
                }.toFloat().coerceAtLeast(12f) + 2 * padY
                if (ensure(h)) header()
                if (stripe++ % 2 == 1) rect(M, y, W - M, y + h, tint)
                var x = M
                row.indices.forEach { i ->
                    if (cols[i].checkbox) {
                        fill.color = primary; fill.style = Paint.Style.STROKE; fill.strokeWidth = 1f
                        c.drawRoundRect(RectF(x + pad, y + padY + 2f, x + pad + 10f, y + padY + 12f), 2f, 2f, fill)
                        fill.style = Paint.Style.FILL
                    }
                    var top = y + padY
                    // Small letters sit on the same line as the big ones beside them.
                    val drop = if (row[i].small) 1.5f else 0f
                    mains[i]?.let { put(it, x + pad, top + drop) }
                    val at = besideAt[i]
                    if (at != null) subs[i]?.let { put(it, x + pad + at, top + 1.5f) }
                    else {
                        mains[i]?.let { top += it.height + if (compact) 0f else 2f }
                        subs[i]?.let { put(it, x + pad, top) }
                    }
                    x += widths[i]
                }
                rect(M, y + h - 0.6f, W - M, y + h, rule)
                y += h
            }
            y += 12f
        }

        /** Finishes the last page and returns how many pages there were. */
        fun close(): Int {
            page?.let { footer(); doc.finishPage(it) }
            page = null
            doc.close()
            return pageNo
        }

        fun save(file: File) {
            page?.let { footer(); doc.finishPage(it) }
            page = null
            file.outputStream().use { doc.writeTo(it) }
            doc.close()
        }
    }

    // A4 in PDF points, with margins.
    private const val W = 595
    private const val H = 842
    private const val M = 36f
    private const val CW = W - 2 * M
    private const val BOTTOM = 44f
}
