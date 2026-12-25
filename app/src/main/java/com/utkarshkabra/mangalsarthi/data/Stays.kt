package com.utkarshkabra.mangalsarthi.data

/**
 * Changes to where guests stay: places, their rooms, and the guests in them.
 * Every change goes through [Repo.update], so it is saved, kept in the daily copy, and sent live like any edit.
 */
object Stays {
    private fun now() = System.currentTimeMillis()

    fun upsertStay(occId: String, st: Stay) = Repo.update(occId) { o ->
        val old = o.stay(st.id)
        val stamped = st.copy(rooms = old?.rooms ?: st.rooms, updatedAt = now())
        o.copy(stays = if (old != null) o.stays.map { if (it.id == st.id) stamped else it } else o.stays + stamped)
    }

    /** Removes a place and its rooms. Its guests go back to the waiting list; nobody is deleted. */
    fun deleteStay(occId: String, stayId: String) = Repo.update(occId) { o ->
        val st = o.stay(stayId) ?: return@update o
        val roomIds = st.rooms.map { it.id }.toSet()
        o.copy(
            stays = o.stays.filter { it.id != stayId },
            guests = withoutRooms(o.guests, roomIds),
            deleted = o.deleted + stayId + roomIds,
        )
    }

    fun upsertRoom(occId: String, stayId: String, r: Room) = Repo.update(occId) { o ->
        val t = now()
        o.copy(stays = o.stays.map { st ->
            if (st.id != stayId) st else {
                val room = r.copy(updatedAt = t)
                st.copy(rooms = if (st.rooms.any { it.id == r.id }) st.rooms.map { if (it.id == r.id) room else it } else st.rooms + room)
            }
        })
    }

    /** Adds rooms numbered [first] to [last] (101..110), each for [capacity] people. Existing names are skipped. */
    fun addRange(occId: String, stayId: String, first: Int, last: Int, capacity: Int, floor: String) = Repo.update(occId) { o ->
        val t = now()
        o.copy(stays = o.stays.map { st ->
            if (st.id != stayId) st else {
                val have = st.rooms.map { it.name.trim() }.toSet()
                val added = (first..last).map { it.toString() }.filter { it !in have }
                    .map { Room(Ids.new(), it, capacity = capacity, floor = floor, updatedAt = t) }
                st.copy(rooms = st.rooms + added)
            }
        })
    }

    /** Removes a room. Its guests go back to the waiting list. */
    fun deleteRoom(occId: String, stayId: String, roomId: String) = Repo.update(occId) { o ->
        o.copy(
            stays = o.stays.map { st -> if (st.id == stayId) st.copy(rooms = st.rooms.filter { it.id != roomId }) else st },
            guests = withoutRooms(o.guests, setOf(roomId)),
            deleted = o.deleted + roomId,
        )
    }

    fun upsertGuests(occId: String, list: List<Guest>) = Repo.update(occId) { o ->
        val t = now()
        var all = o.guests
        for (g in list) {
            val stamped = g.copy(updatedAt = t)
            all = if (all.any { it.id == g.id }) all.map { if (it.id == g.id) stamped else it } else all + stamped
        }
        o.copy(guests = all)
    }

    /** Takes removed rooms off every guest who had them. */
    private fun withoutRooms(guests: List<Guest>, roomIds: Set<String>): List<Guest> = guests.map { g ->
        if (g.roomIds().none { it in roomIds }) g else g.withRooms(g.roomIds().filter { it !in roomIds }).copy(updatedAt = now())
    }

    /**
     * The guest with room [roomId] at that room's stop: a room they had the same nights (or in the same city)
     * is given up, their rooms at other stops of the yatra stay. Blank: no room anywhere.
     */
    fun placed(o: Occasion, g: Guest, roomId: String): Guest {
        if (roomId.isBlank()) return g.withRooms(emptyList())
        val (st, _) = o.room(roomId) ?: return g
        val keep = o.roomsOf(g).filter { !it.first.clashesWith(st) }.map { it.second.id }
        val ids = (keep + roomId).sortedBy { id -> o.stops().flatten().indexOfFirst { stay -> stay.rooms.any { it.id == id } } }
        return g.withRooms(ids)
    }

    /** Puts guests in a room, at that room's stop only (blank: back to the waiting list everywhere). */
    fun assign(occId: String, guestIds: Collection<String>, roomId: String) = Repo.update(occId) { o ->
        val t = now()
        o.copy(guests = o.guests.map { if (it.id in guestIds) placed(o, it, roomId).copy(updatedAt = t) else it })
    }

