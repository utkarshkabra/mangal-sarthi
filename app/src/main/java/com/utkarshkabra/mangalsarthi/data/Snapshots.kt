package com.utkarshkabra.mangalsarthi.data

import android.content.Context
import java.io.File
import java.time.LocalDate

/**
 * A copy of each plan as it was at the start of each day, kept on this phone for the last 7 days.
 * If someone deletes or spoils things (by mistake or on purpose), an organiser can bring back an earlier copy.
 */
object Snapshots {
    private const val KEEP = 7
    private lateinit var root: File

    fun init(context: Context) {
        root = File(context.applicationContext.filesDir, "snapshots").apply { mkdirs() }
    }

    private fun dir(occId: String) = File(root, occId)

    /** Called before a plan is saved: keeps the plan as it was before the first change of the day. */
    fun beforeSave(previous: Occasion?) {
        if (previous == null || !::root.isInitialized) return
        runCatching {
            val d = dir(previous.id).apply { mkdirs() }
            val today = File(d, "${LocalDate.now()}.json")
            if (today.exists()) return
            today.writeText(AppJson.encodeToString(Occasion.serializer(), previous))
            d.listFiles { f -> f.name.endsWith(".json") }?.sortedByDescending { it.name }?.drop(KEEP)?.forEach { it.delete() }
        }
    }

    /** Earlier copies, newest first: the day and the plan as it was when that day began. */
    fun list(occId: String): List<Pair<LocalDate, Occasion>> {
        if (!::root.isInitialized) return emptyList()
        return (dir(occId).listFiles { f -> f.name.endsWith(".json") } ?: emptyArray())
            .sortedByDescending { it.name }
            .mapNotNull { f ->
                val day = runCatching { LocalDate.parse(f.name.removeSuffix(".json")) }.getOrNull() ?: return@mapNotNull null
                val plan = runCatching { AppJson.decodeFromString(Occasion.serializer(), f.readText()) }.getOrNull() ?: return@mapNotNull null
                day to plan
            }
    }

    /** Puts an earlier copy back as the current plan. On a live plan the change goes to everyone. */
    fun restore(earlier: Occasion) {
        val current = Repo.get(earlier.id) ?: return
        val back = buildSet {
            earlier.events.forEach { e -> add(e.id); e.duties.forEach { add(it.id) } }
            earlier.people.forEach { add(it.id) }
            earlier.vendors.forEach { add(it.id) }
            earlier.stays.forEach { st -> add(st.id); st.rooms.forEach { add(it.id) } }
            earlier.guests.forEach { add(it.id) }
            earlier.groups.forEach { add(it.id) }
        }
        val now = System.currentTimeMillis()
        Repo.saveEdit(
            earlier.copy(
                version = current.version,
                ended = current.ended,
                deleted = current.deleted.filter { it !in back },
                // Fresh times, so this copy wins over the newer one wherever plans are merged.
                events = earlier.events.map { e -> e.copy(updatedAt = now, duties = e.duties.map { it.copy(updatedAt = now) }) },
                people = earlier.people.map { it.copy(updatedAt = now) },
                vendors = earlier.vendors.map { it.copy(updatedAt = now) },
                stays = earlier.stays.map { st -> st.copy(updatedAt = now, rooms = st.rooms.map { it.copy(updatedAt = now) }) },
                guests = earlier.guests.map { it.copy(updatedAt = now) },
                // A copy from before the app had groups must not take today's groups away.
                groups = earlier.groups.ifEmpty { current.groups }.map { it.copy(updatedAt = now) },
            ),
        )
    }

    fun delete(occId: String) {
        if (::root.isInitialized) dir(occId).deleteRecursively()
    }
}
