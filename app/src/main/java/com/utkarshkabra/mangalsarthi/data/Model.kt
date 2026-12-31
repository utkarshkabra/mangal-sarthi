package com.utkarshkabra.mangalsarthi.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/*
 * Occasion (a wedding, griha pravesh...) -> Events (Vinayak, Mayra, Phere...) -> Duties.
 * Short JSON names keep the WhatsApp share link small.
 */

object Role {
    const val KARYAKARTA = 0
    const val COLLABORATOR = 1
    const val ORGANIZER = 2
}

@Serializable
data class Occasion(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    @SerialName("h") val host: String = "",
    @SerialName("o") val organizerPhone: String = "",
    @SerialName("on") val organizerName: String = "",
    @SerialName("v") val version: Int = 1,
    @SerialName("u") val updatedAt: Long = 0,
    @SerialName("e") val events: List<Event> = emptyList(),
    @SerialName("p") val people: List<Person> = emptyList(),
    @SerialName("vd") val vendors: List<Vendor> = emptyList(),
    @SerialName("fs") val families: List<String> = emptyList(),
    @SerialName("x") val deleted: List<String> = emptyList(),
    @SerialName("r1") val remindFirstMin: Int = 120,
    @SerialName("r2") val remindSecondMin: Int = 60,
    /** The organiser ended the aayojan after its last day: everyone keeps it, read-only. */
    @SerialName("end") val ended: Boolean = false,
    /** Places where guests stay (a hotel, a dharamshala, a relative's house), each with its rooms. */
    @SerialName("sy") val stays: List<Stay> = emptyList(),
    /** Guests who need a place to stay: in a room, or still waiting for one. */
    @SerialName("gs") val guests: List<Guest> = emptyList(),
    /** What kind of plan this is: [YATRA] for a yatra, blank for any other aayojan. */
    @SerialName("ky") val kind: String = "",
    /** The organiser said this yatra needs no सेवा पारी: the "add" badge is not shown. */
    @SerialName("nsv") val noSeva: Boolean = false,
    /** Groups of yatris the organisers made themselves ("पाठ टीम 1"); not the same as [Guest.through]. */
    @SerialName("gr") val groups: List<YatriGroup> = emptyList(),
    /** One of the app's sample plans, with invented people: no reminders, no calls, never live. See [Samples]. */
    @SerialName("smp") val sample: Boolean = false,
) {
    companion object {
        const val YATRA = "yatra"
    }

    fun person(id: String): Person? = people.firstOrNull { it.id == id }

    fun stay(id: String): Stay? = stays.firstOrNull { it.id == id }

    // Worked out once per version of the plan (an Occasion never changes), not on every screen redraw.
    private val roomIndex: Map<String, Pair<Stay, Room>> by lazy {
        val m = HashMap<String, Pair<Stay, Room>>()
        for (s in stays) for (r in s.rooms) m.putIfAbsent(r.id, s to r)
        m
    }
    private val stayOrder: Map<String, Int> by lazy {
        val firsts = stops().flatten()
        firsts.withIndex().associate { it.value.id to it.index }
    }
    private val guestById: Map<String, Guest> by lazy { guests.associateBy { it.id } }
    private val guestRooms: Map<String, List<Pair<Stay, Room>>> by lazy { guests.associate { it.id to placesOf(it) } }
    private val roomGuests: Map<String, List<Guest>> by lazy {
        val m = HashMap<String, MutableList<Guest>>()
        for (g in guests) for ((_, r) in roomsOf(g)) m.getOrPut(r.id) { ArrayList() } += g
        m
    }

    /** The place and room for a room id. */
    fun room(id: String): Pair<Stay, Room>? = if (id.isBlank()) null else roomIndex[id]

    /**
     * Every room a guest has, one for each stop of a yatra, in travel order. A room left over from an older
     * phone that clashes with another (two rooms the same night) is not counted: [Guest.roomId] wins.
     */
    fun roomsOf(g: Guest): List<Pair<Stay, Room>> = if (guestById[g.id] === g) guestRooms[g.id].orEmpty() else placesOf(g)

    private fun placesOf(g: Guest): List<Pair<Stay, Room>> {
        val out = ArrayList<Pair<Stay, Room>>()
        for (id in g.roomIds()) {
            val found = room(id) ?: continue
            if (out.none { it.first.clashesWith(found.first) }) out += found
        }
        return out.sortedBy { stayOrder[it.first.id] ?: Int.MAX_VALUE }
    }

    /** The guest's room at the stop of place [st] (that place or another hotel the same nights), if any. */
    fun roomAt(g: Guest, st: Stay): Pair<Stay, Room>? = roomsOf(g).firstOrNull { it.first.clashesWith(st) }

    fun guestsIn(roomId: String): List<Guest> = roomGuests[roomId].orEmpty()

    /** How many people are staying in a room. */
    fun headcount(roomId: String): Int = roomGuests[roomId]?.sumOf { it.count } ?: 0

    /** Guests with no room at all (including those whose room was removed). */
    fun waitingGuests(): List<Guest> = guests.filter { roomsOf(it).isEmpty() }

    /** Guests with no room yet at the stop of place [st]. */
    fun waitingFor(st: Stay): List<Guest> = guests.filter { roomAt(it, st) == null }

    /**
     * The stops of the trip: places with the same city and dates go together (two hotels in one city),
     * in date order. Places with no city and no dates are one stop, so a plan without cities works as before.
     */
    fun stops(): List<List<Stay>> {
        val groups = LinkedHashMap<String, MutableList<Stay>>()
        for (st in stays) groups.getOrPut(st.stopKey()) { ArrayList() } += st
        return groups.values.sortedWith(compareBy({ it.first().fromDate.ifBlank { "9999" } }, { it.first().toDate })).map { it.toList() }
    }

    /** Guests who still need a room somewhere: at any stop with rooms where they have none. */
    fun missingRoom(): List<Guest> {
        val withRooms = stops().filter { stop -> stop.any { it.rooms.isNotEmpty() } }
        if (withRooms.size <= 1) return waitingGuests()
        return guests.filter { g -> withRooms.any { stop -> roomAt(g, stop.first()) == null } }
    }

    fun personByPhone(phone: String): Person? =
        if (phone.isBlank()) null else people.firstOrNull { it.phone == phone }

    fun roleOf(phone: String): Int {
        if (phone.isNotBlank() && phone == organizerPhone) return Role.ORGANIZER
        return personByPhone(phone)?.role ?: -1
    }

    /**
     * For a live occasion the invite link decides (editor or view link); otherwise the person's role in the plan.
     * Nobody edits an aayojan that has ended.
     */
    fun canEdit(phone: String): Boolean =
        !ended && (Live.role(id)?.let { it == Live.EDIT } ?: (organizerPhone.isBlank() || roleOf(phone) >= Role.COLLABORATOR))

    /** This phone's owner is the organiser (or the plan has no organiser yet). */
    fun isOrganiser(phone: String): Boolean = organizerPhone.isBlank() || (phone.isNotBlank() && phone == organizerPhone)

    /** First and last date across all events and duties, for display. */
    fun dateRange(): Pair<LocalDate, LocalDate>? {
        val dates = events.flatMap { e ->
            listOfNotNull(e.localDate()) + e.duties.flatMap { d -> listOfNotNull(d.startDate(), d.endDateOrStart()) }
        }
        if (dates.isEmpty()) return null
        return dates.min() to dates.max()
    }

    fun allDuties(): List<Pair<Event, Duty>> = events.flatMap { e -> e.duties.map { e to it } }

    /** Duties other than सेवा पारी turns: the work lists, day plans and counts use these. */
    fun workDuties(): List<Pair<Event, Duty>> = events.filter { it.seva == null }.flatMap { e -> e.duties.map { e to it } }

    /** The सेवा पारी of a yatra (Ramayan path, bhajan), each an event whose duties are its turns. */
    fun sevas(): List<Event> = events.filter { it.seva != null }.sortedWith(compareBy({ it.date }, { it.time }, { it.name }))
}

