package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Groups
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.Journey
import com.utkarshkabra.mangalsarthi.data.Journeys
import com.utkarshkabra.mangalsarthi.data.Links
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Room
import com.utkarshkabra.mangalsarthi.data.Sevas
import com.utkarshkabra.mangalsarthi.data.Stay
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.data.Ticket
import com.utkarshkabra.mangalsarthi.i18n.*

/**
 * A yatri's details as WhatsApp text: seats, rooms, duties and सेवा पारी. For one person in full; for a family
 * on one mobile or a whole group, what is common (trains, hotels) once, then a few lines for each person.
 * Aadhaar digits are never part of a message.
 */
object YatriDetails {
    enum class Part { RIDES, STAY, DUTY, SEVA }

    /** A group's message is cut into parts near this length, between people. */
    private const val PART_LENGTH = 3500

    /** The parts there is anything to say about for these yatris. */
    fun available(o: Occasion, guests: List<Guest>): List<Part> = Part.entries.filter { p ->
        when (p) {
            Part.RIDES -> guests.any { rides(o, it).isNotEmpty() }
            Part.STAY -> guests.any { o.roomsOf(it).isNotEmpty() }
            Part.DUTY -> guests.any { duties(o, it).isNotEmpty() }
            Part.SEVA -> guests.any { turns(o, it).isNotEmpty() }
        }
    }

    // ---------- What one yatri has ----------

    /**
     * Their rides: the trains they are on, and the group's buses, which have no seats. A bus is left out for
     * someone who joins the yatra further on, or who is not on the train before it. Where some go by train and
     * the rest "by bus" from the same place, each one gets only their own.
     */
    private fun rides(o: Occasion, g: Guest): List<Event> {
        val all = Journeys.of(o)
        val out = ArrayList<Event>()
        var with = true
        var joinsAt = ""
        // Trains some of the group skip for a bus from the same station.
        val split = all.filter { e -> o.guests.any { it.ticket(e.id)?.status == Ticket.BUS } }
        fun busFor(train: Event) = all.firstOrNull { it.journey?.mode == Journey.BUS && startsAt(it, from(train)) }
        for ((i, e) in all.withIndex()) {
            val t = g.ticket(e.id)
            if (t != null) {
                with = t.status != Ticket.NO
                joinsAt = if (t.status == Ticket.OWN) Langs.Hi.placeName(t.note).trim() else ""
                // Joining somewhere no later ride starts from: nothing can be worked out, so leave nothing out.
                if (joinsAt.isNotBlank() && all.drop(i + 1).none { startsAt(it, joinsAt) }) joinsAt = ""
                if (with && !(t.status == Ticket.BUS && busFor(e) != null)) out += e
            } else if (e.journey?.mode == Journey.BUS && o.guests.none { it.ticket(e.id) != null }) {
                if (joinsAt.isNotBlank() && startsAt(e, joinsAt)) joinsAt = ""
                val byTrain = split.any { busFor(it)?.id == e.id && g.ticket(it.id).let { t -> t != null && t.status != Ticket.BUS } }
                if (with && joinsAt.isBlank() && !byTrain) out += e
            }
        }
        return out
    }

    /** Where a ride starts, without "जं.": from its stops, or from a name like "12630 पुणे → मिरज". */
    private fun from(e: Event): String =
        (e.journey?.stops?.firstOrNull()?.name ?: e.name.substringBefore("→", "").trim().substringAfterLast(' ')).trim().substringBefore(" जं").trim()

    private fun startsAt(e: Event, place: String): Boolean = place.isNotBlank() && from(e).let { it.isNotBlank() && (it.contains(place, true) || place.contains(it, true)) }

    /** A duty or turn of a yatri. [under]: the other name it was given under ("" when it is their own). */
    private class Job(val event: Event, val duty: Duty, val under: String)

