package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.GroupOff
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.LocalContentColor
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.PlanOps
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.completed
import com.utkarshkabra.mangalsarthi.i18n.dayToGo
import com.utkarshkabra.mangalsarthi.i18n.daysToGo
import com.utkarshkabra.mangalsarthi.i18n.dutiesHavePeople
import com.utkarshkabra.mangalsarthi.i18n.dutiesNoOne
import com.utkarshkabra.mangalsarthi.i18n.everyDutyHasPeople
import com.utkarshkabra.mangalsarthi.i18n.fillAction
import com.utkarshkabra.mangalsarthi.i18n.itsToday
import com.utkarshkabra.mangalsarthi.i18n.addAction
import com.utkarshkabra.mangalsarthi.i18n.needsAttention
import com.utkarshkabra.mangalsarthi.i18n.nextEventsOn
import com.utkarshkabra.mangalsarthi.i18n.noNextDuty
import com.utkarshkabra.mangalsarthi.i18n.open2
import com.utkarshkabra.mangalsarthi.i18n.peopleNoNumber
import com.utkarshkabra.mangalsarthi.i18n.tabToday
import com.utkarshkabra.mangalsarthi.i18n.todaysEvents
import com.utkarshkabra.mangalsarthi.i18n.yourNextDuty
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.AvatarStack
import com.utkarshkabra.mangalsarthi.ui.components.IconLine
import com.utkarshkabra.mangalsarthi.ui.components.Pill
import com.utkarshkabra.mangalsarthi.ui.components.ProgressRing
import com.utkarshkabra.mangalsarthi.ui.components.SamagriBar
import com.utkarshkabra.mangalsarthi.ui.components.SampleNote
import com.utkarshkabra.mangalsarthi.ui.components.TimelineEvent
import com.utkarshkabra.mangalsarthi.ui.components.Toran
import com.utkarshkabra.mangalsarthi.ui.components.doneCount
import com.utkarshkabra.mangalsarthi.ui.components.dutyTiming
import com.utkarshkabra.mangalsarthi.ui.components.eventLook
import com.utkarshkabra.mangalsarthi.ui.components.nextDay
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import com.utkarshkabra.mangalsarthi.ui.theme.headingStyle
import com.utkarshkabra.mangalsarthi.ui.theme.skinBrush
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

private val weddingWords = listOf("फेरे", "पाणिग्रहण", "लग्न", "शादी", "विवाह", "phere", "fere", "wedding", "marriage")

/** The day everyone counts down to: the phere / wedding event if there is one, else the busiest last day. */
fun mainDay(o: Occasion): Pair<LocalDate, String?>? {
    // A yatra counts down to the day it leaves.
    if (isYatra(o)) return yatraStart(o)
    val wedding = o.events
        .filter { e -> !e.general && e.localDate() != null && weddingWords.any { e.name.lowercase().contains(it) } }
        .minByOrNull { it.localDate()!! }
    if (wedding != null) return wedding.localDate()!! to wedding.name
    val d = Dates.parseDate(PlanOps.guessMainDate(o)) ?: return null
    return d to null
}

private class NextDuty(val e: Event, val d: Duty, val day: LocalDate, val time: LocalTime?)

private fun nextDutyFor(o: Occasion, me: Person?): NextDuty? {
    if (me == null) return null
    val now = LocalDateTime.now().minusHours(2)
    return o.allDuties()
        .filter { (_, d) -> me.id in d.personIds }
        .mapNotNull { (e, d) ->
            val (time, _) = dutyTiming(e, d)
            var day = d.nextDay(e, now.toLocalDate()) ?: return@mapNotNull null
            if (LocalDateTime.of(day, time ?: LocalTime.of(8, 0)).isBefore(now)) day = d.nextDay(e, day.plusDays(1)) ?: return@mapNotNull null
            NextDuty(e, d, day, time)
        }
        .minByOrNull { LocalDateTime.of(it.day, it.time ?: LocalTime.of(8, 0)) }
}

/**
 * The first tab of an occasion: countdown, how many duties have people, my next duty,
 * what still needs doing, and today's (or the next day's) events.
 */