@Serializable
data class Event(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    @SerialName("d") val date: String = "",
    @SerialName("t") val time: String = "",
    @SerialName("l") val venue: String = "",
    @SerialName("no") val notes: String = "",
    @SerialName("g") val general: Boolean = false,
    @SerialName("u") val updatedAt: Long = 0,
    @SerialName("k") val duties: List<Duty> = emptyList(),
    /** A train or bus ride, with its stations. Its food stops are duties of this event (see [Duty.stopId]). */
    @SerialName("jy") val journey: Journey? = null,
    /** A सेवा पारी: a seva kept going in turns (each duty is one turn, with [Duty.endTime]). */
    @SerialName("sv") val seva: Seva? = null,
) {
    fun localDate(): LocalDate? = Dates.parseDate(date)
    fun localTime(): LocalTime? = Dates.parseTime(time)
}

@Serializable
data class Duty(
    @SerialName("i") val id: String,
    @SerialName("n") val title: String,
    @SerialName("d") val date: String = "",
    /** If set, the duty repeats every day from [date] to [endDate]. */
    @SerialName("d2") val endDate: String = "",
    @SerialName("t") val time: String = "",
    @SerialName("l") val venue: String = "",
    @SerialName("it") val items: List<String> = emptyList(),
    @SerialName("p") val personIds: List<String> = emptyList(),
    @SerialName("f") val family: String = "",
    @SerialName("no") val notes: String = "",
    @SerialName("u") val updatedAt: Long = 0,
    /** This duty's own reminder times in minutes before (0 = off); null = the occasion's setting. */
    @SerialName("r1") val remindFirstMin: Int? = null,
    @SerialName("r2") val remindSecondMin: Int? = null,
    /** Samagri items already arranged (ticked on the duty page). */
    @SerialName("dn") val done: List<String> = emptyList(),
    /** Reminders for this duty ring like an alarm until the person taps "seen". */
    @SerialName("al") val loud: Boolean = false,
    /** When something that matters to its team last changed (not samagri ticks). Used for "seen". */
    @SerialName("ch") val changedAt: Long = 0,
    /** The station this duty belongs to, when it is food or tea at a stop of its event's journey. */
    @SerialName("sp") val stopId: String = "",
    /** "" still to do, [Duty.DONE] done, [Duty.CHECK] needs checking. */
    @SerialName("st") val status: String = "",
    /** When a सेवा पारी turn ends ("HH:mm"); earlier than [time] means the next day. */
    @SerialName("t2") val endTime: String = "",
) {
    companion object {
        const val DONE = "ok"
        const val CHECK = "ck"
    }

    fun startDate(): LocalDate? = Dates.parseDate(date)
    fun endDateOrStart(): LocalDate? = Dates.parseDate(endDate) ?: startDate()
    fun localTime(): LocalTime? = Dates.parseTime(time)

    /** Every day this duty happens on. */
    fun days(): List<LocalDate> {
        val s = startDate() ?: return emptyList()
        val e = endDateOrStart() ?: s
        if (e.isBefore(s)) return listOf(s)
        val out = ArrayList<LocalDate>()
        var d = s
        while (!d.isAfter(e) && out.size < 60) { out += d; d = d.plusDays(1) }
        return out
    }
}

