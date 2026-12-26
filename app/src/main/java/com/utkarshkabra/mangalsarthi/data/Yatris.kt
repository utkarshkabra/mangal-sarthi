package com.utkarshkabra.mangalsarthi.data

/**
 * Yatris on a yatra: finding the yatri a chart line is about, and adding what a chart or plan file knows
 * (member number, M/F, age, group head, seats, kurta) without throwing away what people typed in the app.
 */
object Yatris {

    /** How a line found its yatri. */
    enum class How { NUMBER, PHONE, NAME, SIMILAR, NEW }

    class Match(val guestId: String?, val how: How)

    private fun compact(s: String) = s.lowercase().filter { it in 'a'..'z' }
    private fun lastWord(s: String) = compact(s.trim().split(Regex("""\s+""")).lastOrNull().orEmpty())
    private fun firstWord(s: String) = compact(s.trim().split(Regex("""\s+""")).firstOrNull().orEmpty())
    private fun names(g: Guest) = setOf(compact(g.nameEn), compact(g.name)) - ""
    private fun digits(p: String) = p.filter { it.isDigit() }.takeLast(10)

    private fun phonesAgree(g: Guest, phone: String) = g.phone.isBlank() || phone.isBlank() || digits(g.phone) == digits(phone)

    private fun distance(a: String, b: String): Int {
        val prev = IntArray(b.length + 1) { it }
        val cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            for (j in 1..b.length) {
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
            }
            System.arraycopy(cur, 0, prev, 0, cur.size)
        }
        return prev[b.length]
    }

    /** A spelling slip: Omprkash / Omprakash, Gattni / Gattani. */
    private fun similar(guestName: String, name: String): Boolean {
        val a = compact(guestName)
        val b = compact(name)
        if (a.length < 6 || b.length < 6) return false
        val allowed = if (minOf(a.length, b.length) >= 10) 2 else 1
        return distance(a, b) <= allowed && distance(lastWord(guestName), lastWord(name)) <= 1
    }

    /** Puts yatris in a group (blank: in none). A yatri is in one group at a time. */
    fun setGroup(occId: String, guestIds: Collection<String>, group: String) = Repo.update(occId) { o ->
        val t = System.currentTimeMillis()
        o.copy(guests = o.guests.map { if (it.id in guestIds) it.copy(through = group.trim(), updatedAt = t) else it })
    }

    /**
     * Finds the yatri for each incoming person: by member number, then mobile and first name, then the same name,
     * and last a one-letter-off spelling when exactly one yatri fits. Each yatri is matched at most once.
     */
    fun match(o: Occasion, incoming: List<Guest>): List<Match> {
        val taken = HashSet<String>()
        val result = arrayOfNulls<Match>(incoming.size)
        fun pass(how: How, fits: (Guest, Guest) -> Boolean) {
            incoming.forEachIndexed { i, x ->
                if (result[i] != null) return@forEachIndexed
                val g = o.guests.firstOrNull { it.id !in taken && fits(it, x) } ?: return@forEachIndexed
                taken += g.id
                result[i] = Match(g.id, how)
            }
        }
        pass(How.NUMBER) { g, x -> x.no > 0 && g.no == x.no }
        pass(How.PHONE) { g, x ->
            x.phone.isNotBlank() && (g.no == 0 || x.no == 0) && digits(g.phone) == digits(x.phone) &&
                names(g).any { it.startsWith(firstWord(x.nameEn.ifBlank { x.name })) }
        }
        pass(How.NAME) { g, x ->
            (g.no == 0 || x.no == 0) && phonesAgree(g, x.phone) && (names(g) intersect names(x)).isNotEmpty()
        }
        incoming.forEachIndexed { i, x ->
            if (result[i] != null) return@forEachIndexed
            val en = x.nameEn.ifBlank { x.name }
            val fits = o.guests.filter { g ->
                g.id !in taken && (g.no == 0 || x.no == 0) && phonesAgree(g, x.phone) && names(g).any { similar(it, en) }
            }
            result[i] = if (fits.size == 1) Match(fits[0].id, How.SIMILAR).also { taken += fits[0].id } else Match(null, How.NEW)
        }
        return result.map { it!! }
    }

    class Added(val added: Int, val updated: Int, val seats: Int, val seatsChanged: Int)

    /** Yatris left over after matching: on the plan but not on a complete, latest list. */
    fun notOnList(o: Occasion, matches: List<Match>): List<Guest> {
        val found = matches.mapNotNull { it.guestId }.toSet()
        return o.guests.filter { it.id !in found }
    }

    /** What adding would change, to show first: names spelled differently, seats new and changed. */
    class Preview(val renamed: List<Pair<Guest, Guest>>, val newSeats: Int, val changedSeats: Int)

    fun preview(o: Occasion, incoming: List<Guest>, matches: List<Match>, latest: Boolean): Preview {
        val renamed = ArrayList<Pair<Guest, Guest>>()
        var fresh = 0
        var changed = 0
        incoming.forEachIndexed { i, x ->
            val old = matches[i].guestId?.let { id -> o.guests.firstOrNull { it.id == id } }
            if (old == null) { fresh += x.tickets.size; return@forEachIndexed }
            if (latest && x.nameEn.isNotBlank() && compact(x.nameEn) != compact(old.nameEn)) renamed += old to x
            x.tickets.forEach { tk ->
                val before = old.ticket(tk.rideId)
                when {
                    before == null -> fresh++
                    before.copy(pnr = "") != tk.copy(pnr = "") -> changed++
                }
            }
        }
        return Preview(renamed, fresh, changed)
    }

    /**
     * Adds [incoming] (each with its tickets already pointing at rides of this plan). [targets] holds the yatri each one is
     * for, or null for a new yatri. A seat on a ride replaces the old seat on that ride.
     * With [latest] (the organisers' lists, which are the latest word) their name spelling, number, mobile, M/F, age and
     * group head replace what the app had; without it only empty fields are filled. [remove] are yatris the person chose to
     * take off because the latest list no longer has them. All of this was shown before adding.
     */
    fun merge(occId: String, incoming: List<Guest>, targets: List<String?>, latest: Boolean = false, remove: Set<String> = emptySet()): Added {
        var added = 0
        var updated = 0
        var seats = 0
        var changed = 0
        Repo.update(occId) { o ->
            val t = System.currentTimeMillis()
            val all = o.guests.toMutableList()
            incoming.forEachIndexed { i, x ->
                val id = targets.getOrNull(i)
                val at = if (id == null) -1 else all.indexOfFirst { it.id == id }
                if (at < 0) {
                    all += x.copy(id = Ids.new(), updatedAt = t)
                    added++
                    seats += x.tickets.size
                    return@forEachIndexed
                }
                val old = all[at]
                var tickets = old.tickets
                for (tk in x.tickets) {
                    val before = tickets.firstOrNull { it.rideId == tk.rideId }
                    val merged = if (before == null) tk else tk.copy(pnr = tk.pnr.ifBlank { before.pnr })
                    if (before == merged) continue
                    if (before == null) seats++ else changed++
                    tickets = tickets.filter { it.rideId != tk.rideId } + merged
                }
                fun pick(was: String, new: String) = if (latest) new.ifBlank { was } else was.ifBlank { new }
                val renamed = latest && x.nameEn.isNotBlank() && compact(x.nameEn) != compact(old.nameEn)
                val next = old.copy(
                    name = if (renamed) x.name else old.name,
                    nameEn = if (renamed) x.nameEn else old.nameEn.ifBlank { x.nameEn },
                    no = if (latest && x.no > 0 || old.no == 0) x.no.takeIf { it > 0 } ?: old.no else old.no,
                    phone = pick(old.phone, x.phone),
                    from = old.from.ifBlank { x.from },
                    gender = pick(old.gender, x.gender),
                    age = if (latest && x.age > 0 || old.age == 0) x.age.takeIf { it > 0 } ?: old.age else old.age,
                    through = pick(old.through, x.through),
                    kurta = if (x.kurta.isNotBlank() && (old.kurta.isBlank() || old.kurta == Ticket.KURTA_NO_SIZE)) x.kurta else old.kurta,
                    tags = (old.tags + x.tags).distinct(),
                    tickets = tickets,
                )
                if (next != old) { all[at] = next.copy(updatedAt = t); updated++ }
            }
            val gone = remove - targets.filterNotNull().toSet()
            o.copy(guests = all.filter { it.id !in gone }, deleted = o.deleted + gone)
        }
        return Added(added, updated, seats, changed)
    }

    /** The ride for a train or bus: its number ("12779"), or a ride whose name says it. */
    fun rideFor(o: Occasion, ref: String): Event? {
        val r = ref.trim()
        if (r.isBlank()) return null
        val rides = Journeys.of(o)
        return rides.firstOrNull { it.journey?.number == r }
            ?: rides.firstOrNull { it.name.trim().equals(r, ignoreCase = true) }
            ?: rides.firstOrNull { Regex("""(?<!\d)${Regex.escape(r)}(?!\d)""").containsMatchIn(it.name) }
    }

    /** A ride for a train number that the plan does not have yet (stations can be added later). */
    fun newRide(occId: String, train: String): String =
        Journeys.save(occId, null, "", Journey(mode = Journey.TRAIN, number = train), name = train)

    /** Change one yatri. */
    fun update(occId: String, guestId: String, change: (Guest) -> Guest) = Repo.update(occId) { o ->
        val t = System.currentTimeMillis()
        o.copy(guests = o.guests.map { if (it.id == guestId) change(it).copy(updatedAt = t) else it })
    }

    /** Set (or with null, clear) a yatri's seat on a ride. */
    fun setTicket(occId: String, guestId: String, rideId: String, ticket: Ticket?) = update(occId, guestId) { g ->
        g.copy(tickets = g.tickets.filter { it.rideId != rideId } + listOfNotNull(ticket?.copy(rideId = rideId)))
    }

    /** Choose the leader of a coach on a ride (null clears it). */
    fun setLeader(occId: String, rideId: String, coach: String, guestId: String?) = Repo.update(occId) { o ->
        val t = System.currentTimeMillis()
        o.copy(events = o.events.map { e ->
            val j = e.journey
            if (e.id != rideId || j == null) e
            else e.copy(journey = j.copy(leaders = if (guestId == null) j.leaders - coach else j.leaders + (coach to guestId)), updatedAt = t)
        })
    }

    /** The order coaches come in on a chart: A1, A2, B1 … M1 … S1 … S10. */
    private val coachOrder = compareBy<String>({ "ABMHCESGD".indexOf(it.firstOrNull() ?: 'Z').let { i -> if (i < 0) 99 else i } }, { it.drop(1).toIntOrNull() ?: 0 })

    /** The groups shown on a ride's coach list. */
    class Group(val key: String, val coach: String, val status: String, val note: String, val people: List<Pair<Guest, Ticket>>)

    /** Everyone with a ticket for [rideId], coach by coach, then RAC, CNF, waiting, details to come, joining later, bus, not coming. */
    fun groups(o: Occasion, rideId: String): List<Group> {
        val all = o.guests.mapNotNull { g -> g.ticket(rideId)?.let { g to it } }
        val out = ArrayList<Group>()
        all.filter { it.second.seated }.groupBy { it.second.coach }.toSortedMap(coachOrder).forEach { (coach, list) ->
            out += Group("c-$coach", coach, Ticket.SEAT, "", list.sortedBy { it.second.berth.toIntOrNull() ?: 999 })
        }
        val num = { p: Pair<Guest, Ticket> -> p.second.note.filter { it.isDigit() }.toIntOrNull() ?: 999 }
        listOf(Ticket.RAC, Ticket.CNF, Ticket.WL, Ticket.NA).forEach { st ->
            val list = all.filter { it.second.status == st && !it.second.seated }
                .sortedWith(compareBy<Pair<Guest, Ticket>>({ num(it) }, { it.first.name }))
            if (list.isNotEmpty()) out += Group("s-$st", "", st, "", list)
        }
        all.filter { it.second.status == Ticket.OWN }.groupBy { it.second.note }.forEach { (note, list) ->
            out += Group("o-$note", "", Ticket.OWN, note, list.sortedBy { it.first.name })
        }
        listOf(Ticket.BUS, Ticket.NO).forEach { st ->
            val list = all.filter { it.second.status == st }.sortedBy { it.first.name }
            if (list.isNotEmpty()) out += Group("s-$st", "", st, "", list)
        }
        return out
    }
}
