package com.utkarshkabra.mangalsarthi.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * सेवा पारी: a seva kept going in turns (अखंड रामायण पाठ, bhajan). The seva is an event with [Event.seva];
 * each turn is one of its duties, with a start ([Duty.date] [Duty.time]) and an end ([Duty.endTime]).
 * Being duties, turns get reminders, "my duty", live sharing and the per-person PDF like any other duty.
 */
object Sevas {
    private fun now() = System.currentTimeMillis()

    /** Most turns one seva may have, so a mistyped end date cannot make thousands. */
    const val MAX_TURNS = 400

    class Turn(val start: LocalDateTime, val end: LocalDateTime)

    /** Turns of [minutes] from [start] to [end]; the last one stops at [end]. */
    fun turns(start: LocalDateTime, end: LocalDateTime, minutes: Int): List<Turn> {
        if (!end.isAfter(start) || minutes <= 0) return emptyList()
        val out = ArrayList<Turn>()
        var t = start
        while (t.isBefore(end) && out.size < MAX_TURNS) {
            val e = t.plusMinutes(minutes.toLong()).let { if (it.isAfter(end)) end else it }
            out += Turn(t, e)
            t = e
        }
        return out
    }

    fun start(e: Event): LocalDateTime? {
        val d = e.localDate() ?: return null
        return LocalDateTime.of(d, e.localTime() ?: LocalTime.MIDNIGHT)
    }

    fun end(e: Event): LocalDateTime? {
        val sv = e.seva ?: return null
        val d = Dates.parseDate(sv.endDate) ?: return null
        return LocalDateTime.of(d, Dates.parseTime(sv.endTime) ?: LocalTime.MIDNIGHT)
    }

    /** When a turn starts. */
    fun turnStart(d: Duty): LocalDateTime? {
        val day = d.startDate() ?: return null
        return LocalDateTime.of(day, d.localTime() ?: return null)
    }

    /** When a turn ends: its end time, the next day if that is not after the start. */
    fun turnEnd(e: Event, d: Duty): LocalDateTime? {
        val s = turnStart(d) ?: return null
        val t = Dates.parseTime(d.endTime) ?: return s.plusMinutes((e.seva?.turnMin ?: 60).toLong())
        val same = LocalDateTime.of(s.toLocalDate(), t)
        return if (same.isAfter(s)) same else same.plusDays(1)
    }

    /** A seva's turns in time order. */
    fun turnsOf(e: Event): List<Duty> = e.duties.sortedWith(compareBy({ turnStart(it) ?: LocalDateTime.MAX }, { it.id }))

    private fun turnDuty(name: String, place: String, t: Turn, id: String = Ids.new(), people: List<String> = emptyList(), stamp: Long): Duty =
        Duty(
            id, name,
            date = Dates.fmt(t.start.toLocalDate()),
            time = Dates.fmt(t.start.toLocalTime()),
            endTime = Dates.fmt(t.end.toLocalTime()),
            venue = place,
            personIds = people,
            updatedAt = stamp,
        )