/** A group of yatris made in the app. A yatri can be in any number of them. */
@Serializable
data class YatriGroup(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    /** Yatris' ids; one who has since been deleted is simply not shown. */
    @SerialName("g") val members: List<String> = emptyList(),
    @SerialName("u") val updatedAt: Long = 0,
)

/**
 * A seva kept going in turns, like a 24-hour अखंड रामायण पाठ or bhajan. It starts at its event's date and time
 * and runs to [endDate] [endTime], in turns of [turnMin] minutes, with [need] people sitting in each turn.
 */
@Serializable
data class Seva(
    @SerialName("m") val turnMin: Int = 120,
    @SerialName("n") val need: Int = 1,
    @SerialName("ed") val endDate: String = "",
    @SerialName("et") val endTime: String = "",
)

@Serializable
data class Person(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    @SerialName("ne") val nameEn: String = "",
    @SerialName("m") val phone: String = "",
    @SerialName("r") val role: Int = Role.KARYAKARTA,
    @SerialName("u") val updatedAt: Long = 0,
)

/** A place where guests stay. */
@Serializable
data class Stay(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    @SerialName("a") val address: String = "",
    /** The person who looks after guests there. */
    @SerialName("cn") val inchargeName: String = "",
    @SerialName("cm") val inchargePhone: String = "",
    @SerialName("no") val notes: String = "",
    @SerialName("u") val updatedAt: Long = 0,
    @SerialName("rm") val rooms: List<Room> = emptyList(),
    /** The city or stop of a yatra ("उज्जैन"). Places with the same city and dates are one stop. */
    @SerialName("ct") val city: String = "",
    /** The first night here and the day of leaving ("2026-12-26", "2026-12-28"); blank when not known. */
    @SerialName("d1") val fromDate: String = "",
    @SerialName("d2") val toDate: String = "",
) {
    /** The nights spent here: from the first night to the night before leaving (one night if leaving is not set). */
    fun nights(): Pair<LocalDate, LocalDate>? {
        val a = Dates.parseDate(fromDate) ?: return null
        val b = Dates.parseDate(toDate)?.minusDays(1)?.takeIf { !it.isBefore(a) } ?: a
        return a to b
    }

    /** The city as compared: no case, spaces or dots ("Ujjain", "ujjain ", "उज्जैन" stay apart only by script). */
    fun cityKey(): String = city.lowercase().filter { it.isLetterOrDigit() }

    /** Places with the same key are one stop. */
    fun stopKey(): String = cityKey() + "|" + fromDate + "|" + toDate

    /**
     * A yatri can have only one room among places that clash: the same nights when both have dates,
     * otherwise the same city (two places with no city are one stop too).
     */
    fun clashesWith(other: Stay): Boolean {
        if (id == other.id) return true
        val a = nights()
        val b = other.nights()
        if (a != null && b != null) return !a.second.isBefore(b.first) && !b.second.isBefore(a.first)
        return cityKey() == other.cityKey()
    }
}

