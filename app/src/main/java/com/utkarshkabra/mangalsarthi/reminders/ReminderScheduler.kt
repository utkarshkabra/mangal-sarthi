package com.utkarshkabra.mangalsarthi.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Role
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Turns every duty into alarms on this phone:
 *  - duty with a time: one alarm 2 hours before (full details) and one 1 hour before (short), by default
 *  - duty with only a date: one alarm at 8 AM that day
 * A person gets alarms for duties assigned to their number. Organisers and collaborators also get
 * every duty's alarm if "Remind me for every duty" is on.
 */
object ReminderScheduler {
    const val ACTION = "com.utkarshkabra.mangalsarthi.REMIND"
    const val KIND_DAY = 0
    const val KIND_FIRST = 1
    const val KIND_SECOND = 2
    const val KIND_TEST = 9
    private const val MAX_ALARMS = 400
    private val DATE_ONLY_TIME: LocalTime = LocalTime.of(8, 0)

    data class Planned(
        val code: Int,
        val at: Long,
        val occId: String,
        val eventId: String,
        val dutyId: String,
        val day: String,
        val kind: Int,
        val minutesBefore: Int,
        val mine: Boolean,
    )

    fun plan(now: Long = System.currentTimeMillis()): List<Planned> {
        val profile = Prefs.profile.value
        val zone = ZoneId.systemDefault()
        val out = ArrayList<Planned>()
        for (o in Repo.occasions.value) {
            val me = o.personByPhone(profile.phone)
            val role = o.roleOf(profile.phone)
            val iCanEdit = role >= Role.COLLABORATOR || (o.organizerPhone.isBlank())
            for ((e, d) in o.allDuties()) {
                val mine = me != null && me.id in d.personIds
                if (!mine && !(iCanEdit && profile.remindAll)) continue
                val time = d.localTime() ?: if (d.endDate.isBlank()) e.localTime() else null
                for (day in d.days()) {
                    val dayStr = day.toString()
                    if (time != null) {
                        val start = LocalDateTime.of(day, time).atZone(zone).toInstant().toEpochMilli()
                        listOf(KIND_FIRST to o.remindFirstMin, KIND_SECOND to o.remindSecondMin).forEach { (kind, mins) ->
                            if (mins <= 0) return@forEach
                            val at = start - mins * 60_000L
                            if (at > now) out += Planned(code(o.id, d.id, dayStr, kind), at, o.id, e.id, d.id, dayStr, kind, mins, mine)
                        }
                    } else {
                        val at = LocalDateTime.of(day, DATE_ONLY_TIME).atZone(zone).toInstant().toEpochMilli()
                        if (at > now) out += Planned(code(o.id, d.id, dayStr, KIND_DAY), at, o.id, e.id, d.id, dayStr, KIND_DAY, 0, mine)
                    }
                }
            }
        }
        return out.sortedBy { it.at }.take(MAX_ALARMS)
    }

    private fun code(occ: String, duty: String, day: String, kind: Int): Int = "$occ|$duty|$day|$kind".hashCode()

    private fun intentFor(context: Context, code: Int): Intent =
        Intent(context, ReminderReceiver::class.java)
            .setAction(ACTION)
            .setData(Uri.parse("mangalsarthi-reminder://$code"))

    fun rescheduleAll(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        // Cancel what we set last time, then set the fresh list.
        for (c in Prefs.scheduledCodes) {
            val code = c.toIntOrNull() ?: continue
            val pi = PendingIntent.getBroadcast(
                context, code, intentFor(context, code),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pi != null) { am.cancel(pi); pi.cancel() }
        }
        val planned = plan()
        for (p in planned) {
            val intent = intentFor(context, p.code)
                .putExtra("occ", p.occId)
                .putExtra("event", p.eventId)
                .putExtra("duty", p.dutyId)
                .putExtra("day", p.day)
                .putExtra("kind", p.kind)
                .putExtra("mins", p.minutesBefore)
                .putExtra("mine", p.mine)
            val pi = PendingIntent.getBroadcast(
                context, p.code, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            setAlarm(am, p.at, pi)
        }
        Prefs.scheduledCodes = planned.map { it.code.toString() }.toSet()
    }

    private fun setAlarm(am: AlarmManager, at: Long, pi: PendingIntent) {
        try {
            if (canExact(am)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    fun canExact(am: AlarmManager): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()

    fun canExact(context: Context): Boolean =
        context.getSystemService(AlarmManager::class.java)?.let { canExact(it) } ?: false

    /** One-minute test so people can check their phone really delivers reminders. */
    fun scheduleTest(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val code = 777_001
        val intent = intentFor(context, code).putExtra("kind", KIND_TEST)
        val pi = PendingIntent.getBroadcast(context, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        setAlarm(am, System.currentTimeMillis() + 60_000L, pi)
    }
}
