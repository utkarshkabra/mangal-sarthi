@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.utkarshkabra.mangalsarthi.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.allSet
import com.utkarshkabra.mangalsarthi.i18n.daily
import com.utkarshkabra.mangalsarthi.i18n.mineCount
import com.utkarshkabra.mangalsarthi.i18n.noOneYet
import com.utkarshkabra.mangalsarthi.i18n.unassignedCount
import com.utkarshkabra.mangalsarthi.ui.theme.Accent
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import java.time.LocalDate
import java.time.LocalTime

// ---------------- Status bar ----------------

private fun Context.activity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

/** Dark clock and battery icons while a white top bar is on show; white again when it goes. */
@Composable
fun DarkStatusIcons(dark: Boolean) {
    val view = LocalView.current
    DisposableEffect(dark) {
        val window = view.context.activity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = dark
        onDispose { controller?.isAppearanceLightStatusBars = false }
    }
}

/** White top bar used by the tabs of an occasion: small occasion name above, the tab's name below. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabTopBar(title: String, subtitle: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = {
            Column {
                Text(
                    subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

// ---------------- Pictures ----------------

/** A string of marigolds with mango leaves, hung across the top of the आज screen. */
@Composable
fun Toran(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(34.dp)) {
        val w = size.width
        val top = 5.dp.toPx()
        val sag = 10.dp.toPx()
        val step = 15.dp.toPx()
        val r = 6.5.dp.toPx()
        fun yAt(x: Float): Float {
            val t = x / w
            return top + 4f * sag * t * (1f - t)
        }
        // the thread
        var px = 0f
        while (px < w) {
            val nx = minOf(w, px + 8f)
            drawLine(Color.White.copy(alpha = 0.45f), Offset(px, yAt(px)), Offset(nx, yAt(nx)), strokeWidth = 1.5f)
            px = nx
        }
        val count = (w / step).toInt()
        // leaves first, so the flowers sit on top
        for (i in 0..count) {
            if (i % 3 != 1) continue
            val x = step / 2 + i * step
            val y = yAt(x)
            drawOval(Color(0xFF3E8E41), topLeft = Offset(x - 3.5.dp.toPx(), y), size = Size(7.dp.toPx(), 17.dp.toPx()))
        }
        for (i in 0..count) {
            val x = step / 2 + i * step
            val y = yAt(x)
            drawCircle(if (i % 2 == 0) Color(0xFFFF8A00) else Color(0xFFF6B400), r, Offset(x, y))
            drawCircle(Color(0xFFC25400), r * 0.38f, Offset(x, y))
        }
    }
}

/** A ring that fills as more duties get people. */
@Composable
fun ProgressRing(fraction: Float, label: String, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.primaryContainer
    val fill = MaterialTheme.colorScheme.primary
    Box(modifier.size(60.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(60.dp)) {
            val sw = 7.dp.toPx()
            val inset = sw / 2
            val arcSize = Size(size.width - sw, size.height - sw)
            drawArc(track, 0f, 360f, false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(sw))
            drawArc(
                fill, -90f, 360f * fraction.coerceIn(0f, 1f), false,
                topLeft = Offset(inset, inset), size = arcSize, style = Stroke(sw, cap = StrokeCap.Round),
            )
        }
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
    }
}

// ---------------- Controls ----------------

/** A filter chip with a count: "बिना लोग 8". */
@Composable
fun CountChip(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(6.dp))
                Text(count.toString(), fontWeight = FontWeight.ExtraBold)
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    )
}

