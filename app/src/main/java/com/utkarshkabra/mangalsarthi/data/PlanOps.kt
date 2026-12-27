package com.utkarshkabra.mangalsarthi.data

import java.time.temporal.ChronoUnit

/** Combining plans that arrive from WhatsApp, and copying an older occasion into a new one. */
object PlanOps {

    /**
     * Merges an incoming copy of the same occasion into the local one.
     * For every event, duty, person and vendor the newer edit wins; anything deleted on either side stays deleted.
     */
    fun merge(local: Occasion, incoming: Occasion): Occasion {
        val deleted = (local.deleted + incoming.deleted).toSet()
        val newerTop = if (incoming.updatedAt >= local.updatedAt) incoming else local

        val events = mergeById(local.events, incoming.events, deleted, { it.id }, { it.updatedAt }) { a, b ->
            val winner = if (b.updatedAt >= a.updatedAt) b else a
            winner.copy(duties = mergeById(a.duties, b.duties, deleted, { it.id }, { it.updatedAt }, null))
        }
        return newerTop.copy(
            events = events,
            people = mergeById(local.people, incoming.people, deleted, { it.id }, { it.updatedAt }, null),
            vendors = mergeById(local.vendors, incoming.vendors, deleted, { it.id }, { it.updatedAt }, null),
            // Places, rooms and guests: kept from both sides, so a plan from an older app never removes them.
            stays = mergeById(local.stays, incoming.stays, deleted, { it.id }, { it.updatedAt }) { a, b ->
                val winner = if (b.updatedAt >= a.updatedAt) b else a
                winner.copy(rooms = mergeById(a.rooms, b.rooms, deleted, { it.id }, { it.updatedAt }, null))
            },
            guests = mergeById(local.guests, incoming.guests, deleted, { it.id }, { it.updatedAt }, null),
            groups = mergeById(local.groups, incoming.groups, deleted, { it.id }, { it.updatedAt }, null),
            deleted = deleted.toList(),
            version = maxOf(local.version, incoming.version),
            updatedAt = maxOf(local.updatedAt, incoming.updatedAt),
        )
    }

    private fun <T> mergeById(
        a: List<T>, b: List<T>, deleted: Set<String>,
        id: (T) -> String, time: (T) -> Long,
        combine: ((T, T) -> T)?,
    ): List<T> {
        val bMap = b.associateBy(id)
        val out = ArrayList<T>()
        val seen = HashSet<String>()
        for (x in a) {
            val key = id(x)
            if (key in deleted) continue
            seen += key
            val y = bMap[key]
            out += when {
                y == null -> x
                combine != null -> combine(x, y)
                time(y) >= time(x) -> y
                else -> x
            }
        }
        for (y in b) if (id(y) !in seen && id(y) !in deleted) out += y
        return out
    }

    data class CopyOptions(
        val people: Boolean = true,
        val vendors: Boolean = true,
        val events: Boolean = true,
        val assignments: Boolean = true,
        /** Places and their rooms, without the guests. */
        val stays: Boolean = true,
    )

    /**
     * Makes a new occasion from an older one. All dates move by the gap between the old and new main day,
     * every id is new, and the person copying becomes the organiser.
     */
    fun copyFrom(
        source: Occasion,
        newName: String,
        oldMainDate: String,
        newMainDate: String,
        opts: CopyOptions,
        myName: String,
        myPhone: String,
        now: Long,
    ): Occasion {
        val oldD = Dates.parseDate(oldMainDate)
        val newD = Dates.parseDate(newMainDate)
        val shift = if (oldD != null && newD != null) ChronoUnit.DAYS.between(oldD, newD) else 0L

        val personIdMap = HashMap<String, String>()
        val people = if (opts.people) source.people.map { p ->
            val nid = Ids.new(); personIdMap[p.id] = nid
            p.copy(id = nid, role = if (p.role == Role.ORGANIZER) Role.COLLABORATOR else p.role, updatedAt = now)
        } else emptyList()

        val events = if (opts.events) source.events.map { e ->
            e.copy(
                id = Ids.new(),
                date = Dates.shift(e.date, shift),
                updatedAt = now,
                duties = e.duties.map { d ->
                    d.copy(
                        id = Ids.new(),
                        date = Dates.shift(d.date, shift),
                        endDate = Dates.shift(d.endDate, shift),
                        personIds = if (opts.assignments && opts.people) d.personIds.mapNotNull { personIdMap[it] } else emptyList(),
                        // A new yatra starts with nothing done.
                        status = "",
                        done = emptyList(),
                        updatedAt = now,
                    )
                },
            )
        } else emptyList()

        val vendors = if (opts.vendors) source.vendors.map { it.copy(id = Ids.new(), updatedAt = now) } else emptyList()

        val stays = if (opts.stays) source.stays.map { st ->
            st.copy(id = Ids.new(), updatedAt = now, rooms = st.rooms.map { it.copy(id = Ids.new(), updatedAt = now) })
        } else emptyList()

        return withOrganizer(
            Occasion(
                id = Ids.new(),
                name = newName,
                host = source.host,
                kind = source.kind,
                events = events,
                people = people,
                vendors = vendors,
                stays = stays,
                families = source.families,
                remindFirstMin = source.remindFirstMin,
                remindSecondMin = source.remindSecondMin,
                updatedAt = now,
            ),
            myName, myPhone, now,
        )
    }

    /** Sets the organiser and makes sure they are in the people list. */
    fun withOrganizer(o: Occasion, myName: String, myPhone: String, now: Long): Occasion {
        val existing = o.personByPhone(myPhone)
        val people = if (existing != null) {
            o.people.map { if (it.id == existing.id) it.copy(role = Role.ORGANIZER, updatedAt = now) else it }
        } else if (myPhone.isNotBlank()) {
            o.people + Person(Ids.new(), myName, phone = myPhone, role = Role.ORGANIZER, updatedAt = now)
        } else o.people
        return o.copy(organizerPhone = myPhone, organizerName = myName, people = people)
    }

    /** Main day of an occasion: the event with the most duties on the latest date, used as the anchor for copying. */
    fun guessMainDate(o: Occasion): String {
        val nonGeneral = o.events.filter { !it.general && it.localDate() != null }
        val best = nonGeneral.maxByOrNull { it.localDate()!!.toEpochDay() * 1000 + it.duties.size }
        return best?.date ?: o.dateRange()?.second?.let { Dates.fmt(it) } ?: ""
    }
}
