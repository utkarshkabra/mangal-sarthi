package com.utkarshkabra.mangalsarthi.data

/**
 * Turns what was read from charts into yatris with seats, ready to show and then add with [Yatris.merge].
 * A ride the plan does not have yet is written as "new:<train>" until it is made.
 */
object ChartImport {

    const val NEW_RIDE = "new:"

    /** One person across all charts: their seats by train, and their kurta size if on the kurta list. */
    class Person(val row: Charts.Row, val seats: Map<String, Charts.Row>, val kurta: String?)

    class Built(val incoming: List<Guest>, val matches: List<Yatris.Match>, val rides: Map<String, Event?>)

    /** When several files carry the same train, keep the chart with more member numbers (then the later one). */
    fun pick(all: List<Charts.Table>): List<Charts.Table> {
        val out = ArrayList<Charts.Table>()
        for (t in all) {
            val at = out.indexOfFirst { it.kurta == t.kurta && it.train == t.train }
            if (at < 0) { out += t; continue }
            if (t.rows.count { it.no > 0 } >= out[at].rows.count { it.no > 0 }) out[at] = t
        }
        Charts.fillNumbers(out, all.flatMap { it.rows })
        return out.sortedWith(compareBy<Charts.Table>({ it.kurta }, { it.train }))
    }

    fun people(tables: List<Charts.Table>): List<Person> {
        class P(val row: Charts.Row) { val seats = LinkedHashMap<String, Charts.Row>(); var kurta: String? = null }
        val byKey = LinkedHashMap<String, P>()
        fun keyOf(r: Charts.Row) = if (r.no > 0) "#${r.no}" else r.key
        for (t in tables.sortedBy { it.kurta }) {
            for (r in t.rows) {
                val p = byKey.getOrPut(keyOf(r)) { P(r) }
                if (t.kurta) p.kurta = r.size.ifBlank { Ticket.KURTA_NO_SIZE }
                else {
                    p.seats[t.train] = r
                    // fill what the first chart did not say
                    if (p.row.mobile.isBlank()) p.row.mobile = r.mobile
                    if (p.row.age == 0) p.row.age = r.age
                    if (p.row.through.isBlank()) p.row.through = r.through
                    if (p.row.tags.isEmpty()) p.row.tags = r.tags
                }
            }
        }
        return byKey.values.map { Person(it.row, it.seats, it.kurta) }
    }

    fun titleCase(s: String) = s.trim().lowercase().split(Regex("""\s+""")).joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

    /** A yatri from one person; [rideIds] gives each train's ride id. */
    fun toGuest(p: Person, rideIds: Map<String, String>): Guest {
        val r = p.row
        val en = titleCase(r.name)
        val phone = if (r.mobile.isBlank()) "" else Phones.normalize(r.mobile)
        val hindi = if (en.contains("Hanuman", ignoreCase = true)) "जय श्री हनुमान" else HindiNames.newPerson(en, phone).name
        return Guest(
            id = Ids.new(),
            name = hindi,
            nameEn = en,
            phone = phone,
            no = r.no,
            gender = r.gender,
            age = r.age,
            through = r.through,
            tags = r.tags,
            kurta = p.kurta.orEmpty(),
            tickets = p.seats.map { (train, x) ->
                Ticket(rideIds[train] ?: (NEW_RIDE + train), x.coach, x.berth, x.type, x.status, x.note, x.self)
            },
        )
    }

    fun build(o: Occasion, tables: List<Charts.Table>): Built {
        val rides = tables.filter { !it.kurta }.map { it.train }.distinct().associateWith { Yatris.rideFor(o, it) }
        val ids = rides.mapNotNull { (k, v) -> v?.let { k to it.id } }.toMap()
        val incoming = people(tables).map { toGuest(it, ids) }
        return Built(incoming, Yatris.match(o, incoming), rides)
    }

    /** For showing what would change: seats on rides the plan already has point at them; the rest stay marked. */
    fun resolveExisting(o: Occasion, incoming: List<Guest>): List<Guest> = incoming.map { g ->
        g.copy(tickets = g.tickets.map { t ->
            if (!t.rideId.startsWith(NEW_RIDE)) t else Yatris.rideFor(o, t.rideId.removePrefix(NEW_RIDE))?.let { t.copy(rideId = it.id) } ?: t
        })
    }

    /** Makes the rides marked [NEW_RIDE] and points the tickets at them. */
    fun withRides(occId: String, incoming: List<Guest>): List<Guest> {
        val made = HashMap<String, String>()
        return incoming.map { g ->
            g.copy(tickets = g.tickets.map { t ->
                if (!t.rideId.startsWith(NEW_RIDE)) t
                else {
                    val train = t.rideId.removePrefix(NEW_RIDE)
                    val id = made.getOrPut(train) { Repo.get(occId)?.let { Yatris.rideFor(it, train)?.id } ?: Yatris.newRide(occId, train) }
                    t.copy(rideId = id)
                }
            })
        }
    }
}
