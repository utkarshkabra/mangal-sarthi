package com.utkarshkabra.mangalsarthi.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.utkarshkabra.mangalsarthi.MainActivity
import com.utkarshkabra.mangalsarthi.R
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Langs
import com.utkarshkabra.mangalsarthi.i18n.loudChannel
import com.utkarshkabra.mangalsarthi.i18n.loudChannelDesc
import com.utkarshkabra.mangalsarthi.i18n.nStartNow
import com.utkarshkabra.mangalsarthi.i18n.seenAction
import com.utkarshkabra.mangalsarthi.i18n.nDigestTitle
import com.utkarshkabra.mangalsarthi.i18n.nTomorrowAt
import com.utkarshkabra.mangalsarthi.share.Messages

object Notifications {
    const val CHANNEL = "duty_reminders"
    const val LOUD_CHANNEL = "duty_alarms"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val s = Langs.of(Prefs.profile.value.lang)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val ch = NotificationChannel(CHANNEL, s.channelName, NotificationManager.IMPORTANCE_HIGH).apply {
            description = s.channelDesc
            enableVibration(true)
        }
        nm.createNotificationChannel(ch)
        // Loud duties: the phone's alarm sound, played as an alarm so it is heard even when ringing is low.
        val loud = NotificationChannel(LOUD_CHANNEL, s.loudChannel, NotificationManager.IMPORTANCE_HIGH).apply {
            description = s.loudChannelDesc
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 800, 400, 800, 400, 800)
            setSound(
                android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM),
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
        }
        nm.createNotificationChannel(loud)
        ChangeAlerts.createChannel(context)
    }

    fun canPost(context: Context): Boolean =
        (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val s = Langs.of(Prefs.profile.value.lang)
        Notifications.createChannel(context)
        if (!Notifications.canPost(context)) return
        val kind = intent.getIntExtra("kind", ReminderScheduler.KIND_DAY)
        val nm = NotificationManagerCompat.from(context)

        if (kind == ReminderScheduler.KIND_TEST) {
            val n = NotificationCompat.Builder(context, Notifications.CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(s.testReminderTitle)
                .setContentText(s.testReminderBody)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            post(nm, 777_001, n)
            return
        }

        val occ = Repo.get(intent.getStringExtra("occ") ?: return) ?: return

        if (kind == ReminderScheduler.KIND_DIGEST) {
            val digestDay = Dates.parseDate(intent.getStringExtra("day") ?: "") ?: return
            val text = Messages.dayPlan(occ, digestDay, s, morningOnly = true) ?: return
            val digestCode = intent.data?.host?.toIntOrNull() ?: (occ.id + digestDay).hashCode()
            val shareDigest = PendingIntent.getActivity(
                context, digestCode + 1,
                Intent(context, MainActivity::class.java)
                    .setAction(MainActivity.ACTION_SHARE_TEXT)
                    .putExtra("text", text)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val openApp = PendingIntent.getActivity(
                context, digestCode,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val digestN = NotificationCompat.Builder(context, Notifications.CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(s.nDigestTitle)
                .setContentText(occ.name)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setSubText(occ.name)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(openApp)
                .addAction(0, s.nShare, shareDigest)
                .setAutoCancel(true)
                .build()
            post(nm, digestCode, digestN)
            return
        }

        val event = occ.events.firstOrNull { it.id == intent.getStringExtra("event") } ?: return
        val duty = event.duties.firstOrNull { it.id == intent.getStringExtra("duty") } ?: return
        val day = Dates.parseDate(intent.getStringExtra("day") ?: "")
        val mins = intent.getIntExtra("mins", 0)
        val mine = intent.getBooleanExtra("mine", false)
        val code = intent.data?.host?.toIntOrNull() ?: duty.id.hashCode()

        val whenText = when {
            mins >= 60 && mins % 60 == 0 -> s.inHours(mins / 60)
            mins > 0 -> s.inMinutes(mins)
            else -> ""
        }
        val prefix = if (mine) "" else "${s.nTeamDuty} · "
        val t = duty.localTime() ?: event.localTime()
        val moved = intent.getBooleanExtra("moved", false)
        val loud = intent.getBooleanExtra("loud", false)
        val title = when {
            moved -> "🌙 ${s.nTomorrowAt(t?.let { Fmt.time(it, s) } ?: "")}: ${duty.title}"
            kind == ReminderScheduler.KIND_START -> s.nStartNow(duty.title)
            kind == ReminderScheduler.KIND_DAY -> s.nTodayTitle(duty.title)
            kind == ReminderScheduler.KIND_FIRST -> "⏰ $whenText: ${duty.title}"
            else -> "🔔 $whenText: ${duty.title}"
        }
        val venue = duty.venue.ifBlank { event.venue }
        val shortText = listOfNotNull(
            t?.let { Fmt.time(it, s) },
            venue.ifBlank { null },
            if (kind == ReminderScheduler.KIND_SECOND) s.nBeOnTime else null,
        ).joinToString(" · ")

        val details = Messages.duty(occ, event, duty, s, day)
        val body = if (kind == ReminderScheduler.KIND_SECOND) "$prefix$shortText" else "$prefix$details"

        val open = PendingIntent.getActivity(
            context, code,
            Intent(context, MainActivity::class.java)
                .setAction(MainActivity.ACTION_OPEN_DUTY)
                .putExtra("occ", occ.id).putExtra("event", event.id).putExtra("duty", duty.id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val share = PendingIntent.getActivity(
            context, code + 1,
            Intent(context, MainActivity::class.java)
                .setAction(MainActivity.ACTION_SHARE_TEXT)
                .putExtra("text", details)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val b = NotificationCompat.Builder(context, if (loud) Notifications.LOUD_CHANNEL else Notifications.CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(if (shortText.isNotBlank()) "$prefix$shortText" else occ.name)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setSubText(occ.name)
            .setPriority(if (loud) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (loud) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
        if (loud) {
            // Keeps ringing until "seen" is tapped (or 3 minutes pass).
            b.addAction(0, s.seenAction, SeenReceiver.pending(context, code, null))
                .setOngoing(true)
                .setTimeoutAfter(180_000L)
        } else {
            b.addAction(0, s.nShare, share)
        }
        val n = b.build()
        if (loud) n.flags = n.flags or android.app.Notification.FLAG_INSISTENT
        post(nm, code, n)
    }

    @Suppress("MissingPermission")
    private fun post(nm: NotificationManagerCompat, id: Int, n: android.app.Notification) {
        try { nm.notify(id, n) } catch (_: SecurityException) { }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.rescheduleAll(context)
    }
}
