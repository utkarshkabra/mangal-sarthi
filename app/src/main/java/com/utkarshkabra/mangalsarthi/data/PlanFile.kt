package com.utkarshkabra.mangalsarthi.data

import kotlinx.serialization.Serializable

/**
 * A whole plan in one file (a ".msplan" JSON file), made outside the app from lists and photos and opened on
 * the phone. The file is read on the phone only; nothing is sent anywhere.
 *
 * Adding a plan file only adds and fills in blanks. It never deletes anything and never overwrites what people
 * have already changed in the app, so the same file (or a newer version of it) can be added again safely.
 */
object PlanFile {

    /** A plan file opened from outside the app (tapped in WhatsApp or another app), waiting to be added. */
    val pending = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    /** True for the text of a plan file, so it is not mistaken for a shared plan link. */
    fun isPlanText(text: String): Boolean =
        text.trimStart('﻿', ' ', '\n', '\r', '\t').startsWith("{") && text.contains("\"mangalSarthiPlan\"")

    /** The plan's name written in the file, read without reading the whole file. */
    fun nameIn(text: String): String =
        Regex(""""name"\s*:\s*"([^"]*)"""").find(text)?.groupValues?.get(1).orEmpty()

    @Serializable
    class FRoom(
        val place: String = "", val floor: String = "", val side: String = "", val room: String = "",
        val bed: String = "", val capacity: Int = 0, val extra: Int = 0, val bath: String = "", val note: String = "",
    )

    @Serializable
    class FStop(val name: String = "", val arrive: String = "", val depart: String = "", val food: String = "")

    @Serializable
    class FRide(val name: String = "", val mode: String = "train", val date: String = "", val stops: List<FStop> = emptyList(), val number: String = "")

    @Serializable
    class FTask(
        val stage: String = "", val task: String = "", val remark: String = "", val incharge: String = "",
        val phone: String = "", val date: String = "", val time: String = "", val status: String = "",
    )

    @Serializable
    class FContact(val group: String = "", val role: String = "", val name: String = "", val phone: String = "")

    /** A seat: [ride] is the train number ("12779") or the ride's name. [status] as in [Ticket]. */
    @Serializable
    class FTicket(
        val ride: String = "", val coach: String = "", val berth: String = "", val type: String = "",
        val status: String = "", val note: String = "", val self: Boolean = false, val pnr: String = "",
    )

    @Serializable
    class FYatri(
        val name: String = "", val nameEn: String = "", val phone: String = "", val count: Int = 1, val from: String = "",
        val no: Int = 0, val gender: String = "", val age: Int = 0, val through: String = "",
        val kurta: String = "", val tags: List<String> = emptyList(), val tickets: List<FTicket> = emptyList(),
    )

    @Serializable
    class Doc(
        /** The file format's version; any plan file has it, so other JSON files are not mistaken for one. */
        val mangalSarthiPlan: Int = 0,
        val name: String = "",
        val kind: String = "",
        val rooms: List<FRoom> = emptyList(),
        val rides: List<FRide> = emptyList(),
        val work: List<FTask> = emptyList(),
        val contacts: List<FContact> = emptyList(),
        val yatris: List<FYatri> = emptyList(),
        /** The yatris' names, numbers and seats are the latest word: they replace what the app has. */
        val latest: Boolean = false,
        /** The yatri list is complete: yatris not on it may be removed (the person chooses). */
        val complete: Boolean = false,
    )

    /** What a plan file holds, ready to add: the same parts as an Excel pack, plus the yatris. */
    class Plan(
        val name: String, val kind: String, val pack: YatraPack.Pack, val yatris: List<Guest>,
        val latest: Boolean = false, val complete: Boolean = false,
    ) {
        val isEmpty: Boolean get() = pack.isEmpty && yatris.isEmpty()
    }

    /** True when the bytes look like a plan file rather than an Excel file (which is a zip and starts with "PK"). */
    fun looksLikePlan(head: ByteArray): Boolean {
        val text = String(head, Charsets.UTF_8).trimStart('﻿', ' ', '\n', '\r', '\t')
        return text.startsWith("{")
    }

    /** Reads a plan file. Null when it is not one. */
    fun read(text: String): Plan? {
        val doc = runCatching { AppJson.decodeFromString(Doc.serializer(), text.trimStart('﻿')) }.getOrNull() ?: return null
        if (doc.mangalSarthiPlan < 1) return null
        val skipped = ArrayList<String>()

        val rooms = doc.rooms.mapNotNull { r ->
            if (r.room.isBlank()) return@mapNotNull null
            if (r.capacity <= 0) { skipped += "${r.place} · ${r.room}"; return@mapNotNull null }
            YatraPack.RoomRow(r.place.trim(), r.floor, r.side, r.room.trim(), r.bed, r.capacity, r.extra, r.bath, r.note)
        }
        val rides = doc.rides.filter { it.name.isNotBlank() && it.stops.isNotEmpty() }.map { r ->
            val mode = if (r.mode.trim().lowercase().let { it.startsWith("b") || it.contains("बस") }) Journey.BUS else Journey.TRAIN
            val stops = r.stops.filter { it.name.isNotBlank() }.map {
                Stop(Ids.new(), it.name.trim(), arrive = Journeys.time(it.arrive), depart = Journeys.time(it.depart), food = it.food.trim())
            }
            YatraPack.Ride(r.name.trim().ifBlank { r.number }, mode, ListImport.date(r.date), Journeys.withDays(stops))
        }
        val work = doc.work.filter { it.task.isNotBlank() }.map {
            YatraPack.WorkRow(it.stage.trim(), it.task.trim(), it.remark, it.incharge, it.phone, ListImport.date(it.date), it.time, it.status)
        }
        val contacts = doc.contacts.filter { it.name.isNotBlank() || it.phone.isNotBlank() }.map {
            YatraPack.ContactRow(it.group, it.role, it.name.trim(), it.phone)
        }
        val yatris = doc.yatris.filter { it.name.isNotBlank() }.map { y ->
            val phone = ListImport.normalizePhone(y.phone)
            val p = HindiNames.newPerson(y.name, phone)
            val hanuman = y.name.contains("Hanuman", ignoreCase = true)
            Guest(
                Ids.new(), if (hanuman) "जय श्री हनुमान" else p.name,
                nameEn = y.nameEn.trim().ifBlank { p.nameEn },
                phone = phone,
                count = y.count.coerceIn(1, 50),
                from = y.from.trim(),
                no = y.no,
                gender = y.gender.trim().uppercase().take(1),
                age = y.age,
                through = y.through.trim(),
                kurta = y.kurta.trim(),
                tags = y.tags,
                // Each seat points at its ride by number or name until the rides are in the plan.
                tickets = y.tickets.filter { it.ride.isNotBlank() }.map {
                    Ticket(ChartImport.NEW_RIDE + it.ride.trim(), it.coach, it.berth, it.type, it.status, it.note, it.self, it.pnr)
                },
            )
        }
        return Plan(doc.name.trim(), doc.kind.trim(), YatraPack.Pack(rooms, rides, work, contacts, skipped), yatris, doc.latest, doc.complete)
    }

    private fun norm(s: String) = s.trim().lowercase().replace(Regex("""\s+"""), " ")
    private fun digits(s: String) = s.filter(Char::isDigit).takeLast(10)

    /** The same yatri: same name (Hindi or English), and the numbers don't disagree. */
    private fun same(a: Guest, b: Guest): Boolean {
        val namesA = setOf(norm(a.name), norm(a.nameEn)) - ""
        val namesB = setOf(norm(b.name), norm(b.nameEn)) - ""
        if (namesA.intersect(namesB).isEmpty()) return false
        return a.phone.isBlank() || b.phone.isBlank() || digits(a.phone) == digits(b.phone)
    }

    /**
     * Adds yatris who are not in the plan yet. For those already there, only empty fields (number, English name,
     * where from) are filled in; their room, count and anything else people changed stays as it is.
     * Returns how many were added.
     */
    fun addYatris(occId: String, list: List<Guest>): Int {
        var added = 0
        Repo.update(occId) { o ->
            val t = System.currentTimeMillis()
            val all = o.guests.toMutableList()
            // Each yatri already in the plan matches at most one line of the file, and lines of the file never
            // match each other, so two different people with the same name both come in.
            val before = o.guests.size
            val used = HashSet<Int>()
            for (g in list) {
                val i = (0 until before).firstOrNull { it !in used && same(all[it], g) }
                if (i == null) {
                    all += g.copy(updatedAt = t)
                    added++
                } else {
                    used += i
                    val old = all[i]
                    val filled = old.copy(
                        phone = old.phone.ifBlank { g.phone },
                        nameEn = old.nameEn.ifBlank { g.nameEn },
                        from = old.from.ifBlank { g.from },
                    )
                    if (filled != old) all[i] = filled.copy(updatedAt = t)
                }
            }
            o.copy(guests = all)
        }
        return added
    }

    /** A new, empty plan for a plan file opened from the "new plan" screen. */
    fun newOccasion(plan: Plan, fallbackName: String, myName: String, myPhone: String): Occasion {
        val now = System.currentTimeMillis()
        val o = Occasion(Ids.new(), plan.name.ifBlank { fallbackName }, kind = plan.kind, updatedAt = now)
        return PlanOps.withOrganizer(o, myName, myPhone, now)
    }
}
