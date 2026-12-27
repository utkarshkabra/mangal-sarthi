package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Room
import com.utkarshkabra.mangalsarthi.data.Stay
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Strings
import java.text.Collator
import java.text.Normalizer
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
     * [tick]: an empty box on every row. [abc]: names in A-B-C order of their English spelling, not अ-आ-क-ख.
     */
    data class Choice(
        val stopOf: String = "",
        val hotel: String = "",
        val sort: Sort = Sort.ROOM,
        val flat: Boolean = false,
        val tick: Boolean = false,
        val abc: Boolean = false,
    ) {
        /** As the one text a PDF is made with. */
        fun encode(): String = listOf(stopOf, hotel, sort.name, if (flat) "1" else "0", if (tick) "1" else "0", if (abc) "1" else "0").joinToString("|")
    }

    fun decode(text: String?): Choice {
        val p = text.orEmpty().split("|")
        if (p.size < 5) return Choice()
        return Choice(p[0], p[1], Sort.entries.firstOrNull { it.name == p[2] } ?: Sort.ROOM, p[3] == "1", p[4] == "1", p.getOrNull(5) == "1")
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

    fun nameKey(name: String): String = words(plain(name)).joinToString(" ")

    /** "ड़" can be stored as one letter or as "ड" with a dot; both look the same, so both are made the same here. */
    private fun plain(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFC)

    /** The name in English letters: as written on the list, or else from the Hindi. */
    fun english(g: Guest): String {
        val given = g.nameEn.trim()
        if (given.isNotBlank() && given.none { it in 'ऀ'..'ॿ' }) return given
        return if (g.name.none { it in 'ऀ'..'ॿ' }) g.name.trim() else HindiNames.toEnglish(g.name).ifBlank { g.name }
    }

    /** "सुरेश जी शर्मा" -> "शर्मा सुरेश जी", so a list by surname reads by surname. */
    fun surnameFirst(name: String): String {
        val text = plain(name).trim()
        val last = surnameKey(text)
        val at = text.lastIndexOf(last)
        if (last.isBlank() || at <= 0 || text.startsWith("जय ") || text.startsWith("Jai ")) return text
        val rest = (text.substring(0, at) + " " + text.substring(at + last.length)).replace(Regex("""\s+"""), " ").trim()
        return if (rest.isBlank()) text else "$last $rest"
    }

    /** One surname and everyone with it, in order. [title] is "शर्मा", or "Sharma · शर्मा" in A-B-C order. */
    class Family(val title: String, val rows: List<Row>)

    /**
     * Everyone by surname. People are together when the Hindi surname is the same, even if the English is spelt
     * differently on the lists (Zanwar, Jhanwar); the commonest English spelling decides the A-B-C place.
     */
    fun families(rows: List<Row>, abc: Boolean): List<Family> {
        val order = collator(abc)
        return rows.groupBy { surnameKey(it.guest.name) }.map { (hindi, list) ->
            val en = list.map { surnameKey(english(it.guest)) }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key.orEmpty().replaceFirstChar { it.uppercase() }
            val sorted = sorted(list, Sort.NAME, abc)
            (if (abc) en else hindi) to Family(if (abc && en != hindi) "$en · $hindi" else hindi, sorted)
        }.sortedWith { a, b -> order.compare(a.first, b.first) }.map { it.second }
    }

    private fun collator(abc: Boolean): Collator = Collator.getInstance(if (abc) Locale.ENGLISH else Locale("hi", "IN"))

    /** The last word of the name: "सुरेश जी शर्मा" and "शर्मा" are both under शर्मा. */
    fun surnameKey(name: String): String = words(plain(name)).lastOrNull().orEmpty()

    fun sorted(rows: List<Row>, sort: Sort, abc: Boolean = false): List<Row> {
        val collator = collator(abc)
        // Blank ones always go last.
        val text = Comparator<String> { a, b ->
            when {
                a.isBlank() && b.isBlank() -> 0
                a.isBlank() -> 1
                b.isBlank() -> -1
                else -> collator.compare(a, b)
            }
        }
        val names = rows.associate { it.guest.id to nameKey(if (abc) english(it.guest) else it.guest.name) }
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
            Sort.SURNAME -> return families(rows, abc).flatMap { it.rows }
            Sort.NUMBER -> compareBy<Row> { number(it) }.then(byName)
            Sort.GROUP -> Comparator<Row> { a, b -> text.compare(a.guest.through.trim(), b.guest.through.trim()) }.then(byRoom).then(byName)
            Sort.FROM -> Comparator<Row> { a, b -> text.compare(a.guest.from.trim(), b.guest.from.trim()) }.then(byName)
            // Oldest first; no age goes last.
            Sort.AGE -> compareByDescending<Row> { it.guest.age }.then(byName)
        }
        return rows.sortedWith(order)
    }

    /** The orders in which the alphabet matters. */
    val nameSorts = setOf(Sort.NAME, Sort.SURNAME)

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
