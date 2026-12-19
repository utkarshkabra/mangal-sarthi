package com.utkarshkabra.mangalsarthi.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

/** A train or bus ride. It belongs to one event: the event's date is the day the ride starts. */
@Serializable
data class Journey(
    /** [TRAIN] or [BUS]. */
    @SerialName("m") val mode: String = TRAIN,
    /** Train number (12779) or the bus's name or number. */
    @SerialName("no") val number: String = "",
    @SerialName("st") val stops: List<Stop> = emptyList(),
    /** Coach leader of each coach: coach ("S5") to the yatri's (guest's) id. */
    @SerialName("cl") val leaders: Map<String, String> = emptyMap(),
) {
    companion object {
        const val TRAIN = "t"
        const val BUS = "b"
    }

    val from: String get() = stops.firstOrNull()?.name.orEmpty()
    val to: String get() = stops.lastOrNull()?.name.orEmpty()
}

/**
 * One station. Times are "HH:mm"; [day] counts from the ride's first day (0, then 1 after midnight).
 * [food] is what is served there ("चाय", "नाश्ता"); blank for a stop with nothing to arrange.
 */
@Serializable
data class Stop(
    @SerialName("i") val id: String,
    @SerialName("n") val name: String,
    @SerialName("a") val arrive: String = "",
    @SerialName("d") val depart: String = "",
    @SerialName("dy") val day: Int = 0,
    @SerialName("f") val food: String = "",
) {
    /** How long the train waits here, in minutes, when both times are known. */
    fun halt(): Int? {
        val a = Dates.parseTime(arrive) ?: return null
        val d = Dates.parseTime(depart) ?: return null
        val m = d.toSecondOfDay() / 60 - a.toSecondOfDay() / 60
        return if (m >= 0) m else m + 24 * 60
    }

    /** The time to be ready: arrival, or departure at the first station. */
    fun readyTime(): String = arrive.ifBlank { depart }
}

/** Trains and buses: their stations, and keeping each food stop's duty in step with the timetable. */
object Journeys {

    /** Events that are a ride, in travel order. */
    fun of(o: Occasion): List<Event> =
        o.events.filter { it.journey != null }.sortedWith(compareBy({ it.date.ifBlank { "9999" } }, { it.time.ifBlank { "99" } }))

    /** The day and time a stop is reached. */
    fun whenAt(e: Event, st: Stop): Pair<LocalDate?, LocalTime?> =
        e.localDate()?.plusDays(st.day.toLong()) to Dates.parseTime(st.readyTime())

    /** The name shown for a ride: "12779 मिरज → खंडवा". */
    fun title(j: Journey): String =
        listOf(j.number.trim(), if (j.from.isNotBlank() && j.to.isNotBlank()) "${j.from} → ${j.to}" else "").filter { it.isNotBlank() }.joinToString(" ")

    /** Works out each stop's day from the times: a time earlier than the one before means midnight has passed. */
    fun withDays(stops: List<Stop>): List<Stop> {
        var day = 0
        var last = -1
        return stops.map { st ->
            val a = Dates.parseTime(st.arrive)?.let { it.toSecondOfDay() / 60 }
            val d = Dates.parseTime(st.depart)?.let { it.toSecondOfDay() / 60 }
            val first = a ?: d
            if (first != null) {
                if (last >= 0 && first < last) day++
                last = first
            }
            val stopDay = day
            if (a != null && d != null && d < a) day++
            if (d != null) last = d
            st.copy(day = stopDay)
        }
    }

    /**
     * Saves a ride as an event (new or existing) and brings its food-stop duties in line:
     * each stop with food gets a duty at that station and time; a duty whose stop no longer has food is
     * removed only if nobody was given it and it has no samagri or note.
     */
    fun save(occId: String, eventId: String?, date: String, journey: Journey, name: String = ""): String {
        val id = eventId ?: Ids.new()
        Repo.update(occId) { o ->
            val t = System.currentTimeMillis()
            val j = journey.copy(stops = withDays(journey.stops))
            val old = o.events.firstOrNull { it.id == id }
            val first = j.stops.firstOrNull()
            val base = (old ?: Event(id, "")).copy(
                name = name.ifBlank { title(j) },
                date = date,
                time = first?.let { it.depart.ifBlank { it.arrive } }.orEmpty(),
                venue = first?.name.orEmpty(),
                journey = j,
                updatedAt = t,
            )
            val (synced, removed) = syncFood(base, t)
            val events = if (old != null) o.events.map { if (it.id == id) synced else it } else o.events + synced
            o.copy(events = events, deleted = o.deleted + removed)
        }
        return id
    }