/** One room (or hall) at a place. Only the name and how many people fit are needed; the rest is optional. */
@Serializable
data class Room(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    @SerialName("c") val capacity: Int = 2,
    @SerialName("fl") val floor: String = "",
    @SerialName("ft") val features: List<String> = emptyList(),
    @SerialName("b") val beds: Int = 0,
    @SerialName("md") val mattresses: Int = 0,
    @SerialName("no") val notes: String = "",
    @SerialName("u") val updatedAt: Long = 0,
)

/** A guest family (or one person) who needs a place to stay. [roomId] is blank until they are given a room. */
@Serializable
data class Guest(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    @SerialName("ne") val nameEn: String = "",
    @SerialName("m") val phone: String = "",
    /** How many people come with this name. */
    @SerialName("c") val count: Int = 1,
    @SerialName("fr") val from: String = "",
    @SerialName("ar") val arrive: String = "",
    @SerialName("lv") val leave: String = "",
    @SerialName("r") val roomId: String = "",
    /** Ticked by the in-charge when they have reached. */
    @SerialName("ok") val arrived: Boolean = false,
    @SerialName("u") val updatedAt: Long = 0,
    /** The yatri's number on the organisers' master list (S N): the same number on every chart. */
    @SerialName("sn") val no: Int = 0,
    /** "M" or "F". */
    @SerialName("gd") val gender: String = "",
    @SerialName("ag") val age: Int = 0,
    /** Who referred this yatri: the name written on the organisers' lists. Not a group; see [YatriGroup]. */
    @SerialName("th") val through: String = "",
    /** Their seat (or waiting status) on each train or bus. */
    @SerialName("tk") val tickets: List<Ticket> = emptyList(),
    /** Kurta: "" not on the kurta list, [Ticket.KURTA_NO_SIZE] on it with no size yet, else the size. */
    @SerialName("ku") val kurta: String = "",
    @SerialName("kg") val kurtaGiven: Boolean = false,
    /** Short marks from the organisers' lists (OM, UJ). */
    @SerialName("tg") val tags: List<String> = emptyList(),
    /** Only the LAST 4 digits of the yatri's Aadhaar, to match their ID card. The full number is never kept. */
    @SerialName("a4") val aadhaar4: String = "",
    /** Rooms at the yatra's other stops. [roomId] stays the first one, so older app versions still show a room. */
    @SerialName("rx") val moreRooms: List<String> = emptyList(),
) {
    fun ticket(rideId: String): Ticket? = tickets.firstOrNull { it.rideId == rideId }

    /** Every room id this guest was given (some may since have been removed). */
    fun roomIds(): List<String> = (listOf(roomId) + moreRooms).filter { it.isNotBlank() }.distinct()

    /** The same guest with exactly these rooms. */
    fun withRooms(ids: List<String>): Guest {
        val clean = ids.filter { it.isNotBlank() }.distinct()
        return copy(roomId = clean.firstOrNull().orEmpty(), moreRooms = clean.drop(1))
    }

    companion object {
        /** Keeps only the last 4 digits of whatever was typed or pasted (a full Aadhaar number too). */
        fun aadhaarLast4(text: String): String = text.filter(Char::isDigit).takeLast(4)
    }
}