    /** Takes a guest out of their room at the stop of place [stayId]; their rooms at other stops stay. */
    fun unassign(occId: String, guestId: String, stayId: String) = Repo.update(occId) { o ->
        val st = o.stay(stayId) ?: return@update o
        val t = now()
        o.copy(guests = o.guests.map { g ->
            if (g.id != guestId) g else g.withRooms(o.roomsOf(g).filter { !it.first.clashesWith(st) }.map { it.second.id }).copy(updatedAt = t)
        })
    }

    fun setArrived(occId: String, guestId: String, arrived: Boolean) = Repo.update(occId) { o ->
        o.copy(guests = o.guests.map { if (it.id == guestId) it.copy(arrived = arrived, updatedAt = now()) else it })
    }

    /** Removes a guest or yatri everywhere: rooms, seats and kurta go with them, and nobody stays their coach leader. */
    fun deleteGuest(occId: String, guestId: String) = Repo.update(occId) { o ->
        val t = now()
        o.copy(
            guests = o.guests.filter { it.id != guestId },
            events = o.events.map { e ->
                val j = e.journey
                if (j == null || guestId !in j.leaders.values) e
                else e.copy(journey = j.copy(leaders = j.leaders.filterValues { it != guestId }), updatedAt = t)
            },
            deleted = o.deleted + guestId,
        )
    }

    /** A guest from someone already in the People list (same name and number). */
    fun fromPerson(p: Person): Guest = Guest(Ids.new(), p.name, nameEn = p.nameEn, phone = p.phone)

    /** A guest from a phone contact: Hindi name to show, the English one kept for search. */
    fun fromContact(name: String, phone: String): Guest {
        val p = HindiNames.newPerson(name, phone)
        return Guest(Ids.new(), p.name, nameEn = p.nameEn, phone = phone)
    }

    /** Search in Hindi or English, any common spelling, or by number. */
    fun matches(g: Guest, query: String): Boolean =
        HindiNames.matches(Person(g.id, g.name, nameEn = g.nameEn, phone = g.phone), query)

    /** Two guests change rooms with each other at the stop of room [roomId] (where [b] is now). */
    fun swap(occId: String, a: String, b: String, roomId: String) = Repo.update(occId) { o ->
        val ga = o.guests.firstOrNull { it.id == a } ?: return@update o
        val gb = o.guests.firstOrNull { it.id == b } ?: return@update o
        val (st, _) = o.room(roomId) ?: return@update o
        val aRoom = o.roomAt(ga, st)?.second?.id
        val t = now()
        o.copy(guests = o.guests.map {
            when (it.id) {
                a -> placed(o, it, roomId).copy(updatedAt = t)
                b -> (if (aRoom != null) placed(o, it, aRoom)
                      else it.withRooms(o.roomsOf(it).filter { p -> !p.first.clashesWith(st) }.map { p -> p.second.id })).copy(updatedAt = t)
                else -> it
            }
        })
    }

    /** Puts each guest in the room given for them (guest id to room id), each at that room's stop. */
    fun assignMany(occId: String, rooms: Map<String, String>) = Repo.update(occId) { o ->
        val t = now()
        o.copy(guests = o.guests.map { g -> rooms[g.id]?.let { placed(o, g, it).copy(updatedAt = t) } ?: g })
    }

    /**
     * "Same rooms as the last stop": people who shared a room at [from] go into one room together at [to],
     * rooms in number order (a room that fits them exactly first). Only those still without a room at [to].
     * A group that fits in no single room is split over rooms with space. Returns guest id to room id.
     */
    fun sameRoomsPlan(o: Occasion, from: List<Stay>, to: List<Stay>): Map<String, String> {
        val target = to.firstOrNull() ?: return emptyMap()
        val free = LinkedHashMap<String, Int>()
        for (st in to) for (r in st.rooms.sortedWith(roomOrder)) free[r.id] = r.capacity - o.headcount(r.id)
        val out = LinkedHashMap<String, String>()
        for (st in from) for (r in st.rooms.sortedWith(roomOrder)) {
            val group = o.guestsIn(r.id).filter { o.roomAt(it, target) == null && it.id !in out }
            if (group.isEmpty()) continue
            val size = group.sumOf { it.count }
            val room = free.entries.firstOrNull { it.value == size }?.key ?: free.entries.firstOrNull { it.value >= size }?.key
            if (room != null) {
                group.forEach { out[it.id] = room }
                free[room] = free.getValue(room) - size
            } else for (g in group) {
                val one = free.entries.firstOrNull { it.value >= g.count }?.key ?: continue
                out[g.id] = one
                free[one] = free.getValue(one) - g.count
            }
        }
        return out
    }