    /** Those of [all] given to this yatri, under whichever of their entries in the People list; each one once. */
    private fun jobs(o: Occasion, g: Guest, all: List<Pair<Event, Duty>>): List<Job> {
        val entries = Links.of(o).entries(g)
        return all.mapNotNull { (e, d) ->
            val mine = entries.filter { it.first.id in d.personIds }
            if (mine.isEmpty()) null else Job(e, d, if (mine.any { it.second.isBlank() }) "" else mine.first().second)
        }
    }

    private fun duties(o: Occasion, g: Guest): List<Job> = jobs(o, g, o.workDuties())
        .sortedWith(compareBy({ (it.duty.startDate() ?: it.event.localDate())?.toString() ?: "9999" }, { (it.duty.localTime() ?: it.event.localTime())?.toString() ?: "99" }))

    private fun turns(o: Occasion, g: Guest): List<Job> = jobs(o, g, o.sevas().flatMap { e -> e.duties.map { e to it } }).sortedBy { Sevas.turnStart(it.duty) }

    /** Yatris with no सेवा पारी turn, when this yatra has any: for the sender to know before sending. */
    fun turnMissing(o: Occasion, guests: List<Guest>): List<Guest> =
        if (o.sevas().all { it.duties.isEmpty() }) emptyList() else guests.filter { turns(o, it).isEmpty() }

    /** "👥 समूह: राम मंडल": the groups a yatri is in, other than the one the message is for. */
    private fun groups(s: Strings, o: Occasion, g: Guest, except: String = ""): String =
        Groups.of(o, g).map { it.name }.filter { it != except }.joinToString(", ").let { if (it.isBlank()) "" else "\n👥 " + s.detailGroup(it) }

    // ---------- Pieces of text ----------

    private fun icon(e: Event) = if (e.journey?.mode == Journey.BUS) "🚌" else "🚆"

    private fun rideWhen(s: Strings, e: Event): String =
        listOfNotNull(e.localDate()?.let { Fmt.dateShort(it, s) }, e.localTime()?.let { Fmt.time(it, s) }).joinToString(", ")

    private fun seat(s: Strings, e: Event, g: Guest): String = g.ticket(e.id)?.let { t ->
        s.ticketText(t) + if (t.pnr.isNotBlank()) " · PNR " + t.pnr else ""
    }.orEmpty()

    /** "सीट: *S2-54*"; "बस से" or "खुद जुड़ेंगे" as they are. */
    private fun seatLine(s: Strings, e: Event, g: Guest): String {
        val text = seat(s, e, g)
        return when {
            text.isBlank() -> ""
            g.ticket(e.id)?.status in setOf(Ticket.OWN, Ticket.BUS) -> "*$text*"
            else -> s.detailSeat(text)
        }
    }

    private fun dates(s: Strings, st: Stay): String = StayList.dates(s, st)

    /** The city with the hotel, without saying the same name twice. */
    private fun place(st: Stay): String {
        val city = st.city.trim()
        return if (city.isBlank() || st.name.contains(city, true) || city.contains(st.name.trim(), true)) st.name.trim() else city + " · " + st.name.trim()
    }

    private fun room(s: Strings, r: Room): String =
        s.roomLabel(r.name, Stays.isNumberLike(r.name)) + if (r.floor.isNotBlank()) " (${r.floor})" else ""

    private fun hotelMore(s: Strings, st: Stay, indent: String): String = buildString {
        if (st.address.isNotBlank()) append("\n").append(indent).append("📍 ").append(st.address)
        if (st.inchargeName.isNotBlank() || st.inchargePhone.isNotBlank()) append("\n").append(indent).append(s.inchargeLine(st.inchargeName, Phones.pretty(st.inchargePhone)))
    }

    private fun dutyWhen(s: Strings, e: Event, d: Duty): String {
        val a = d.startDate() ?: e.localDate()
        val b = d.endDateOrStart()
        val t = (d.localTime() ?: e.localTime())?.let { Fmt.time(it, s) }
        val day = when {
            a == null -> null
            d.endDate.isNotBlank() && b != null && b.isAfter(a) -> Fmt.dateShort(a, s) + " – " + Fmt.dateShort(b, s)
            else -> Fmt.dateShort(a, s)
        }
        return listOfNotNull(day, t).joinToString(", ")
    }

