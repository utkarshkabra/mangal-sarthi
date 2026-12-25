package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Strings
import com.utkarshkabra.mangalsarthi.i18n.copyPlanHelp
import com.utkarshkabra.mangalsarthi.i18n.digestTitle
import com.utkarshkabra.mangalsarthi.i18n.greeting
import com.utkarshkabra.mangalsarthi.i18n.morningPart
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Ready-to-send WhatsApp texts. *stars* make text bold in WhatsApp. */
object Messages {

    fun invite(o: Occasion, s: Strings) = s.msgInvite(o.name, PlanLink.APK, PlanLink.forMessage(o, s.copyPlanHelp))

    fun update(o: Occasion, s: Strings) = s.msgUpdate(o.name, o.version, PlanLink.forMessage(o, s.copyPlanHelp))

    fun personInvite(o: Occasion, personName: String, s: Strings) =
        s.msgPersonInvite(personName, o.name, PlanLink.forMessage(o, s.copyPlanHelp))

    /** "श्री कैलाशजी काबरा" -> "कैलाशजी काबरा", to keep long team lists short. "सौ." stays. */
    fun shortName(name: String): String =
        name.trim().replace(Regex("""^(श्री\.?|श्रीमान|shri\.?|shree\.?|sh\.)\s*""", RegexOption.IGNORE_CASE), "").trim()

    private fun team(o: Occasion, d: Duty): String =
        d.personIds.mapNotNull { o.person(it)?.name }.joinToString(", ") { shortName(it) }

    /**
     * Bold in WhatsApp. WhatsApp shows no bold at all when a space sits just inside a star, so the text is trimmed,
     * and stars inside it would end the bold early, so they are dropped. Hidden marks some keyboards add at the ends are trimmed too.
     */
    private fun bold(text: String): String {
        val clean = text.replace("*", "").trim { it.isWhitespace() || it in "​‌‍‎‏⁠﻿" }
        return if (clean.isEmpty()) "" else "*$clean*"
    }

    /** Full duty details, used for the 2-hour reminder and "Share on WhatsApp". */
    fun duty(o: Occasion, e: Event, d: Duty, s: Strings, day: LocalDate? = null): String {
        val sb = StringBuilder()
        sb.append(bold(d.title)).append('\n')
        if (!e.general && e.name != d.title) sb.append("🎉 ").append(e.name).append('\n')
        val t = d.localTime() ?: e.localTime()
        val dateText = if (day != null) Fmt.date(day, s) else Fmt.dutyWhen(e, d, s)
        sb.append("🕐 ").append(dateText)
        if (day != null && t != null) sb.append(" · ").append(Fmt.time(t, s))
        sb.append('\n')
        val venue = d.venue.ifBlank { e.venue }
        if (venue.isNotBlank()) sb.append("📍 ").append(venue).append('\n')
        if (d.family.isNotBlank()) sb.append("🏠 ").append(d.family).append('\n')
        if (d.items.isNotEmpty()) sb.append("📋 ").append(bold(d.items.joinToString(", "))).append('\n')
        val tm = team(o, d)
        if (tm.isNotBlank()) sb.append("👥 ").append(tm).append('\n')
        if (d.notes.isNotBlank()) sb.append("📝 ").append(d.notes).append('\n')
        sb.append("— ").append(o.name)
        return sb.toString().trim()
    }

    /** The time a duty happens. Repeating duties use their own time only. */
    fun timeOf(e: Event, d: Duty): LocalTime? =
        d.localTime() ?: if (d.endDate.isBlank()) e.localTime() else null

    /** A day's duties for the day plan; सेवा पारी turns are left out (they have their own schedule). */
    fun dutiesOn(o: Occasion, day: LocalDate, beforeHour: Int?): List<Triple<Event, Duty, LocalTime?>> =
        o.workDuties()
            .filter { (_, d) -> day in d.days() }
            .map { (e, d) -> Triple(e, d, timeOf(e, d)) }
            .filter { (_, _, t) -> if (beforeHour == null) true else t != null && t.hour < beforeHour }
            .sortedWith(compareBy<Triple<Event, Duty, LocalTime?>>({ it.third ?: LocalTime.MAX }, { it.first.name }))

    fun dayLabel(day: LocalDate, s: Strings, morning: Boolean): String {
        val dm = day.format(DateTimeFormatter.ofPattern("dd/MM"))
        val today = LocalDate.now()
        val base = when (day) {
            today.plusDays(1) -> "${s.tomorrow} $dm"
            today -> "${s.today} $dm"
            else -> Fmt.date(day, s)
        }
        return if (morning) "$base ${s.morningPart}" else base
    }

    /**
     * One message for the whole team with every duty of a day in time order, like:
     *   🙏 जय श्री गणेश 🙏  /  *कल 20/11 सुबह की व्यवस्था*  /  🕐 सुबह 6:00 · चाय व्यवस्था (महेश भवन) ...
     * Duties of the same event at the same time are grouped under one heading.
     */
    fun dayPlan(o: Occasion, day: LocalDate, s: Strings, morningOnly: Boolean): String? {
        val list = dutiesOn(o, day, if (morningOnly) 12 else null)
        if (list.isEmpty()) return null
        val sb = StringBuilder()
        sb.append(s.greeting).append('\n')
        sb.append(bold(s.digestTitle(dayLabel(day, s, morningOnly)))).append('\n')
        sb.append(o.name).append('\n')

        val groups = list.groupBy { (e, _, t) -> e.id to t }
        for ((_, entries) in groups) {
            val (e, first, t) = entries.first()
            val timeText = t?.let { Fmt.time(it, s) }
            val single = entries.size == 1
            val heading = if (single) first.title else e.name
            val venue = (if (single) first.venue else "").ifBlank { e.venue }
            sb.append('\n')
            sb.append("🕐 ").append(bold(if (timeText != null) "$timeText · $heading" else heading))
            if (venue.isNotBlank()) sb.append(" (").append(venue).append(")")
            sb.append('\n')
            for ((_, d, _) in entries) {
                if (!single) {
                    sb.append("▪️ ").append(d.title)
                    if (d.family.isNotBlank()) sb.append(" · ").append(d.family)
                    sb.append('\n')
                } else if (d.family.isNotBlank()) {
                    sb.append("🏠 ").append(d.family).append('\n')
                }
                if (d.items.isNotEmpty()) sb.append("📋 ").append(bold(d.items.joinToString(", "))).append('\n')
                val tm = team(o, d)
                if (tm.isNotBlank()) sb.append("👥 ").append(tm).append('\n')
            }
        }
        sb.append('\n').append(s.nBeOnTime)
        return sb.toString().trim()
    }

    fun status(d: Duty, status: String, s: Strings) = s.msgStatus(status, d.title)
}
