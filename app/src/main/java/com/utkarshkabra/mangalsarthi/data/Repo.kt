package com.utkarshkabra.mangalsarthi.data

import android.content.Context
import com.utkarshkabra.mangalsarthi.reminders.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import java.io.File

val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = false
    explicitNulls = false
}

/** Everything stays on the phone: one JSON file per occasion in the app's private folder. */
object Repo {
    private lateinit var appContext: Context
    private lateinit var dir: File
    private val _occasions = MutableStateFlow<List<Occasion>>(emptyList())
    val occasions: StateFlow<List<Occasion>> = _occasions.asStateFlow()

    fun init(context: Context) {
        appContext = context.applicationContext
        dir = File(appContext.filesDir, "occasions").apply { mkdirs() }
        Snapshots.init(appContext)
        _occasions.value = loadAll()
    }

    private fun loadAll(): List<Occasion> =
        (dir.listFiles { f -> f.name.endsWith(".json") } ?: emptyArray())
            .mapNotNull { f -> runCatching { AppJson.decodeFromString(Occasion.serializer(), f.readText()) }.getOrNull() }
            .map(Stays::sortRooms)
            .sortedByDescending { it.updatedAt }

    fun get(id: String): Occasion? = _occasions.value.firstOrNull { it.id == id }

    /** Saves an edit made on this phone: stamps the time and bumps the plan version, and sends it live if the plan is live. */
    fun saveEdit(o: Occasion) {
        val before = get(o.id)
        val t = System.currentTimeMillis()
        val now = stampChanges(before, o, t).copy(updatedAt = t, version = o.version + 1)
        write(now)
        Live.push(before, now)
        // Your own changes are already "seen" by you.
        Live.noteSeenLocally(o.id)
    }

    /**
     * Marks the duties whose details changed for their team (time, place, samagri, people, or their event
     * moved), so each person can be shown "your duty changed" until they tap "seen". Ticks don't count.
     */
    private fun stampChanges(before: Occasion?, now: Occasion, t: Long): Occasion {
        if (before == null) return now
        val oldEvents = before.events.associateBy { it.id }
        val oldDuties = before.events.flatMap { it.duties }.associateBy { it.id }
        fun core(d: Duty) = d.copy(updatedAt = 0, done = emptyList(), changedAt = 0, status = "")
        fun eventCore(e: Event) = listOf(e.name, e.date, e.time, e.venue, e.general.toString())
        return now.copy(events = now.events.map { e ->
            val moved = oldEvents[e.id]?.let { eventCore(it) != eventCore(e) } ?: false
            e.copy(duties = e.duties.map { d ->
                val old = oldDuties[d.id]
                if (old == null || moved || core(old) != core(d)) d.copy(changedAt = t) else d
            })
        })
    }