/** A yatri's place on one train or bus (a ride: an event with a journey). */
@Serializable
data class Ticket(
    @SerialName("e") val rideId: String,
    @SerialName("c") val coach: String = "",
    @SerialName("b") val berth: String = "",
    /** LO, MD, UP, SL or SU. */
    @SerialName("t") val type: String = "",
    /** [SEAT] (coach and berth), [RAC], [WL], [CNF], [NA], [OWN], [BUS] or [NO]. */
    @SerialName("s") val status: String = SEAT,
    /** The RAC or waiting number, or where they join ([OWN]). */
    @SerialName("x") val note: String = "",
    /** They booked this ticket themselves. */
    @SerialName("self") val self: Boolean = false,
    @SerialName("p") val pnr: String = "",
) {
    companion object {
        const val SEAT = ""
        const val RAC = "RAC"
        const val WL = "WL"
        /** Confirmed, but the coach and berth are not known yet. */
        const val CNF = "CNF"
        /** Travelling on this train, seat details not in yet. */
        const val NA = "NA"
        /** Not on this ride: joins on the way or comes on their own ([note] says where). */
        const val OWN = "OWN"
        /** Goes by the group's bus instead of this train. */
        const val BUS = "BUS"
        /** Not travelling with the group on this ride. */
        const val NO = "NO"
        const val KURTA_NO_SIZE = "?"
        val TYPES = listOf("LO", "MD", "UP", "SL", "SU")
    }

    /** Has a coach and berth. */
    val seated: Boolean get() = status == SEAT && coach.isNotBlank()

    /** Travels on this ride with the group (seat or not). */
    val onRide: Boolean get() = status !in setOf(OWN, BUS, NO)
}

@Serializable
data class Vendor(
    @SerialName("i") val id: String,
    @SerialName("c") val category: String,
    @SerialName("n") val name: String = "",
    @SerialName("m") val phone: String = "",
    @SerialName("u") val updatedAt: Long = 0,
)

object Ids {
    private const val CHARS = "abcdefghijkmnpqrstuvwxyz23456789"
    fun new(): String = (1..8).map { CHARS[Random.nextInt(CHARS.length)] }.joinToString("")
}

object Dates {
    private val ISO = DateTimeFormatter.ISO_LOCAL_DATE
    private val TIME = DateTimeFormatter.ofPattern("HH:mm")

    fun parseDate(s: String): LocalDate? = if (s.isBlank()) null else runCatching { LocalDate.parse(s, ISO) }.getOrNull()
    fun parseTime(s: String): LocalTime? = if (s.isBlank()) null else runCatching { LocalTime.parse(s, TIME) }.getOrNull()
    fun fmt(d: LocalDate): String = d.format(ISO)
    fun fmt(t: LocalTime): String = t.format(TIME)

    fun shift(s: String, days: Long): String = parseDate(s)?.plusDays(days)?.let { fmt(it) } ?: s
}

object Phones {
    /** Keeps the last 10 digits of an Indian mobile number: +91 98220 12345 -> 9822012345. */
    fun normalize(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            digits.length > 10 -> digits.takeLast(10)
            else -> digits
        }
    }

    fun isValid(p: String): Boolean = p.length == 10 && p[0] in "6789"

    fun pretty(p: String): String = if (p.length == 10) "${p.substring(0, 5)} ${p.substring(5)}" else p
}
