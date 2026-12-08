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

    /** "101" reads as "कमरा 101"; a name like "हॉल 1" stays as it is. */
    fun isNumberLike(name: String): Boolean = name.trim().let { it.isNotEmpty() && it.length <= 6 && it.any(Char::isDigit) && it.none { c -> c == ' ' } }
}
