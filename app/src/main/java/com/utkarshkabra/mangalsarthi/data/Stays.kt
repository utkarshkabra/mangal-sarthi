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
            guests = o.guests.map { if (it.roomId in roomIds) it.copy(roomId = "", updatedAt = now()) else it },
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
            guests = o.guests.map { if (it.roomId == roomId) it.copy(roomId = "", updatedAt = now()) else it },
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

    /** Puts guests in a room (blank: back to the waiting list). */
    fun assign(occId: String, guestIds: Collection<String>, roomId: String) = Repo.update(occId) { o ->
        val t = now()
        o.copy(guests = o.guests.map { if (it.id in guestIds) it.copy(roomId = roomId, updatedAt = t) else it })
    }

    fun setArrived(occId: String, guestId: String, arrived: Boolean) = Repo.update(occId) { o ->
        o.copy(guests = o.guests.map { if (it.id == guestId) it.copy(arrived = arrived, updatedAt = now()) else it })
    }

    fun deleteGuest(occId: String, guestId: String) = Repo.update(occId) { o ->
        o.copy(guests = o.guests.filter { it.id != guestId }, deleted = o.deleted + guestId)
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

    /** Two guests change rooms with each other. */
    fun swap(occId: String, a: String, b: String) = Repo.update(occId) { o ->
        val ga = o.guests.firstOrNull { it.id == a } ?: return@update o
        val gb = o.guests.firstOrNull { it.id == b } ?: return@update o
        val t = now()
        o.copy(guests = o.guests.map {
            when (it.id) {
                a -> it.copy(roomId = gb.roomId, updatedAt = t)
                b -> it.copy(roomId = ga.roomId, updatedAt = t)
                else -> it
            }
        })
    }

    /** Puts each guest in the room given for them (guest id to room id). */
    fun assignMany(occId: String, rooms: Map<String, String>) = Repo.update(occId) { o ->
        val t = now()
        o.copy(guests = o.guests.map { g -> rooms[g.id]?.let { g.copy(roomId = it, updatedAt = t) } ?: g })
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
                    all = all.map {
                        if (it.id != existing.id) it else it.copy(
                            roomId = roomId.ifEmpty { it.roomId },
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

    private fun sameKey(g: Guest) = Triple(g.name.lowercase().filterNot { it.isWhitespace() || it in ".,-'" }, Phones.normalize(g.phone), g.roomId)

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