    // ---------- Dates of a stop, from the trains and buses ----------

    /** A night (or more) between two rides: where the last ride ends, that day, and the day the next one leaves. */
    class RideGap(val place: String, val fromDate: String, val toDate: String)

    /** Every gap of at least one night between rides, in travel order. */
    fun rideGaps(o: Occasion): List<RideGap> {
        val rides = Journeys.of(o)
        val out = ArrayList<RideGap>()
        for ((a, b) in rides.zipWithNext()) {
            val last = a.journey?.stops?.lastOrNull() ?: continue
            val reach = a.localDate()?.plusDays(last.day.toLong()) ?: continue
            val leave = b.localDate() ?: continue
            if (leave.isAfter(reach)) out += RideGap(last.name.trim(), Dates.fmt(reach), Dates.fmt(leave))
        }
        return out
    }

    /** The gap for a city typed on a place: where a ride ends at a station of that name. */
    fun gapFor(o: Occasion, city: String): RideGap? {
        val c = city.lowercase().filter { it.isLetterOrDigit() }
        if (c.length < 3) return null
        return rideGaps(o).firstOrNull { gap ->
            val p = gap.place.lowercase().filter { it.isLetterOrDigit() }
            p.isNotEmpty() && (p.contains(c) || c.contains(p))
        }
    }

    /**
     * Rooms for guests without one, in the order given: each goes to the first room (in [stayIds], or any place)
     * with enough space left for them. Guests who fit nowhere are left out.
     */
    fun autoFill(o: Occasion, guestIds: List<String>, stayIds: Set<String>?): Map<String, String> {
        val free = LinkedHashMap<String, Int>()
        for (st in o.stays) {
            if (stayIds != null && st.id !in stayIds) continue
            for (r in st.rooms) free[r.id] = r.capacity - o.headcount(r.id)
        }
        val out = LinkedHashMap<String, String>()
        for (id in guestIds) {
            val g = o.guests.firstOrNull { it.id == id } ?: continue
            val room = free.entries.firstOrNull { it.value >= g.count }?.key ?: continue
            out[id] = room
            free[room] = free.getValue(room) - g.count
        }
        return out
    }

    /** Where an imported group of rows goes: an existing place, or a new one with this name. */
    class Target(val stayId: String?, val newName: String)

    /**
     * One row to import. [existingId] updates that guest instead of adding a new one.
     * [newId] is fixed when the list is checked, so saving the same list twice never adds anyone twice.
     */
    class ImportItem(val row: ListImport.Row, val target: Target, val existingId: String?, val newId: String = Ids.new())

