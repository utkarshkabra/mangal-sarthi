package com.utkarshkabra.mangalsarthi.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.utkarshkabra.mangalsarthi.MainActivity
import com.utkarshkabra.mangalsarthi.R
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Langs
import com.utkarshkabra.mangalsarthi.i18n.Strings
import com.utkarshkabra.mangalsarthi.i18n.chgChannel
import com.utkarshkabra.mangalsarthi.i18n.chgChannelDesc
import com.utkarshkabra.mangalsarthi.i18n.chgNew
import com.utkarshkabra.mangalsarthi.i18n.chgOther
import com.utkarshkabra.mangalsarthi.i18n.chgPlace
import com.utkarshkabra.mangalsarthi.i18n.chgRemoved
import com.utkarshkabra.mangalsarthi.i18n.chgTapToSee
import com.utkarshkabra.mangalsarthi.i18n.chgTitleMine
import com.utkarshkabra.mangalsarthi.i18n.chgTitlePlan
import com.utkarshkabra.mangalsarthi.i18n.chgWhen
import com.utkarshkabra.mangalsarthi.i18n.seenAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * "Your duty changed" alerts for live plans. When a change made by someone else arrives, each person is told
 * only about their own duties; organisers and collaborators (with "remind me for every duty" on) also get a
 * short count of all changes. While someone is making many edits, alerts wait until there has been
 * 2 minutes of quiet, then one alert covers them all.
 */
object ChangeAlerts {
    const val CHANNEL = "plan_changes"
    private const val QUIET_MS = 120_000L

    private class Pending {
        val lines = LinkedHashMap<String, String>()
        var others = 0
        var duty: Triple<String, String, String>? = null
    }

