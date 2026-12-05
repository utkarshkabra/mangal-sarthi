package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Strings
import java.time.LocalDate

/** Ready-to-send WhatsApp texts. *stars* make text bold in WhatsApp. */
object Messages {

    fun invite(o: Occasion, s: Strings) = s.msgInvite(o.name, PlanLink.APK, PlanLink.link(o))

    fun update(o: Occasion, s: Strings) = s.msgUpdate(o.name, o.version, PlanLink.link(o))

    fun personInvite(o: Occasion, personName: String, s: Strings) = s.msgPersonInvite(personName, o.name, PlanLink.link(o))

    /** Full duty details, used for the 2-hour reminder and "Share on WhatsApp". */
    fun duty(o: Occasion, e: Event, d: Duty, s: Strings, day: LocalDate? = null, heading: String? = null): String {
        val sb = StringBuilder()
        if (heading != null) sb.append(heading).append('\n')
        sb.append("*").append(d.title).append("*\n")
        if (!e.general) sb.append("🎉 ").append(s.labelEvent).append(": ").append(e.name).append('\n')
        val t = d.localTime() ?: e.localTime()
        val dateText = if (day != null) Fmt.date(day, s) else Fmt.dutyWhen(e, d, s)
        sb.append("🕐 ").append(dateText)
        if (day != null && t != null) sb.append(" · ").append(Fmt.time(t, s))
        sb.append('\n')
        val venue = d.venue.ifBlank { e.venue }
        if (venue.isNotBlank()) sb.append("📍 ").append(s.labelVenue).append(": ").append(venue).append('\n')
        if (d.family.isNotBlank()) sb.append("🏠 ").append(d.family).append('\n')
        if (d.items.isNotEmpty()) {
            sb.append("\n🧾 *").append(s.labelItems).append("*\n")
            d.items.forEach { sb.append("• ").append(it).append('\n') }
        }
        val team = d.personIds.mapNotNull { o.person(it) }
        if (team.isNotEmpty()) {
            sb.append("\n👥 *").append(s.labelTeam).append("*\n")
            team.forEach { sb.append("• ").append(it.name).append('\n') }
        }
        if (d.notes.isNotBlank()) sb.append("\n📝 ").append(d.notes).append('\n')
        sb.append("\n— ").append(o.name)
        return sb.toString().trim()
    }

    fun status(d: Duty, status: String, s: Strings) = s.msgStatus(status, d.title)
}
