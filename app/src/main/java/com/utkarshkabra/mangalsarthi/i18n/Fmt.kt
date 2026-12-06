package com.utkarshkabra.mangalsarthi.i18n

import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Occasion
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Dates and times the way people say them: "21 नवंबर, शनि" and "शाम 7:00". */
object Fmt {
    private fun locale(s: Strings): Locale = when (s.code) {
        "hi" -> Locale("hi", "IN")
        "mr" -> Locale("mr", "IN")
        else -> Locale("en", "IN")
    }

    fun date(d: LocalDate?, s: Strings): String {
        if (d == null) return ""
        val today = LocalDate.now()
        val base = d.format(DateTimeFormatter.ofPattern("d MMM, EEE", locale(s)))
        return when (d) {
            today -> "${s.today} · $base"
            today.plusDays(1) -> "${s.tomorrow} · $base"
            else -> base
        }
    }

    /** "बुधवार, 9 दिसंबर" */
    fun dayLong(d: LocalDate, s: Strings): String =
        d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale(s)))

    /** "बुध" / "Wed" */
    fun weekdayShort(d: LocalDate, s: Strings): String =
        d.format(DateTimeFormatter.ofPattern("EEE", locale(s)))

    fun dateShort(d: LocalDate?, s: Strings): String =
        d?.format(DateTimeFormatter.ofPattern("d MMM", locale(s))) ?: ""

    fun dateLong(d: LocalDate?, s: Strings): String =
        d?.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", locale(s))) ?: ""

    fun time(t: LocalTime?, s: Strings): String {
        if (t == null) return ""
        if (!s.useTimeWords) return t.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
        val h = t.hour
        val word = when (h) {
            in 4..11 -> s.morning
            in 12..15 -> s.afternoon
            in 16..19 -> s.evening
            else -> s.night
        }
        val h12 = if (h % 12 == 0) 12 else h % 12
        return "$word $h12:${"%02d".format(t.minute)}"
    }

    /** "21 Nov, Sat · शाम 7:00" or the daily range for repeating duties. */
    fun dutyWhen(e: Event, d: Duty, s: Strings): String {
        val t = d.localTime() ?: e.localTime()
        val timePart = if (t != null) " · " + time(t, s) else ""
        val start = d.startDate() ?: e.localDate()
        val end = d.endDateOrStart()
        return if (d.endDate.isNotBlank() && end != null && start != null && end.isAfter(start)) {
            s.everyDay(dateShort(start, s), dateShort(end, s)) + timePart
        } else date(start, s) + timePart
    }

    fun eventWhen(e: Event, s: Strings): String {
        val parts = listOfNotNull(
            e.localDate()?.let { date(it, s) },
            e.localTime()?.let { time(it, s) },
        )
        return parts.joinToString(" · ")
    }

    fun occasionRange(o: Occasion, s: Strings): String {
        val r = o.dateRange() ?: return ""
        return if (r.first == r.second) dateShort(r.first, s) else "${dateShort(r.first, s)} – ${dateShort(r.second, s)}"
    }

    fun teamNames(o: Occasion, d: Duty, max: Int = 50): String =
        d.personIds.mapNotNull { o.person(it)?.name }.take(max).joinToString(", ")
}