/** A rounded, tinted search box. */
@Composable
fun SearchPill(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** A small icon and one line of grey text: time, place. */
@Composable
fun IconLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = color, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** A thin bar and "5/8" for how much samagri is ready. */
@Composable
fun SamagriBar(done: Int, total: Int, width: androidx.compose.ui.unit.Dp = 54.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(width).height(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.outlineVariant)) {
            val f = if (total == 0) 0f else done.toFloat() / total
            Box(
                Modifier.fillMaxWidth(f).fillMaxHeight().clip(RoundedCornerShape(3.dp))
                    .background(if (done == total && total > 0) LeafGreen else MaterialTheme.colorScheme.primary),
            )
        }
        Spacer(Modifier.width(6.dp))
        Text("$done/$total", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

// ---------------- Timing ----------------

/** The time shown for a duty, and whether it repeats every day. */
fun dutyTiming(e: Event, d: Duty): Pair<LocalTime?, Boolean> {
    val start = d.startDate() ?: e.localDate()
    val end = d.endDateOrStart()
    val repeats = d.endDate.isNotBlank() && start != null && end != null && end.isAfter(start)
    return (d.localTime() ?: e.localTime()) to repeats
}

/** Samagri items that are ticked, counting only items still on the list. */
fun Duty.doneCount(): Int = items.count { it in done }

// ---------------- Cards ----------------

/** One duty: big time on the left, title, event, place, faces of the people and samagri progress. */
@Composable
fun DutyCard(
    o: Occasion,
    e: Event,
    d: Duty,
    me: Person?,
    onClick: () -> Unit,
    showEvent: Boolean = true,
    whenText: String? = null,
) {
    val s = S
    val (time, repeats) = dutyTiming(e, d)
    val mine = me != null && me.id in d.personIds
    val team = d.personIds.mapNotNull { o.person(it) }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (mine) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        border = if (mine) BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer) else null,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.width(52.dp)) {
                if (time != null) {
                    val (big, small) = timeParts(time, s)
                    Text(big, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    val sub = listOf(small, if (repeats) s.daily else "").filter { it.isNotBlank() }.joinToString(" ")
                    if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                } else {
                    Icon(
                        if (repeats) Icons.Default.Repeat else Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp).size(22.dp),
                    )
                    if (repeats) Text(s.daily, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mine) {
                        Icon(Icons.Default.Star, contentDescription = s.myDuty, tint = Accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(d.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f, fill = false))
                    if (d.status.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        StatusPill(d)
                    }
                }
                val venue = d.venue.ifBlank { e.venue }
                val showEventPill = showEvent && !e.general && e.name.trim() != d.title.trim()
                val range = if (repeats) {
                    val a = d.startDate() ?: e.localDate()
                    "${Fmt.dateShort(a, s)} – ${Fmt.dateShort(d.endDateOrStart(), s)}"
                } else ""
                if (showEventPill || venue.isNotBlank() || range.isNotBlank() || whenText != null) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (showEventPill) {
                            val look = eventLook(e.name, MaterialTheme.colorScheme.primary)
                            Pill(e.name, look.color, Color.White)
                        }
                        if (whenText != null) IconLine(Icons.Default.CalendarMonth, whenText)
                        if (range.isNotBlank()) IconLine(Icons.Default.CalendarMonth, range)
                        if (venue.isNotBlank()) IconLine(Icons.Default.Place, venue)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (team.isEmpty()) {
                        WarnPill(s.noOneYet, Icons.Default.PersonAdd)
                        Spacer(Modifier.weight(1f))
                    } else {
                        AvatarStack(team)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            Fmt.teamNames(o, d, 2) + if (team.size > 2) " +${team.size - 2}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (d.items.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        SamagriBar(d.doneCount(), d.items.size)
                    }
                }
                if (d.family.isNotBlank()) Tag(d.family)
            }
        }
    }
}

/** One event on the timeline: hanging time, a coloured dot on a line, and the event card. */
@Composable
fun TimelineEvent(o: Occasion, e: Event, me: Person?, canEdit: Boolean, onClick: () -> Unit) {
    val s = S
    val look = eventLook(e.name, MaterialTheme.colorScheme.primary)
    val time = e.localTime()
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.width(50.dp).padding(top = 12.dp), horizontalAlignment = Alignment.End) {
            if (time != null) {
                val (big, small) = timeParts(time, s)
                Text(big, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                if (small.isNotBlank()) Text(small, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        Box(Modifier.width(22.dp).fillMaxHeight()) {
            Box(Modifier.align(Alignment.TopCenter).width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
            Box(
                Modifier.padding(top = 17.dp).align(Alignment.TopCenter).size(14.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface).padding(2.5.dp).clip(CircleShape).background(look.color),
            )
        }
        Card(
            Modifier.weight(1f).padding(vertical = 5.dp).clickable(onClick = onClick),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                IconBadge(look.icon, look.color, 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(e.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    val meta = listOf(e.venue, s.dutiesCount(e.duties.size)).filter { it.isNotBlank() }.joinToString(" · ")
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    EventStatus(o, e, me, canEdit)
                }
            }
        }
    }
}

/** Mine / no one yet / all set pills, and the faces of the people on an event. */
@Composable
fun EventStatus(o: Occasion, e: Event, me: Person?, canEdit: Boolean) {
    val s = S
    val mine = if (me == null) 0 else e.duties.count { me.id in it.personIds }
    val empty = e.duties.count { it.personIds.isEmpty() }
    val team = e.duties.flatMap { it.personIds }.distinct().mapNotNull { o.person(it) }
    if (mine == 0 && empty == 0 && team.isEmpty()) return
    FlowRow(
        Modifier.padding(top = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (team.isNotEmpty()) AvatarStack(team, max = 4, size = 26.dp)
        if (mine > 0) Pill(s.mineCount(mine), Accent.copy(alpha = 0.2f), MaterialTheme.colorScheme.onSurface, Icons.Default.Star)
        if (canEdit && empty > 0) WarnPill(s.unassignedCount(empty))
        if (canEdit && empty == 0 && e.duties.isNotEmpty()) OkPill(s.allSet)
    }
}

/** "पूरे आयोजन में" events (meals, guest rooms) as small tiles above the timeline. */
@Composable
fun ThroughoutTile(e: Event, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val s = S
    val look = eventLook(e.name, MaterialTheme.colorScheme.primary)
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(1.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(look.color.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(look.icon, contentDescription = null, tint = look.color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f, fill = false)) {
            Text(e.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(s.dutiesCount(e.duties.size), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A day in the strip at the top of the events tab. */
@Composable
fun DayChip(top: String, big: String, selected: Boolean, highlight: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    Column(
        Modifier
            .width(58.dp)
            .height(66.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (highlight && !selected) Accent else bg)
            .padding(if (highlight && !selected) 2.dp else 0.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(top, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Text(big, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = fg, maxLines = 1)
    }
}

/** The day a duty next happens on or after [from], if any. */
fun Duty.nextDay(e: Event, from: LocalDate): LocalDate? {
    val days = days().ifEmpty { listOfNotNull(e.localDate()) }
    return days.firstOrNull { !it.isBefore(from) }
}
