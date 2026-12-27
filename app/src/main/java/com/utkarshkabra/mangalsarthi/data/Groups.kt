package com.utkarshkabra.mangalsarthi.data

/**
 * Groups of yatris. Two kinds are shown apart everywhere: groups the organisers make in the app
 * ([YatriGroup]), and "किसके द्वारा", the yatris one person referred ([Guest.through]), which comes from the lists.
 */
object Groups {
    /** Some yatris that go together. [key] is how a screen is opened for them. */
    class Set(val key: String, val name: String, val guests: List<Guest>, val group: YatriGroup? = null) {
        val ids: kotlin.collections.Set<String> = guests.map { it.id }.toSet()
    }

    private fun byNumber(list: List<Guest>) = list.sortedWith(compareBy({ if (it.no > 0) it.no else Int.MAX_VALUE }, { it.nameEn.ifBlank { it.name } }))

    /** The groups made in the app. */
    fun own(o: Occasion): List<Set> = o.groups.sortedBy { it.name }.map { t -> Set("g:" + t.id, t.name, members(o, t), t) }

    /** The yatris each person referred. */
    fun referred(o: Occasion): List<Set> =
        o.guests.filter { it.through.isNotBlank() }.groupBy { it.through.trim() }.toSortedMap().map { (name, list) -> Set("t:$name", name, byNumber(list)) }

    fun members(o: Occasion, t: YatriGroup): List<Guest> {
        val ids = t.members.toSet()
        return byNumber(o.guests.filter { it.id in ids })
    }

    /** The groups a yatri is in. */
    fun of(o: Occasion, g: Guest): List<YatriGroup> = o.groups.filter { g.id in it.members }.sortedBy { it.name }

    /** "y:<id>,<id>": some yatris chosen by hand. */
    fun keyFor(guestIds: Collection<String>): String = "y:" + guestIds.joinToString(",")

    fun find(o: Occasion, key: String): Set? = when {
        key.startsWith("g:") -> own(o).firstOrNull { it.key == key }
        key.startsWith("t:") -> referred(o).firstOrNull { it.key == key }
        key.startsWith("y:") -> key.drop(2).split(",").toSet().let { ids -> byNumber(o.guests.filter { it.id in ids }) }
            .takeIf { it.isNotEmpty() }?.let { list -> Set(key, list.singleOrNull()?.name.orEmpty(), list) }
        else -> null
    }

    /** Adds a group, or changes the name and members of one. */
    fun save(occId: String, id: String?, name: String, members: List<String>) = Repo.update(occId) { o ->
        val t = System.currentTimeMillis()
        val old = o.groups.firstOrNull { it.id == id }
        if (old == null) o.copy(groups = o.groups + YatriGroup(id ?: Ids.new(), name.trim(), members.distinct(), t))
        else o.copy(groups = o.groups.map { if (it.id == id) it.copy(name = name.trim(), members = members.distinct(), updatedAt = t) else it })
    }

    fun add(occId: String, id: String, guestIds: Collection<String>) = change(occId, id) { (it + guestIds).distinct() }

    fun remove(occId: String, id: String, guestId: String) = change(occId, id) { it - guestId }

    private fun change(occId: String, id: String, f: (List<String>) -> List<String>) = Repo.update(occId) { o ->
        val t = System.currentTimeMillis()
        o.copy(groups = o.groups.map { if (it.id == id) it.copy(members = f(it.members), updatedAt = t) else it })
    }

    /** Removes the group only; its yatris stay on the yatra. */
    fun delete(occId: String, id: String) = Repo.update(occId) { o -> o.copy(groups = o.groups.filter { it.id != id }, deleted = o.deleted + id) }
}