    /**
     * Adds a checked guest list in one change: new places and rooms are made as needed (a new room fits
     * the people the list puts in it), guests go into their rooms, and rows without a room wait for one.
     * Returns how many guests were added or updated and how many rooms were made.
     */
    fun applyImport(occId: String, items: List<ImportItem>): Pair<Int, Int> {
        var guests = 0
        var newRooms = 0
        Repo.update(occId) { o ->
            val t = now()
            val stays = o.stays.toMutableList()
            val newStays = HashMap<String, String>()   // new place name to its id
            fun stayFor(target: Target): Int {
                target.stayId?.let { id -> stays.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { return it } }
                val key = target.newName.trim().lowercase()
                newStays[key]?.let { id -> stays.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { return it } }
                stays.indexOfFirst { it.name.trim().lowercase() == key }.takeIf { it >= 0 && key.isNotEmpty() }?.let { return it }
                val id = Ids.new()
                newStays[key] = id
                stays += Stay(id, target.newName.trim(), updatedAt = t)
                return stays.lastIndex
            }
            // How many people the list puts in each room, for the size of new rooms.
            val wanted = HashMap<Pair<String, String>, Int>()
            for (it in items) if (it.row.room.isNotBlank()) {
                val k = (it.target.stayId ?: ("new:" + it.target.newName.trim().lowercase())) to ListImport.roomKey(it.row.room)
                wanted[k] = (wanted[k] ?: 0) + it.row.count
            }
            val made = HashSet<String>()
            var all = o.guests
            for (item in items) {
                val r = item.row
                var roomId = ""
                if (r.room.isNotBlank()) {
                    val si = stayFor(item.target)
                    val st = stays[si]
                    val key = ListImport.roomKey(r.room)
                    val found = st.rooms.firstOrNull { ListImport.roomKey(it.name) == key }
                    roomId = if (found != null) found.id else {
                        val k = (item.target.stayId ?: ("new:" + item.target.newName.trim().lowercase())) to key
                        val room = Room(Ids.new(), r.room.trim(), capacity = (wanted[k] ?: r.count).coerceAtLeast(1), updatedAt = t)
                        stays[si] = st.copy(rooms = st.rooms + room, updatedAt = t)
                        made += room.id
                        room.id
                    }
                }
                val existing = (item.existingId ?: item.newId).let { id -> all.firstOrNull { it.id == id } }
                if (existing != null) {
                    val withStays = o.copy(stays = stays)
                    all = all.map {
                        if (it.id != existing.id) it else (if (roomId.isNotEmpty()) placed(withStays, it, roomId) else it).copy(
                            phone = r.phone.ifEmpty { it.phone },
                            count = r.count,
                            from = r.from.ifEmpty { it.from },
                            updatedAt = t,
                        )
                    }
                } else {
                    val p = HindiNames.newPerson(r.name, r.phone)
                    all = all + Guest(
                        item.newId, p.name, nameEn = p.nameEn, phone = r.phone, count = r.count, from = r.from,
                        arrive = r.arrive, leave = r.leave, roomId = roomId, updatedAt = t,
                    )
                }
                guests++
            }
            newRooms = made.size
            o.copy(stays = stays, guests = all)
        }
        return guests to newRooms
    }

    // ---------- The same guest entered more than once ----------

    private fun sameKey(g: Guest) = Triple(g.name.lowercase().filterNot { it.isWhitespace() || it in ".,-'" }, Phones.normalize(g.phone), g.roomIds().sorted().joinToString(","))

    /** Guests that look entered twice: same name, same mobile, same room. Each group is in list order, first one first. */
    fun duplicateGroups(o: Occasion): List<List<Guest>> =
        o.guests.groupBy(::sameKey).values.filter { it.size > 1 }

    /** Removes these guests (used to clear entries added twice). */
    fun deleteGuests(occId: String, ids: Set<String>) {
        if (ids.isEmpty()) return
        Repo.update(occId) { o -> o.copy(guests = o.guests.filter { it.id !in ids }, deleted = o.deleted + ids) }
    }

    /**
     * The room order every phone shows: by number, the way people count (102, 103 … 110 … 201, A2 before A10),
     * not in the order rooms were added or arrived from the live plan.
     */
    val roomOrder: Comparator<Room> = Comparator<Room> { a, b -> naturalCompare(a.name, b.name) }.thenBy { it.id }

    /** Puts every place's rooms in [roomOrder]; returns the same object when they already are. */
    fun sortRooms(o: Occasion): Occasion {
        val sorted = o.stays.all { st -> st.rooms.zipWithNext().all { (a, b) -> roomOrder.compare(a, b) <= 0 } }
        return if (sorted) o else o.copy(stays = o.stays.map { it.copy(rooms = it.rooms.sortedWith(roomOrder)) })
    }

    /** Compares names with numbers inside them by value: "9" < "10", "A2" < "A10". Case is ignored. */
    fun naturalCompare(x: String, y: String): Int {
        val a = x.trim().lowercase()
        val b = y.trim().lowercase()
        var i = 0
        var j = 0
        while (i < a.length && j < b.length) {
            if (a[i].isDigit() && b[j].isDigit()) {
                var ie = i
                while (ie < a.length && a[ie].isDigit()) ie++
                var je = j
                while (je < b.length && b[je].isDigit()) je++
                val na = a.substring(i, ie).trimStart('0')
                val nb = b.substring(j, je).trimStart('0')
                if (na.length != nb.length) return na.length - nb.length
                val c = na.compareTo(nb)
                if (c != 0) return c
                i = ie
                j = je
            } else {
                if (a[i] != b[j]) return a[i].compareTo(b[j])
                i++
                j++
            }
        }
        return (a.length - i) - (b.length - j)
    }

    /** "101" reads as "कमरा 101"; a name like "हॉल 1" stays as it is. */
    fun isNumberLike(name: String): Boolean = name.trim().let { it.isNotEmpty() && it.length <= 6 && it.any(Char::isDigit) && it.none { c -> c == ' ' } }
}