    private val pending = HashMap<String, Pending>()
    private val jobs = HashMap<String, Job>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val s = Langs.of(Prefs.profile.value.lang)
        val ch = NotificationChannel(CHANNEL, s.chgChannel, NotificationManager.IMPORTANCE_HIGH).apply {
            description = s.chgChannelDesc
            enableVibration(true)
        }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(ch)
    }

    /** A change from someone else has been saved on this phone. Called on the main thread. */
    fun onChange(context: Context, before: Occasion, after: Occasion) {
        val profile = Prefs.profile.value
        val s = Langs.of(profile.lang)
        val p = pending.getOrPut(after.id) { Pending() }
        for ((ref, line) in myDutyChanges(before, after, profile.phone, s)) {
            p.lines[ref.third] = line
            p.duty = ref
        }
        if (after.canEdit(profile.phone) && profile.remindAll) p.others += countChanges(before, after)
        if (p.lines.isEmpty() && p.others == 0) {
            pending.remove(after.id)
            return
        }
        jobs.remove(after.id)?.cancel()
        jobs[after.id] = scope.launch {
            delay(QUIET_MS)
            flush(context.applicationContext, after.id)
        }
    }

    /** Shows every waiting alert now (the background check calls this before it ends). */
    fun flushAll(context: Context) {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        pending.keys.toList().forEach { flush(context.applicationContext, it) }
    }

    private fun flush(context: Context, occId: String) {
        jobs.remove(occId)
        val p = pending.remove(occId) ?: return
        val o = Repo.get(occId) ?: return
        createChannel(context)
        if (!Notifications.canPost(context)) return
        val s = Langs.of(Prefs.profile.value.lang)
        val mine = p.lines.isNotEmpty()
        val title = if (mine) s.chgTitleMine(p.lines.size) else s.chgTitlePlan(p.others)
        val body = if (mine) p.lines.values.joinToString("\n") else s.chgTapToSee
        val id = "changes|$occId".hashCode()

        val one = p.duty?.takeIf { p.lines.size == 1 }
        val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        if (one != null) {
            open.setAction(MainActivity.ACTION_OPEN_DUTY).putExtra("occ", one.first).putExtra("event", one.second).putExtra("duty", one.third)
        } else {
            open.setAction(MainActivity.ACTION_OPEN_OCCASION).putExtra("occ", occId)
        }
        val openPi = PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val b = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body.lineSequence().first())
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setSubText(o.name)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setContentIntent(openPi)
            .setAutoCancel(true)
        if (mine) b.addAction(0, s.seenAction, SeenReceiver.pending(context, id, occId))
        try {
            @Suppress("MissingPermission")
            NotificationManagerCompat.from(context).notify(id, b.build())
        } catch (_: SecurityException) {
        }
    }

    /** One line for each of my duties that changed: (occ, event, duty) to the line to show. */
    private fun myDutyChanges(before: Occasion, after: Occasion, phone: String, s: Strings): List<Pair<Triple<String, String, String>, String>> {
        val me = after.personByPhone(phone) ?: before.personByPhone(phone) ?: return emptyList()
        fun mine(o: Occasion): Map<String, Pair<Event, Duty>> =
            o.events.flatMap { e -> e.duties.filter { me.id in it.personIds }.map { d -> d.id to (e to d) } }.toMap()
        val was = mine(before)
        val now = mine(after)
        val out = ArrayList<Pair<Triple<String, String, String>, String>>()
        for ((id, ed) in now) {
            val (e, d) = ed
            val ref = Triple(after.id, e.id, d.id)
            val old = was[id]
            if (old == null) {
                out += ref to s.chgNew(d.title)
                continue
            }
            val (oe, od) = old
            val whenOld = Fmt.dutyWhen(oe, od, s)
            val whenNew = Fmt.dutyWhen(e, d, s)
            val venueOld = od.venue.ifBlank { oe.venue }
            val venueNew = d.venue.ifBlank { e.venue }
            when {
                whenOld != whenNew -> out += ref to s.chgWhen(d.title, whenOld, whenNew)
                venueOld != venueNew -> out += ref to s.chgPlace(d.title, venueNew)
                core(od) != core(d) || oe.name != e.name -> out += ref to s.chgOther(d.title)
            }
        }
        for ((id, ed) in was) {
            if (id in now) continue
            out += Triple(before.id, ed.first.id, id) to s.chgRemoved(ed.second.title)
        }
        return out
    }

    private fun core(d: Duty) = d.copy(updatedAt = 0, done = emptyList(), changedAt = 0, personIds = emptyList())

    /** How many events, duties, people and vendors were added, removed or changed (ticks don't count). */
    private fun countChanges(before: Occasion, after: Occasion): Int {
        fun all(o: Occasion): Map<String, Any> {
            val m = HashMap<String, Any>()
            o.events.forEach { e ->
                m["e" + e.id] = e.copy(duties = emptyList(), updatedAt = 0)
                e.duties.forEach { d -> m["d" + d.id] = d.copy(updatedAt = 0, done = emptyList(), changedAt = 0) }
            }
            o.people.forEach { m["p" + it.id] = it.copy(updatedAt = 0) }
            o.vendors.forEach { m["v" + it.id] = it.copy(updatedAt = 0) }
            o.stays.forEach { st ->
                m["s" + st.id] = st.copy(rooms = emptyList(), updatedAt = 0)
                st.rooms.forEach { r -> m["r" + r.id] = r.copy(updatedAt = 0) }
            }
            o.guests.forEach { m["g" + it.id] = it.copy(updatedAt = 0, arrived = false) }
            return m
        }
        val a = all(before)
        val b = all(after)
        return (a.keys + b.keys).count { a[it] != b[it] }
    }
}

/** The "देख लिया" button on a change alert or a loud alarm. */
class SeenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationManagerCompat.from(context).cancel(intent.getIntExtra("nid", 0))
        intent.getStringExtra("occ")?.let { runCatching { Live.markSeen(it) } }
    }

    companion object {
        private const val ACTION = "com.utkarshkabra.mangalsarthi.SEEN"

        fun pending(context: Context, notificationId: Int, occId: String?): PendingIntent {
            val i = Intent(context, SeenReceiver::class.java)
                .setAction(ACTION)
                .setData(android.net.Uri.parse("mangalsarthi-seen://$notificationId"))
                .putExtra("nid", notificationId)
            if (occId != null) i.putExtra("occ", occId)
            return PendingIntent.getBroadcast(context, notificationId, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}

/**
 * Every ~15 minutes (the shortest Android allows), even when the app is closed: fetch the live plans once,
 * so reminders move with the plan and "your duty changed" alerts arrive.
 */
class LiveSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        runCatching { Live.syncOnce() }
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            val req = PeriodicWorkRequestBuilder<LiveSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueueUniquePeriodicWork("live-sync", ExistingPeriodicWorkPolicy.KEEP, req)
            }
        }
    }
}