    /** Food duties for an event's journey. Returns the event and the ids of duties removed. */
    fun syncFood(e: Event, t: Long): Pair<Event, List<String>> {
        val j = e.journey ?: return e to emptyList()
        val stops = j.stops.associateBy { it.id }
        val removed = ArrayList<String>()
        val kept = e.duties.filter { d ->
            if (d.stopId.isBlank()) return@filter true
            val st = stops[d.stopId]
            val gone = st == null || st.food.isBlank()
            val empty = d.personIds.isEmpty() && d.items.isEmpty() && d.notes.isBlank()
            if (gone && empty) { removed += d.id; false } else true
        }
        val duties = kept.map { d ->
            val st = stops[d.stopId] ?: return@map d
            if (st.food.isBlank()) return@map d
            val (day, time) = whenAt(e, st)
            val title = foodTitle(st)
            // A title the app made ("नाश्ता · बेलापुर") follows the stop; one the organiser wrote stays.
            val wasAuto = d.title.isBlank() || d.title.endsWith(" · ${d.venue}")
            val newDate = day?.let { Dates.fmt(it) } ?: ""
            val newTime = time?.let { Dates.fmt(it) } ?: ""
            if (d.date == newDate && d.time == newTime && d.venue == st.name && (!wasAuto || d.title == title)) d
            else d.copy(date = newDate, time = newTime, venue = st.name, title = if (wasAuto) title else d.title, updatedAt = t)
        }.toMutableList()
        for (st in j.stops) {
            if (st.food.isBlank() || duties.any { it.stopId == st.id }) continue
            val (day, time) = whenAt(e, st)
            duties += Duty(
                Ids.new(), foodTitle(st),
                date = day?.let { Dates.fmt(it) } ?: "",
                time = time?.let { Dates.fmt(it) } ?: "",
                venue = st.name, stopId = st.id, updatedAt = t,
            )
        }
        return e.copy(duties = duties) to removed
    }

    fun foodTitle(st: Stop): String = "${st.food.trim()} · ${st.name.trim()}"

    // ---------- Reading a timetable someone pasted or typed ----------

    private val TIME = Regex("""(\d{1,2})[:.](\d{2})\s*([AaPp]\.?\s*[Mm]\.?)?""")
    private val MINUTES = Regex("""\b\d+\s*(min|mins|minute|minutes|मिनट|मि)\b\.?""", RegexOption.IGNORE_CASE)

    /** "05:50 PM", "17:50", "5.50 pm" or an Excel time (0.743) to "17:50"; "" if it is not a time. */
    fun time(raw: String): String {
        val t = raw.trim()
        t.toDoubleOrNull()?.let { f ->
            if (f in 0.0..0.99999) {
                val m = Math.round(f * 24 * 60).toInt() % (24 * 60)
                return Dates.fmt(LocalTime.of(m / 60, m % 60))
            }
        }
        val m = TIME.find(t) ?: return ""
        var h = m.groupValues[1].toInt()
        val min = m.groupValues[2].toInt()
        val ampm = m.groupValues[3].lowercase().filter { it.isLetter() }
        if (ampm == "pm" && h < 12) h += 12
        if (ampm == "am" && h == 12) h = 0
        if (h !in 0..23 || min !in 0..59) return ""
        return Dates.fmt(LocalTime.of(h, min))
    }

    /**
     * Reads lines like "4 Ratlam Junction 07:45 PM 07:50 PM 5 min Dinner" (copied from a chart or Excel):
     * the words before the first time are the station, the first time is arrival, the second departure,
     * and words after the times (other than "5 min") are the food.
     */
    fun parse(text: String): List<Stop> = text.lines().mapNotNull { line ->
        val l = line.replace('\t', ' ').trim()
        if (l.isEmpty()) return@mapNotNull null
        val times = TIME.findAll(l).toList()
        if (times.isEmpty()) return@mapNotNull null
        val name = l.substring(0, times.first().range.first)
            .replace(Regex("""^\s*\d+[.)]?\s+"""), "").trim().trim('|', ',', '-').trim()
        if (name.isBlank() || name.none { it.isLetter() }) return@mapNotNull null
        val rest = l.substring(times.take(2).last().range.last + 1)
            .replace(MINUTES, " ").replace(Regex("""^[\s|,\-]+|[\s|,\-]+$"""), "").trim()
        val a = time(times[0].value)
        val d = if (times.size > 1) time(times[1].value) else ""
        Stop(Ids.new(), name, arrive = a, depart = d, food = rest.takeIf { it.any(Char::isLetter) }.orEmpty())
    }
}