    /** Saves as given (used for imports and live updates too); rooms are kept in number order. */
    fun write(given: Occasion) {
        val o = Stays.sortRooms(given)
        Snapshots.beforeSave(get(o.id))
        val f = File(dir, "${o.id}.json")
        val tmp = File(dir, "${o.id}.json.tmp")
        tmp.writeText(AppJson.encodeToString(Occasion.serializer(), o))
        if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f) }
        _occasions.value = (listOf(o) + _occasions.value.filter { it.id != o.id }).sortedByDescending { it.updatedAt }
        ReminderScheduler.rescheduleAll(appContext)
    }

    /** Removes the aayojan from this phone only. Everyone else keeps their copy. */
    fun delete(id: String) {
        Live.leave(id)
        Snapshots.delete(id)
        File(dir, "$id.json").delete()
        _occasions.value = _occasions.value.filter { it.id != id }
        ReminderScheduler.rescheduleAll(appContext)
    }

    /** Small helpers so screens can edit one piece without repeating copy() chains. */
    fun update(id: String, change: (Occasion) -> Occasion) {
        val o = get(id) ?: return
        saveEdit(change(o))
    }

    fun upsertEvent(occId: String, e: Event) = update(occId) { o ->
        val ev = e.copy(updatedAt = System.currentTimeMillis())
        o.copy(events = if (o.events.any { it.id == e.id }) o.events.map { if (it.id == e.id) ev else it } else o.events + ev)
    }

    fun deleteEvent(occId: String, eventId: String) = update(occId) { o ->
        val e = o.events.firstOrNull { it.id == eventId }
        o.copy(
            events = o.events.filter { it.id != eventId },
            deleted = o.deleted + eventId + (e?.duties?.map { it.id } ?: emptyList()),
        )
    }

    fun upsertDuty(occId: String, eventId: String, d: Duty) = update(occId) { o ->
        val now = System.currentTimeMillis()
        val du = d.copy(updatedAt = now)
        o.copy(events = o.events.map { e ->
            if (e.id != eventId) e else {
                val list = if (e.duties.any { it.id == d.id }) e.duties.map { if (it.id == d.id) du else it } else e.duties + du
                e.copy(duties = list)
            }
        })
    }

    fun deleteDuty(occId: String, eventId: String, dutyId: String) = update(occId) { o ->
        o.copy(
            events = o.events.map { e -> if (e.id == eventId) e.copy(duties = e.duties.filter { it.id != dutyId }) else e },
            deleted = o.deleted + dutyId,
        )
    }

    fun upsertPeople(occId: String, people: List<Person>) = update(occId) { o ->
        val now = System.currentTimeMillis()
        var list = o.people
        for (p in people) {
            val stamped = p.copy(updatedAt = now)
            list = if (list.any { it.id == p.id }) list.map { if (it.id == p.id) stamped else it } else list + stamped
        }
        o.copy(people = list)
    }

    /**
     * Once for each occasion: people saved with only an English name get a Hindi one ("Ramesh Sharma" ->
     * "रमेश जी शर्मा"), and people with only a Hindi name get an English one for search. Only a phone that
     * can edit the plan does this, so the names reach everyone with the next plan it shares.
     * Returns how many names were written in Hindi.
     */
    fun addHindiNames(myPhone: String): Int {
        if (myPhone.isBlank()) return 0
        val hindiDone = Prefs.hindiNamesDone
        val englishDone = Prefs.englishNamesDone
        val nowHindi = hindiDone.toMutableSet()
        val nowEnglish = englishDone.toMutableSet()
        var count = 0
        for (o in _occasions.value) {
            if (!o.canEdit(myPhone)) continue
            val doHindi = o.id !in hindiDone
            val doEnglish = o.id !in englishDone
            if (!doHindi && !doEnglish) continue
            nowHindi += o.id
            nowEnglish += o.id
            val now = System.currentTimeMillis()
            var changed = false
            val people = o.people.map { p ->
                var q = p
                if (doHindi) HindiNames.fromEnglish(q.name)?.let { hindi ->
                    q = q.copy(name = hindi, nameEn = q.nameEn.ifBlank { p.name.trim() })
                    count++
                }
                if (doEnglish && q.nameEn.isBlank()) {
                    HindiNames.toEnglish(q.name).takeIf { it.isNotBlank() }?.let { q = q.copy(nameEn = it) }
                }
                if (q != p) { changed = true; q.copy(updatedAt = now) } else p
            }
            if (changed) saveEdit(o.copy(people = people))
        }
        if (nowHindi != hindiDone) Prefs.hindiNamesDone = nowHindi
        if (nowEnglish != englishDone) Prefs.englishNamesDone = nowEnglish
        return count
    }

    fun deletePerson(occId: String, personId: String) = update(occId) { o ->
        o.copy(
            people = o.people.filter { it.id != personId },
            events = o.events.map { e -> e.copy(duties = e.duties.map { d -> if (personId in d.personIds) d.copy(personIds = d.personIds - personId, updatedAt = System.currentTimeMillis()) else d }) },
            deleted = o.deleted + personId,
        )
    }

    fun upsertVendor(occId: String, v: Vendor) = update(occId) { o ->
        val vv = v.copy(updatedAt = System.currentTimeMillis())
        o.copy(vendors = if (o.vendors.any { it.id == v.id }) o.vendors.map { if (it.id == v.id) vv else it } else o.vendors + vv)
    }

    fun deleteVendor(occId: String, vendorId: String) = update(occId) { o ->
        o.copy(vendors = o.vendors.filter { it.id != vendorId }, deleted = o.deleted + vendorId)
    }
}
