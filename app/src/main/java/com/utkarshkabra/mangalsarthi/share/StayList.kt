package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Room
import com.utkarshkabra.mangalsarthi.data.Stay
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Strings
import java.text.Collator
import java.util.Locale

/**
 * ठहरने की सूची: everyone staying in a city in one list (not a slip per room). This holds what was chosen
 * for the PDF, and works out the cities, their hotels, and the order of the names.
 */
object StayList {
    enum class Sort { ROOM, NAME, SURNAME, NUMBER, GROUP, FROM, AGE }

    /**
     * [stopOf]: a place in the city wanted ("" for every city). [hotel]: only this place ("" for all).
     * [flat]: the whole city as one list with a hotel column, instead of a section for each hotel.
     * [tick]: an empty box on every row.
     */
    data class Choice(
        val stopOf: String = "",
        val hotel: String = "",
        val sort: Sort = Sort.ROOM,
        val flat: Boolean = false,
        val tick: Boolean = false,
    ) {
        /** As the one text a PDF is made with. */
        fun encode(): String = listOf(stopOf, hotel, sort.name, if (flat) "1" else "0", if (tick) "1" else "0").joinToString("|")
    }

    fun decode(text: String?): Choice {
        val p = text.orEmpty().split("|")
        if (p.size < 5) return Choice()
        return Choice(p[0], p[1], Sort.entries.firstOrNull { it.name == p[2] } ?: Sort.ROOM, p[3] == "1", p[4] == "1")
    }

    /** One person's line: where they stay, or no place when they have no room in this city. */
    class Row(val guest: Guest, val stay: Stay?, val room: Room?)

    /**
     * The cities, in travel order, each with its hotels that have rooms. Hotels of one city whose dates overlap
     * (or are not filled in) go together, so a hotel with a missing date still lands in its city's list.
     */
    fun cities(o: Occasion): List<List<Stay>> {
        val out = ArrayList<MutableList<Stay>>()
        for (stop in o.stops()) {
            val hotels = stop.filter { it.rooms.isNotEmpty() }
            val first = hotels.firstOrNull() ?: continue
            val same = out.firstOrNull { c -> first.cityKey().isNotEmpty() && c.first().cityKey() == first.cityKey() && c.any { it.clashesWith(first) } }
            if (same != null) same += hotels else out += hotels.toMutableList()
        }
        return out
    }

    /** "उज्जैन · 26 Dec – 28 Dec"; the hotels' own names when no city is written. */
    fun cityTitle(s: Strings, city: List<Stay>): String {
        val name = city.first().city.trim().ifBlank { city.joinToString(", ") { it.name } }
        val dates = city.map { dates(s, it) }.firstOrNull { it.isNotBlank() }.orEmpty()
        return listOf(name, dates).filter { it.isNotBlank() }.joinToString(" · ")
    }

    fun dates(s: Strings, st: Stay): String {
        val a = Dates.parseDate(st.fromDate) ?: return ""
        val b = Dates.parseDate(st.toDate)?.takeIf { it.isAfter(a) }
        return if (b == null) Fmt.dateShort(a, s) else Fmt.dateShort(a, s) + " – " + Fmt.dateShort(b, s)
    }

    /** Everyone with a room in this hotel. */
    fun rowsOf(o: Occasion, st: Stay): List<Row> = st.rooms.flatMap { r -> o.guestsIn(r.id).map { Row(it, st, r) } }

    /** Everyone who has no room in this city. */
    fun waiting(o: Occasion, city: List<Stay>): List<Row> =
        o.guests.filter { g -> city.none { o.roomAt(g, it) != null } }.map { Row(it, null, null) }

    // ---------- Order ----------

    private val titles = setOf("श्री", "श्रीमती", "श्रीमान", "सुश्री", "डॉ", "सौ", "कु", "shri", "shree", "smt", "mr", "mrs", "ms", "dr")
    private val respect = setOf("जी", "साहब", "साहेब", "सा", "ji", "jee", "sahab", "saheb")

    /** The words of a name that count for sorting: no "(इंदौर)", श्री, or जी. */
    private fun words(name: String): List<String> {
        val all = name.replace(Regex("""\([^)]*\)?"""), " ").split(Regex("""[\s,./]+""")).filter { w -> w.any { it.isLetter() } }
        val plain = all.filter { it.lowercase() !in titles && it.lowercase() !in respect }
        return plain.ifEmpty { all }
    }

    fun nameKey(name: String): String = words(name).joinToString(" ")

    /** The last word of the name: "अशोक जी मंत्री" and "मंत्री" are both under मंत्री. */
    fun surnameKey(name: String): String = words(name).lastOrNull().orEmpty()

    fun sorted(rows: List<Row>, sort: Sort): List<Row> {
        val collator = Collator.getInstance(Locale("hi", "IN"))
        // Blank ones always go last.
        val text = Comparator<String> { a, b ->
            when {
                a.isBlank() && b.isBlank() -> 0
                a.isBlank() -> 1
                b.isBlank() -> -1
                else -> collator.compare(a, b)
            }
        }
        val names = rows.associate { it.guest.id to nameKey(it.guest.name) }
        val byName = Comparator<Row> { a, b -> text.compare(names[a.guest.id].orEmpty(), names[b.guest.id].orEmpty()) }
        val places = rows.mapNotNull { it.stay?.id }.distinct().withIndex().associate { it.value to it.index }
        val byRoom = Comparator<Row> { a, b ->
            val pa = a.stay?.let { places[it.id] } ?: Int.MAX_VALUE
            val pb = b.stay?.let { places[it.id] } ?: Int.MAX_VALUE
            when {
                pa != pb -> pa.compareTo(pb)
                a.room == null || b.room == null -> 0
                else -> Stays.roomOrder.compare(a.room, b.room)
            }
        }
        fun number(r: Row) = if (r.guest.no > 0) r.guest.no else Int.MAX_VALUE
        val order: Comparator<Row> = when (sort) {
            Sort.ROOM -> byRoom.then(byName)
            Sort.NAME -> byName.then(byRoom)
            Sort.SURNAME -> Comparator<Row> { a, b -> text.compare(surnameKey(a.guest.name), surnameKey(b.guest.name)) }.then(byName)
            Sort.NUMBER -> compareBy<Row> { number(it) }.then(byName)
            Sort.GROUP -> Comparator<Row> { a, b -> text.compare(a.guest.through.trim(), b.guest.through.trim()) }.then(byRoom).then(byName)
            Sort.FROM -> Comparator<Row> { a, b -> text.compare(a.guest.from.trim(), b.guest.from.trim()) }.then(byName)
            // Oldest first; no age goes last.
            Sort.AGE -> compareByDescending<Row> { it.guest.age }.then(byName)
        }
        return rows.sortedWith(order)
    }

    /** The orders worth offering for these guests: no "by age" when no age is written. */
    fun sortsFor(o: Occasion): List<Sort> = Sort.entries.filter { sort ->
        when (sort) {
            Sort.NUMBER -> o.guests.any { it.no > 0 }
            Sort.GROUP -> o.guests.any { it.through.isNotBlank() }
            Sort.FROM -> o.guests.any { it.from.isNotBlank() }
            Sort.AGE -> o.guests.any { it.age > 0 }
            else -> true
        }
    }
}