    /**
     * Adds a seva or changes its name, place, times, turn length or people per turn. Changing the times
     * makes the turns again: people stay in the new turn that starts at the same time (or the one their old
     * turn's start falls in), so nobody is lost. Returns the seva's event id.
     */
    fun save(
        occId: String, eventId: String?, name: String, place: String,
        start: LocalDateTime, end: LocalDateTime, turnMin: Int, need: Int, notes: String,
    ): String {
        val id = eventId ?: Ids.new()
        Repo.update(occId) { o ->
            val t = now()
            val old = o.events.firstOrNull { it.id == id }
            val seva = Seva(turnMin, need.coerceAtLeast(1), Dates.fmt(end.toLocalDate()), Dates.fmt(end.toLocalTime()))
            val fresh = turns(start, end, turnMin)
            val oldTurns = old?.let { turnsOf(it) }.orEmpty()
            val unchanged = old != null && old.seva?.turnMin == turnMin && Sevas.start(old) == start && Sevas.end(old) == end
            val duties: List<Duty>
            val removed = ArrayList<String>()
            if (unchanged) {
                // Same times: only the name or place may have changed.
                duties = oldTurns.map { d -> if (d.title == name && d.venue == place) d else d.copy(title = name, venue = place, updatedAt = t) }
            } else {
                val used = HashSet<String>()
                val made = fresh.map { turn ->
                    val same = oldTurns.firstOrNull { it.id !in used && turnStart(it) == turn.start }
                    if (same != null) {
                        used += same.id
                        turnDuty(name, place, turn, same.id, same.personIds, t).copy(notes = same.notes, status = same.status)
                    } else turnDuty(name, place, turn, stamp = t)
                }.toMutableList()
                // People of turns that no longer exist go into the new turn their old start falls in.
                for (d in oldTurns) {
                    if (d.id in used) continue
                    removed += d.id
                    if (d.personIds.isEmpty()) continue
                    val at = turnStart(d) ?: continue
                    val i = fresh.indexOfFirst { !at.isBefore(it.start) && at.isBefore(it.end) }
                    if (i >= 0) made[i] = made[i].copy(personIds = (made[i].personIds + d.personIds).distinct())
                }
                duties = made
            }
            val ev = (old ?: Event(id, name)).copy(
                name = name,
                date = Dates.fmt(start.toLocalDate()),
                time = Dates.fmt(start.toLocalTime()),
                venue = place,
                notes = notes,
                seva = seva,
                duties = duties,
                updatedAt = t,
            )
            o.copy(
                events = if (old != null) o.events.map { if (it.id == id) ev else it } else o.events + ev,
                deleted = o.deleted + removed,
            )
        }
        return id
    }

    /** Who sits in one turn. */
    fun setPeople(occId: String, eventId: String, dutyId: String, personIds: List<String>) = Repo.update(occId) { o ->
        val t = now()
        o.copy(events = o.events.map { e ->
            if (e.id != eventId) e else e.copy(duties = e.duties.map { if (it.id == dutyId) it.copy(personIds = personIds.distinct(), updatedAt = t) else it })
        })
    }

    /** Takes one person out of a duty or turn (to settle a clash). */
    fun removeFrom(occId: String, eventId: String, dutyId: String, personId: String) = Repo.update(occId) { o ->
        val t = now()
        o.copy(events = o.events.map { e ->
            if (e.id != eventId) e else e.copy(duties = e.duties.map { if (it.id == dutyId) it.copy(personIds = it.personIds - personId, updatedAt = t) else it })
        })
    }

    /** Changes one turn's times. */
    fun setTurnTime(occId: String, eventId: String, dutyId: String, start: LocalDateTime, end: LocalDateTime) = Repo.update(occId) { o ->
        val t = now()
        o.copy(events = o.events.map { e ->
            if (e.id != eventId) e else e.copy(duties = e.duties.map {
                if (it.id != dutyId) it
                else it.copy(date = Dates.fmt(start.toLocalDate()), time = Dates.fmt(start.toLocalTime()), endTime = Dates.fmt(end.toLocalTime()), updatedAt = t)
            })
        })
    }

    /** Adds one more turn right after the last one, as long as one turn. */
    fun addTurn(occId: String, eventId: String) = Repo.update(occId) { o ->
        val t = now()
        o.copy(events = o.events.map { e ->
            if (e.id != eventId) e else {
                val last = turnsOf(e).lastOrNull()
                val from = last?.let { turnEnd(e, it) } ?: start(e) ?: return@map e
                val turn = Turn(from, from.plusMinutes((e.seva?.turnMin ?: 120).toLong()))
                e.copy(duties = e.duties + turnDuty(e.name, e.venue, turn, stamp = t))
            }
        })
    }

    fun deleteTurn(occId: String, eventId: String, dutyId: String) = Repo.deleteDuty(occId, eventId, dutyId)