@Composable
fun TodayTab(
    nav: NavController,
    o: Occasion,
    me: Person?,
    canEdit: Boolean,
    onBack: () -> Unit,
    actions: @Composable () -> Unit,
    showNoOne: () -> Unit,
    showNoNumber: () -> Unit,
    showYatris: () -> Unit = {},
) {
    val s = S
    val today = LocalDate.now()
    // सेवा पारी turns have their own row; the counts here are the regular work.
    val all = o.workDuties()
    val filled = all.count { it.second.personIds.isNotEmpty() }
    val noOne = all.size - filled
    val noNumber = o.people.count { it.phone.isBlank() }
    val main = mainDay(o)
    val next = nextDutyFor(o, me)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // ---- Hero band with the toran ----
        Column(
            Modifier.fillMaxWidth().background(skinBrush()).statusBarsPadding().padding(bottom = 52.dp),
        ) {
            Toran()
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White) }
                Spacer(Modifier.weight(1f))
                CompositionLocalProvider(LocalContentColor provides Color.White) { actions() }
            }
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    s.tabToday + " · " + Fmt.dayLong(today, s),
                    style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    o.name,
                    style = headingStyle(34), color = Color.White,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                val parts = listOf(
                    Fmt.occasionRange(o, s),
                    s.eventsCount(o.events.count { !it.general }),
                    s.peopleCount(o.people.size),
                ).filter { it.isNotBlank() }
                Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            }
        }

        // ---- Countdown and ring, overlapping the band ----
        Card(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val p = measurable.measure(constraints)
                    val lift = 40.dp.roundToPx()
                    layout(p.width, p.height - lift) { p.place(0, -lift) }
                },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = 14.dp)) {
                Row(Modifier.weight(1f).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (main != null) {
                        val left = ChronoUnit.DAYS.between(today, main.first)
                        when {
                            left > 0 -> {
                                Text(left.toString(), fontSize = 40.sp, lineHeight = 42.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(if (left == 1L) s.dayToGo else s.daysToGo, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        listOfNotNull(main.second, Fmt.dateShort(main.first, s)).joinToString(" · "),
                                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            left == 0L -> Column {
                                Text(s.itsToday, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                main.second?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                            else -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LeafGreen, modifier = Modifier.size(34.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.completed, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Box(Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                Row(Modifier.weight(1f).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val pct = if (all.isEmpty()) 0 else filled * 100 / all.size
                    ProgressRing(if (all.isEmpty()) 0f else filled.toFloat() / all.size, "$pct%")
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("$filled / ${all.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(s.dutiesHavePeople, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (o.sample) SampleNote()

            // ---- A yatra: next food stop, route, places, yatris, work by stage ----
            if (isYatra(o)) YatraTodayPart(nav, o, canEdit, showYatris)

            // ---- My next duty ----
            if (me != null) {
                Label(s.yourNextDuty)
                if (next == null) {
                    Text(s.noNextDuty, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    NextDutyCard(o, next) { nav.navigate(Routes.duty(o.id, next.e.id, next.d.id)) }
                }
            }

            // ---- What still needs doing ----
            if (canEdit) {
                Label(s.needsAttention)
                if (noOne == 0 && noNumber == 0) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFE2F2E3)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LeafGreen)
                        Spacer(Modifier.width(10.dp))
                        Text(s.everyDutyHasPeople, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (noOne > 0) AlertRow(Icons.Default.GroupOff, s.dutiesNoOne(noOne), s.addAction, showNoOne)
                if (noNumber > 0) AlertRow(Icons.Default.ContactPhone, s.peopleNoNumber(noNumber), s.fillAction, showNoNumber)
            }

            // ---- Today's events, or the next day that has some ----
            val days = o.events.filter { !it.general }.mapNotNull { it.localDate() }.distinct().sorted()
            val day = days.firstOrNull { !it.isBefore(today) }
            if (day != null) {
                Label(if (day == today) s.todaysEvents else s.nextEventsOn(Fmt.date(day, s)))
                o.events
                    .filter { !it.general && it.localDate() == day }
                    .sortedBy { it.time.ifBlank { "99" } }
                    .forEach { e -> TimelineEvent(o, e, me, canEdit) { nav.navigate(Routes.event(o.id, e.id)) } }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
    )
}

@Composable
private fun AlertRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, action: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun NextDutyCard(o: Occasion, n: NextDuty, onOpen: () -> Unit) {
    val s = S
    val team = n.d.personIds.mapNotNull { o.person(it) }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!n.e.general) {
                val look = eventLook(n.e.name, MaterialTheme.colorScheme.primary)
                Pill(n.e.name, look.color, Color.White, look.icon)
            }
            Text(n.d.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            IconLine(Icons.Default.Schedule, Fmt.date(n.day, s) + (n.time?.let { " · " + Fmt.time(it, s) } ?: ""))
            val venue = n.d.venue.ifBlank { n.e.venue }
            if (venue.isNotBlank()) IconLine(Icons.Default.Place, venue)
            if (n.d.items.isNotEmpty()) SamagriBar(n.d.doneCount(), n.d.items.size, 140.dp)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (team.isNotEmpty()) AvatarStack(team)
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text(s.open2)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
