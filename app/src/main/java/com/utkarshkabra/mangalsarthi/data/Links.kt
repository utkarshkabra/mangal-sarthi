package com.utkarshkabra.mangalsarthi.data

/**
 * Which entry of the People list is which yatri. A family often gives one mobile for everybody, so the number
 * alone does not say who it is: the first name has to agree as well. Each yatri goes with at most one person
 * and each person with at most one yatri; a yatri with no match is simply not in the People list yet.
 */
class Links private constructor(private val o: Occasion) {
    private val personOfGuest = HashMap<String, Person>()
    private val guestOfPerson = HashMap<String, Guest>()

    init {
        val guestWords = o.guests.associate { it.id to words(it.name, it.nameEn) }
        val personWords = o.people.associate { it.id to words(it.name, it.nameEn) }
        fun link(g: Guest, p: Person) { personOfGuest[g.id] = p; guestOfPerson[p.id] = g }
        fun free(g: Guest) = g.id !in personOfGuest
        fun free(p: Person) = p.id !in guestOfPerson

        // Same mobile and the first name agrees; where a family shares it, the closest name wins.
        val byPhone = o.people.filter { it.phone.isNotBlank() }.groupBy { it.phone }
        o.guests.filter { it.phone.isNotBlank() }
            .flatMap { g -> byPhone[g.phone].orEmpty().map { p -> Triple(g, p, closeness(guestWords.getValue(g.id), personWords.getValue(p.id))) } }
            .filter { it.third > 0 }
            .sortedByDescending { it.third }
            .forEach { (g, p, _) -> if (free(g) && free(p)) link(g, p) }

        // No mobile on one side, or two different ones: only the very same full name, and only when it is the one of its kind.
        val guestNames = o.guests.filter { free(it) }.groupBy { guestWords.getValue(it.id).toSet() }
        val personNames = o.people.filter { free(it) }.groupBy { personWords.getValue(it.id).toSet() }
        for ((name, gs) in guestNames) {
            val ps = personNames[name].orEmpty()
            if (name.size >= 2 && gs.size == 1 && ps.size == 1) link(gs[0], ps[0])
        }
    }

    fun person(g: Guest): Person? = personOfGuest[g.id]
    fun guest(p: Person): Guest? = guestOfPerson[p.id]

    /**
     * Someone in the People list under another name with this yatri's mobile, when nobody else on the yatra has
     * that mobile: a pet name ("गुड्डू जी" for "सुरेश जी"), or a husband or wife. Only shown as a hint.
     */
    fun mate(g: Guest): Person? {
        if (g.phone.isBlank() || person(g) != null || o.guests.count { it.phone == g.phone } > 1) return null
        return o.people.firstOrNull { it.phone == g.phone && guest(it) == null }
    }

    /**
     * Every entry in the People list that is this yatri: their own, a second one made for them by mistake, and one
     * under another name with their mobile when nobody else on the yatra has it. Duties may have been given to
     * any of these. The text is that other name, or "" when the name agrees.
     */
    fun entries(g: Guest): List<Pair<Person, String>> {
        val own = person(g)
        val more = if (g.phone.isBlank()) emptyList() else {
            val alone = o.guests.count { it.phone == g.phone } == 1
            o.people.filter { it.phone == g.phone && it.id != own?.id && guest(it) == null }.mapNotNull { p ->
                // By the Hindi as well: the English beside it may have been typed wrong.
                val alike = closeness(words(g.name, g.nameEn), words(p.name, p.nameEn)) > 0 || closeness(words(g.name, ""), words(p.name, "")) > 0
                if (alike) p to "" else if (alone) p to p.name else null
            }
        }
        return listOfNotNull(own?.let { it to "" }) + more
    }

    /** The yatri for a person, or else the only yatri with the same mobile. */
    fun guestOrMate(p: Person): Guest? = guest(p) ?: o.guests.firstOrNull { mate(it)?.id == p.id }

    /** What a list of people to choose from uses for a yatri: their person id, or "g:" and the yatri's id. */
    fun key(g: Guest): String = person(g)?.id ?: ("g:" + g.id)

    companion object {
        @Volatile private var last: Pair<Occasion, Links>? = null

        /** Worked out once for each version of the plan. */
        fun of(o: Occasion): Links {
            last?.let { (plan, links) -> if (plan === o) return links }
            return Links(o).also { last = o to it }
        }

        /** Words that do not tell one person from another. */
        private val common = setOf("ji", "je", "sri", "srimati", "smt", "mr", "mrs", "dr", "babi", "bai", "kumar", "kumari", "devi", "lal", "sa")

        /** The sounds of a name, word by word: "ओमजी शर्मा" -> om, sarma. */
        fun words(name: String, nameEn: String): List<String> {
            val en = nameEn.ifBlank { HindiNames.toEnglish(name).ifBlank { name } }
            val all = en.split(Regex("""[^\p{L}\p{M}]+""")).map { sound(it).ifBlank { it.lowercase() } }
                .map { if (it.length >= 4 && it.endsWith("ji")) it.dropLast(2) else it }.filter { it.isNotBlank() }
            return all.filter { it !in common }.ifEmpty { all }
        }

        /** A word as it sounds, so names spelt differently still agree (Pooja/Puja, Shweta/Sweta). */
        private fun sound(word: String): String =
            word.lowercase().filter { it in 'a'..'z' }
                .replace("ee", "i").replace("oo", "u").replace("ou", "au").replace("w", "v").replace("ph", "f")
                .replace("z", "j").replace("q", "k").replace("ck", "k").replace("y", "i").replace("h", "")
                .replace(Regex("(.)\\1+"), "$1")

        /** Over 0 when a first name of the yatri is somewhere in the person's name; more for a closer match. */
        fun closeness(guest: List<String>, person: List<String>): Double {
            val firsts = if (guest.size > 1) guest.dropLast(1) else guest
            val first = firsts.maxOfOrNull { a -> person.maxOfOrNull { b -> alike(a, b) } ?: 0.0 } ?: 0.0
            if (first == 0.0) return 0.0
            val surname = if (guest.size > 1) person.maxOfOrNull { alike(guest.last(), it) } ?: 0.0 else 0.0
            return first + surname / 4
        }

        private fun alike(a: String, b: String): Double {
            if (a == b) return 1.0
            val short = if (a.length <= b.length) a else b
            val long = if (a.length <= b.length) b else a
            if (short.length >= 2 && long.startsWith(short)) return 0.9
            if (short.length >= 4 && long.endsWith(short)) return 0.85
            val same = a.zip(b).takeWhile { (x, y) -> x == y }.size
            return if (same >= 3 && same >= short.length * 0.75) 0.7 else 0.0
        }
    }
}