    /** Stops asking for a सेवा पारी on this yatra (or asks again). */
    fun setNotNeeded(occId: String, notNeeded: Boolean) = Repo.update(occId) { o -> o.copy(noSeva = notNeeded) }

    // ---------- Clashes ----------

    /** A duty or turn someone has at a time that overlaps another. */
    class Busy(val event: Event, val duty: Duty, val start: LocalDateTime, val end: LocalDateTime)

    /** How long a regular duty with a time is counted as busy. */
    private const val DUTY_MINUTES = 60L

    /**
     * Everything a person is given with a time: सेवा पारी turns (start to end) and regular duties with a
     * time (an hour from their time, every day they repeat).
     */
    fun busyTimes(o: Occasion, personId: String): List<Busy> {
        val out = ArrayList<Busy>()
        for ((e, d) in o.allDuties()) {
            if (personId in d.personIds) for ((s, en) in times(e, d)) out += Busy(e, d, s, en)
        }
        return out
    }

    /** When a turn or a duty with a time keeps people busy; empty when it has no time. */
    fun times(e: Event, d: Duty): List<Pair<LocalDateTime, LocalDateTime>> {
        if (e.seva != null) {
            val s = turnStart(d) ?: return emptyList()
            return listOf(s to (turnEnd(e, d) ?: return emptyList()))
        }
        val time = d.localTime() ?: (if (d.endDate.isBlank()) e.localTime() else null) ?: return emptyList()
        return d.days().ifEmpty { listOfNotNull(e.localDate()) }.map { day -> LocalDateTime.of(day, time).let { it to it.plusMinutes(DUTY_MINUTES) } }
    }

    /** What else this person has during [start]–[end], other than the duty [exceptDutyId]. */
    fun clashes(o: Occasion, personId: String, start: LocalDateTime, end: LocalDateTime, exceptDutyId: String): List<Busy> =
        busyTimes(o, personId).filter { it.duty.id != exceptDutyId && it.start.isBefore(end) && start.isBefore(it.end) }

    /** Every turn of this seva with somebody in it who is also busy elsewhere then: turn id to the clashing people. */
    fun clashesIn(o: Occasion, e: Event): Map<String, List<String>> {
        val out = LinkedHashMap<String, List<String>>()
        for (d in e.duties) {
            val s = turnStart(d) ?: continue
            val en = turnEnd(e, d) ?: continue
            val who = d.personIds.filter { clashes(o, it, s, en, d.id).isNotEmpty() }
            if (who.isNotEmpty()) out[d.id] = who
        }
        return out
    }

    // ---------- Spreading people over the turns ----------

    /**
     * "बाँट दें": fills turns that still need people from [pool], in time order. Each place goes to whoever
     * has the fewest turns so far and the longest rest since their last one, never to someone who is busy
     * then (another turn, another seva or a timed duty). Returns turn id to the full list of people for it.
     */
    fun spread(o: Occasion, e: Event, pool: List<String>): Map<String, List<String>> {
        val need = e.seva?.need ?: 1
        val busy = pool.associateWith { busyTimes(o, it).map { b -> b.start to b.end }.toMutableList() }
        val count = pool.associateWith { p -> e.duties.count { p in it.personIds } }.toMutableMap()
        val lastEnd = HashMap<String, LocalDateTime>()
        val out = LinkedHashMap<String, List<String>>()
        for (d in turnsOf(e)) {
            val s = turnStart(d) ?: continue
            val en = turnEnd(e, d) ?: continue
            val people = d.personIds.toMutableList()
            people.forEach { p -> if (lastEnd[p]?.isAfter(en) != true) lastEnd[p] = en }
            if (people.size >= need) continue
            val free = pool.filter { p -> p !in people && busy.getValue(p).none { (a, b) -> a.isBefore(en) && s.isBefore(b) } }
                .sortedWith(compareBy({ count[it] ?: 0 }, { lastEnd[it] ?: LocalDateTime.MIN }))
            val add = free.take(need - people.size)
            if (add.isEmpty()) continue
            for (p in add) {
                people += p
                busy.getValue(p).add(s to en)
                count[p] = (count[p] ?: 0) + 1
                lastEnd[p] = en
            }
            out[d.id] = people
        }
        return out
    }