    private fun turnWhen(s: Strings, e: Event, d: Duty): String {
        val a = Sevas.turnStart(d) ?: return ""
        val b = Sevas.turnEnd(e, d) ?: return ""
        return Fmt.dateShort(a.toLocalDate(), s) + ", " + Fmt.time(a.toLocalTime(), s) + " – " + Fmt.time(b.toLocalTime(), s)
    }

    private fun paren(text: String) = if (text.isBlank()) "" else " ($text)"

    private fun under(s: Strings, j: Job) = if (j.under.isBlank()) "" else " – " + s.detailUnder(j.under)

    private fun ask(s: Strings, o: Occasion): String {
        val who = listOf(o.organizerName, Phones.pretty(o.organizerPhone)).filter { it.isNotBlank() }.joinToString(" ")
        return if (who.isBlank()) "" else "\n\n" + s.detailAsk(who)
    }

    // ---------- One person, in full ----------

    fun one(s: Strings, o: Occasion, g: Guest, parts: Set<Part>): String = buildString {
        append(s.detailHello(g.name, o.name))
        groups(s, o, g).let { if (it.isNotBlank()) append("\n").append(it) }
        if (Part.RIDES in parts) rides(o, g).takeIf { it.isNotEmpty() }?.let { list ->
            append("\n\n*").append(s.detailRides).append("*")
            for (e in list) {
                append("\n").append(icon(e)).append(" ").append(e.name)
                val line = listOf(rideWhen(s, e), seatLine(s, e, g)).filter { it.isNotBlank() }.joinToString(" · ")
                if (line.isNotBlank()) append("\n     ").append(line)
            }
        }
        if (Part.STAY in parts) o.roomsOf(g).takeIf { it.isNotEmpty() }?.let { list ->
            append("\n\n*").append(s.detailStay).append("*")
            for ((st, r) in list) {
                append("\n🏨 ").append(place(st)).append(paren(dates(s, st)))
                append("\n     🚪 *").append(room(s, r)).append("*").append(hotelMore(s, st, "     "))
            }
        }
        if (Part.DUTY in parts) duties(o, g).takeIf { it.isNotEmpty() }?.let { list ->
            append("\n\n*").append(s.detailDuty).append("*")
            for (j in list) {
                val e = j.event
                val d = j.duty
                append("\n✅ ").append(d.title).append(paren(dutyWhen(s, e, d))).append(under(s, j))
                val at = d.venue.ifBlank { e.venue }
                if (at.isNotBlank() && !d.title.contains(at)) append(" 📍 ").append(at)
            }
        }
        if (Part.SEVA in parts) turns(o, g).takeIf { it.isNotEmpty() }?.let { list ->
            append("\n\n*").append(s.detailSeva).append("*")
            for (j in list) {
                val e = j.event
                append("\n🪔 ").append(e.name).append(paren(turnWhen(s, e, j.duty))).append(under(s, j))
                if (e.venue.isNotBlank()) append(" 📍 ").append(e.venue)
            }
        }
        append(ask(s, o))
    }

    // ---------- Several people ----------

    /** Trains and hotels these people share, said once. */
    private fun common(s: Strings, o: Occasion, guests: List<Guest>, parts: Set<Part>): String = buildString {
        if (Part.RIDES in parts) {
            val all = Journeys.of(o).filter { e -> guests.any { g -> rides(o, g).any { it.id == e.id } } }
            if (all.isNotEmpty()) append("\n\n*").append(s.detailRides).append("*")
            for (e in all) append("\n").append(icon(e)).append(" ").append(e.name).append(paren(rideWhen(s, e)))
        }
        if (Part.STAY in parts) {
            val used = guests.flatMap { g -> o.roomsOf(g).map { it.first.id } }.toSet()
            val hotels = o.stops().flatten().filter { it.id in used }
            if (hotels.isNotEmpty()) append("\n\n*").append(s.detailStay).append("*")
            for (st in hotels) append("\n🏨 ").append(place(st)).append(paren(dates(s, st))).append(hotelMore(s, st, "     "))
        }
    }

