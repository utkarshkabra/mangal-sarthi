package com.utkarshkabra.mangalsarthi.data

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Two sample plans to look around in: a wedding and a yatra, full of duties, rooms and seats. Every person,
 * number and hotel in them is invented. They are added only when someone asks for one, can be changed freely,
 * give no reminders, never call or message their invented numbers, and can't be made live.
 */
object Samples {
    /**
     * [parts]: the plan is in this many files (assets/samples), each holding some of its lists.
     * [lastDayIn]: the sample's last day is always this many days away, so it is about to happen.
     */
    enum class Kind(val id: String, val file: String, val parts: Int, val lastDayIn: Long) {
        WEDDING("547uyzkg", "wedding", 2, 6),
        YATRA("ykh9dpui", "yatra", 3, 8),
    }

    fun kindOf(o: Occasion): Kind? = if (o.sample) Kind.entries.firstOrNull { it.id == o.id } else null

    /** Adds the sample (or starts it afresh) with this phone's owner as its organiser. Null if it can't be read. */
    fun add(context: Context, kind: Kind): Occasion? {
        val plan = runCatching { read(context, kind) }.getOrNull() ?: return null
        val me = Prefs.profile.value
        val ready = prepare(plan, kind, me.name, me.phone, LocalDate.now(), System.currentTimeMillis())
        Repo.write(ready)
        return ready
    }

    private fun read(context: Context, kind: Kind): Occasion =
        (1..kind.parts).map { i ->
            val text = context.assets.open("samples/${kind.file}-$i.json").bufferedReader().use { it.readText() }
            AppJson.decodeFromString(Occasion.serializer(), text)
        }.reduce { a, b ->
            a.copy(
                events = a.events + b.events, people = a.people + b.people, vendors = a.vendors + b.vendors,
                stays = a.stays + b.stays, guests = a.guests + b.guests, groups = a.groups + b.groups,
            )
        }

    fun prepare(plan: Occasion, kind: Kind, myName: String, myPhone: String, today: LocalDate, now: Long): Occasion {
        val named = HindiNames.newPerson(myName, myPhone)
        return upTo(plan, today.plusDays(kind.lastDayIn)).copy(
            sample = true,
            organizerPhone = myPhone,
            organizerName = named.name,
            people = plan.people.map {
                if (it.role == Role.ORGANIZER) it.copy(name = named.name, nameEn = named.nameEn, phone = myPhone) else it
            },
            updatedAt = now,
        )
    }

    /** Samples whose last day has gone by move forward again, with whatever was changed in them. */
    fun refresh() {
        val today = LocalDate.now()
        for (o in Repo.occasions.value) {
            val kind = kindOf(o) ?: continue
            val last = o.dateRange()?.second ?: continue
            if (last.isBefore(today)) Repo.write(upTo(o, today.plusDays(kind.lastDayIn)))
        }
    }

    /** The same plan with every date moved so that its last day is [lastDay]. */
    private fun upTo(o: Occasion, lastDay: LocalDate): Occasion {
        val last = o.dateRange()?.second ?: return o
        val days = ChronoUnit.DAYS.between(last, lastDay)
        fun mv(d: String) = Dates.shift(d, days)
        return o.copy(
            events = o.events.map { e ->
                e.copy(
                    date = mv(e.date),
                    seva = e.seva?.let { it.copy(endDate = mv(it.endDate)) },
                    duties = e.duties.map { d -> d.copy(date = mv(d.date), endDate = mv(d.endDate)) },
                )
            },
            stays = o.stays.map { it.copy(fromDate = mv(it.fromDate), toDate = mv(it.toDate)) },
            guests = o.guests.map { it.copy(arrive = mv(it.arrive), leave = mv(it.leave)) },
        )
    }

    /** An invented number: it is in a sample and in none of this phone's own plans. It could be a real person's. */
    fun isInvented(phone: String): Boolean {
        if (!phone.startsWith("900000")) return false
        fun has(o: Occasion) = o.people.any { it.phone == phone } || o.guests.any { it.phone == phone } ||
            o.vendors.any { it.phone == phone } || o.stays.any { it.inchargePhone == phone }
        val (samples, own) = Repo.occasions.value.partition { it.sample }
        return samples.any(::has) && own.none(::has)
    }
}