    fun applySpread(occId: String, eventId: String, plan: Map<String, List<String>>) = Repo.update(occId) { o ->
        val t = now()
        o.copy(events = o.events.map { e ->
            if (e.id != eventId) e else e.copy(duties = e.duties.map { d -> plan[d.id]?.let { d.copy(personIds = it, updatedAt = t) } ?: d })
        })
    }

    // ---------- Yatris as people ----------

    /** The People list entry for a yatri, if there is one (see [Links]: a shared family mobile is not enough). */
    fun personFor(o: Occasion, g: Guest): Person? = Links.of(o).person(g)

    /** Adds yatris to the People list where they are not in it yet; returns guest id to person id for all of them. */
    fun peopleFor(occId: String, o: Occasion, guests: List<Guest>): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        val fresh = ArrayList<Person>()
        for (g in guests) {
            val p = personFor(o, g) ?: Person(Ids.new(), g.name, nameEn = g.nameEn, phone = g.phone).also { fresh += it }
            out[g.id] = p.id
        }
        if (fresh.isNotEmpty()) Repo.upsertPeople(occId, fresh)
        return out
    }

    /** The yatri for a person, if they are on the yatra. */
    fun guestFor(o: Occasion, p: Person): Guest? = Links.of(o).guest(p)

    /**
     * People chosen in a list ("g:<yatri id>" or a person's id) as person ids. Yatris who are not in the People
     * list yet are added to it, because turns and duties hold people.
     */
    fun resolve(occId: String, keys: List<String>): List<String> {
        val o = Repo.get(occId) ?: return keys.filter { !it.startsWith("g:") }
        val guests = keys.filter { it.startsWith("g:") }.mapNotNull { k -> o.guests.firstOrNull { it.id == k.drop(2) } }
        val ids = if (guests.isEmpty()) emptyMap() else peopleFor(occId, o, guests)
        return keys.mapNotNull { k -> if (k.startsWith("g:")) ids[k.drop(2)] else k }.distinct()
    }

    /**
     * Adds people to turns and duties, on top of whoever is there. From a turn ([fromDutyId]): [keepHere] also
     * saves them there, otherwise they move out of it.
     */
    fun addTo(occId: String, personIds: List<String>, dutyIds: Set<String>, fromDutyId: String? = null, keepHere: Boolean = true) = Repo.update(occId) { o ->
        val t = now()
        o.copy(events = o.events.map { e ->
            if (e.duties.none { it.id in dutyIds || it.id == fromDutyId }) e
            else e.copy(duties = e.duties.map { d ->
                when (d.id) {
                    fromDutyId -> d.copy(personIds = if (keepHere) personIds else emptyList(), updatedAt = t)
                    in dutyIds -> d.copy(personIds = (d.personIds + personIds).distinct(), updatedAt = t)
                    else -> d
                }
            })
        })
    }

    /** The turn going on at [at] and the one after it, for the आज row. */
    fun nowAndNext(e: Event, at: LocalDateTime): Pair<Duty?, Duty?> {
        val list = turnsOf(e)
        val nowTurn = list.firstOrNull { d -> val s = turnStart(d); val en = turnEnd(e, d); s != null && en != null && !at.isBefore(s) && at.isBefore(en) }
        val next = list.firstOrNull { d -> turnStart(d)?.isAfter(at) == true }
        return nowTurn to next
    }

    /** Turns with fewer people than the seva needs. */
    fun short(e: Event): List<Duty> = e.duties.filter { it.personIds.size < (e.seva?.need ?: 1) }

    /** The days a seva's turns are on, in order. */
    fun days(e: Event): List<LocalDate> = e.duties.mapNotNull { turnStart(it)?.toLocalDate() }.distinct().sorted()
}