    /** A few lines for one person of several: seat on each train, room in each place, duties, turns. */
    private fun person(s: Strings, o: Occasion, g: Guest, parts: Set<Part>, mobile: Boolean, groupName: String = ""): String = buildString {
        append("*").append(if (g.no > 0) s.memberNo(g.no) + " " else "").append(g.name).append("*")
        if (g.count > 1) append(" (").append(s.peopleN(g.count)).append(")")
        if (mobile && g.phone.isNotBlank()) append(" 📞 ").append(g.phone)
        append(groups(s, o, g, except = groupName))
        if (Part.RIDES in parts) {
            val seats = rides(o, g).filter { g.ticket(it.id) != null }.joinToString(" · ") { e -> (e.journey?.number?.ifBlank { null } ?: e.name) + ": " + seat(s, e, g) }
            if (seats.isNotBlank()) append("\n🚆 ").append(seats)
        }
        if (Part.STAY in parts) {
            val rooms = o.roomsOf(g).joinToString(" · ") { (st, r) -> place(st) + ": " + s.roomLabel(r.name, Stays.isNumberLike(r.name)) }
            if (rooms.isNotBlank()) append("\n🏨 ").append(rooms)
        }
        if (Part.DUTY in parts) for (j in duties(o, g)) append("\n✅ ").append(j.duty.title).append(paren(dutyWhen(s, j.event, j.duty))).append(under(s, j))
        if (Part.SEVA in parts) for (j in turns(o, g)) append("\n🪔 ").append(j.event.name).append(paren(turnWhen(s, j.event, j.duty))).append(under(s, j))
    }

    /** A family on one mobile: one message with everyone in it. */
    fun family(s: Strings, o: Occasion, guests: List<Guest>, parts: Set<Part>): String =
        if (guests.size == 1) one(s, o, guests[0], parts)
        else s.detailHelloFamily(guests[0].name, o.name) + common(s, o, guests, parts) + "\n\n" +
            guests.joinToString("\n\n") { person(s, o, it, parts, mobile = false) } + ask(s, o)

    /** Everyone's details for a WhatsApp group, in parts when it is long. */
    fun group(s: Strings, o: Occasion, name: String, guests: List<Guest>, parts: Set<Part>, mobiles: Boolean): List<String> {
        val title = listOf(name, o.name).filter { it.isNotBlank() }.distinct()
        val head = "👥 *" + title.first() + "*" + title.drop(1).joinToString("") { "\n$it" } + " · " + s.groupPeople(guests.sumOf { it.count })
        val bodies = ArrayList<StringBuilder>()
        bodies += StringBuilder(common(s, o, guests, parts))
        for (g in guests) {
            val text = person(s, o, g, parts, mobiles, groupName = name)
            if (bodies.last().length + text.length > PART_LENGTH) bodies += StringBuilder()
            bodies.last().append("\n\n").append(text)
        }
        bodies.last().append(ask(s, o))
        return bodies.mapIndexed { i, b ->
            head + (if (bodies.size > 1) " " + s.sendPartTitle(i + 1, bodies.size) else "") + (if (b.startsWith("\n")) "" else "\n\n") + b
        }
    }

    /** One WhatsApp chat each: yatris by mobile, a family on one mobile together. Those without a mobile are left out. */
    fun chats(guests: List<Guest>): List<List<Guest>> = guests.filter { Phones.isValid(it.phone) }.groupBy { it.phone }.values.toList()

    /** Yatris with no room yet at some stop, for the sender to know before sending. */
    fun roomMissing(o: Occasion, guests: List<Guest>): List<Guest> {
        val ids = o.missingRoom().map { it.id }.toSet()
        return if (o.stays.none { it.rooms.isNotEmpty() }) emptyList() else guests.filter { it.id in ids }
    }
}
