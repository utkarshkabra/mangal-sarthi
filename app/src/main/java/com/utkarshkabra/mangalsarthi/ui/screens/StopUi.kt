@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.utkarshkabra.mangalsarthi.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Room
import com.utkarshkabra.mangalsarthi.data.Stay
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.PlanPdf
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.Avatar
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.CountChip
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.PdfMaker
import com.utkarshkabra.mangalsarthi.ui.components.RoundAction
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.SearchPill
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.components.rememberPdfMaker
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen

/*
 * The stops of a yatra on the ठहरना screens: a city with its dates, its hotels under it, how many still need
 * a room there, and "same rooms as last stop". Every guest has one room per stop (see Stay.clashesWith).
 */

/** "उज्जैन", or the place's own name when no city is set. */
internal fun stopName(st: Stay): String = st.city.trim().ifBlank { st.name.substringBefore(" (").trim() }

/** "26 Dec – 28 Dec", "26 Dec", or "". */
internal fun stopDates(s: Strings, st: Stay): String {
    val a = Dates.parseDate(st.fromDate) ?: return ""
    val b = Dates.parseDate(st.toDate)?.takeIf { it.isAfter(a) }
    return if (b == null) Fmt.dateShort(a, s) else Fmt.dateShort(a, s) + " – " + Fmt.dateShort(b, s)
}

/** The heading of a stop: "उज्जैन · 26 Dec – 28 Dec". */
internal fun stopTitle(s: Strings, st: Stay): String =
    listOf(st.city.trim().ifBlank { s.stopNoCity }, stopDates(s, st)).filter { it.isNotBlank() }.joinToString(" · ")

/** True when the plan has more than one stop with rooms, so screens should show stops at all. */
internal fun hasStops(o: Occasion): Boolean = o.stops().count { stop -> stop.any { it.rooms.isNotEmpty() } } > 1

/** Each of a guest's rooms as "उज्जैन: होटल X · कमरा 204", in travel order. */
internal fun stayLines(s: Strings, o: Occasion, g: Guest): List<String> {
    val many = hasStops(o)
    return o.roomsOf(g).map { (st, r) ->
        if (many) s.stayAtLine(stopName(st), st.name, roomName(s, r)) else st.name + " · " + roomName(s, r)
    }
}

/** The stops (with rooms) where a guest still has no room. */
internal fun missingStops(o: Occasion, g: Guest): List<Stay> =
    if (!hasStops(o)) emptyList()
    else o.stops().filter { stop -> stop.any { it.rooms.isNotEmpty() } }.map { it.first() }.filter { o.roomAt(g, it) == null }

/** A stop's heading on the overview: city and dates, who still needs a room, and copying rooms from the last stop. */
@Composable
internal fun StopHeader(nav: NavController, o: Occasion, stop: List<Stay>, earlier: List<List<Stay>>, canEdit: Boolean) {
    val s = S
    val first = stop.first()
    val waiting = o.waitingFor(first)
    val total = o.guests.sumOf { it.count }
    val placed = total - waiting.sumOf { it.count }
    var copying by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(stopTitle(s, first), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (o.guests.isNotEmpty()) Text(s.stopPlaced(placed, total), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (o.guests.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (waiting.isEmpty()) AssistChip(onClick = {}, label = { Text(s.stopAllPlaced) },
                leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SpaceFg, modifier = Modifier.size(18.dp)) }, shape = RoundedCornerShape(12.dp))
            else AssistChip(
                onClick = { nav.navigate(Routes.guests(o.id, "wait:" + first.id)) },
                label = { Text(s.stopWaiting(waiting.sumOf { it.count }), color = FullFg, fontWeight = FontWeight.SemiBold) },
                leadingIcon = { Icon(Icons.Default.Warning, contentDescription = null, tint = FullFg, modifier = Modifier.size(18.dp)) },
                colors = AssistChipDefaults.assistChipColors(containerColor = FullBg),
                shape = RoundedCornerShape(12.dp),
            )
            if (canEdit && waiting.isNotEmpty() && earlier.isNotEmpty() && stop.any { it.rooms.isNotEmpty() }) AssistChip(
                onClick = { copying = true },
                label = { Text(s.sameRooms) },
                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
    if (copying) SameRoomsDialog(o, stop, earlier) { copying = false }
}

/** Shows who goes where when this stop's rooms follow an earlier stop, then gives the rooms. */
@Composable
internal fun SameRoomsDialog(o: Occasion, stop: List<Stay>, earlier: List<List<Stay>>, onDone: () -> Unit) {
    val s = S
    val choices = earlier.filter { st -> st.any { it.rooms.isNotEmpty() } }
    var fromIndex by remember { mutableIntStateOf(choices.lastIndex) }
    val from = choices.getOrNull(fromIndex)
    val plan = remember(o, fromIndex) { from?.let { Stays.sameRoomsPlan(o, it, stop) }.orEmpty() }
    val waiting = o.waitingFor(stop.first())
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.sameRooms) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.sameRoomsHelp(from?.let { stopTitle(s, it.first()) }.orEmpty()), style = MaterialTheme.typography.bodySmall)
                if (choices.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    choices.forEachIndexed { i, st ->
                        FilterChip(selected = i == fromIndex, onClick = { fromIndex = i }, label = { Text(stopTitle(s, st.first()), maxLines = 1) })
                    }
                }
                if (plan.isEmpty()) Text(s.sameRoomsNone, color = MaterialTheme.colorScheme.error)
                else Text(s.sameRoomsWill(plan.size), fontWeight = FontWeight.Bold)
                val left = waiting.size - plan.size
                if (left > 0 && plan.isNotEmpty()) Text(s.sameRoomsLeft(left), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // Grouped by the new room, so room-mates show together.
                val byRoom = plan.entries.groupBy({ it.value }, { it.key })
                LazyColumn(Modifier.heightIn(max = 300.dp)) {
                    byRoom.forEach { (rid, gids) ->
                        val where = o.room(rid) ?: return@forEach
                        item(key = rid) {
                            Column(Modifier.padding(vertical = 4.dp)) {
                                Text(where.first.name + " · " + roomName(s, where.second), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(gids.mapNotNull { id -> o.guests.firstOrNull { it.id == id }?.name }.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = plan.isNotEmpty(), onClick = { Stays.assignMany(o.id, plan); onDone() }) { Text(s.sameRoomsGo, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
}

/**
 * City and dates of a place, in the place dialog. Typing a city that a train or bus reaches fills the dates
 * from the सफ़र tab; the gaps between rides are offered as chips; the dates can always be changed by hand.
 */
@Composable
internal fun StopFields(
    o: Occasion,
    city: String,
    fromDate: String,
    toDate: String,
    onCity: (String) -> Unit,
    onDates: (String, String) -> Unit,
) {
    val s = S
    var auto by remember { mutableStateOf(false) }
    val gaps = remember(o) { Stays.rideGaps(o) }
    val cities = remember(o) { o.stays.map { it.city.trim() }.filter { it.isNotBlank() }.distinct() }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        OutlinedTextField(city, { text ->
            onCity(text)
            // A city a ride ends at: its dates, when none are set yet.
            if (fromDate.isBlank() && toDate.isBlank()) Stays.gapFor(o, text)?.let { onDates(it.fromDate, it.toDate); auto = true }
        }, label = { Text(s.stopCity + " " + s.ifYouLike) }, singleLine = true)
        val others = cities.filter { it != city.trim() && (city.isBlank() || it.contains(city.trim(), ignoreCase = true)) }
        if (others.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            others.take(6).forEach { c ->
                SuggestionChip(onClick = {
                    onCity(c)
                    // Another hotel in a city already entered: same dates, so both are one stop.
                    o.stays.firstOrNull { it.city.trim() == c }?.let { if (fromDate.isBlank() && toDate.isBlank()) onDates(it.fromDate, it.toDate) }
                }, label = { Text(c) })
            }
        }
        Text(s.stopCityHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (gaps.isNotEmpty()) {
            Text(s.stopFromRides, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                gaps.forEach { gap ->
                    val label = s.stopGapChip(gap.place, stopDates(s, Stay("", "", fromDate = gap.fromDate, toDate = gap.toDate)))
                    FilterChip(
                        selected = gap.fromDate == fromDate && gap.toDate == toDate,
                        onClick = { onDates(gap.fromDate, gap.toDate); if (city.isBlank()) onCity(gap.place); auto = true },
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        }
        DateField(s.stopFirstNight, fromDate) { onDates(it, toDate); auto = false }
        DateField(s.stopLeaveDay, toDate) { onDates(fromDate, it); auto = false }
        if (auto) Text(s.stopDatesAuto, style = MaterialTheme.typography.bodySmall, color = SpaceFg)
        if (fromDate.isNotBlank() || toDate.isNotBlank()) TextButton(onClick = { onDates("", ""); auto = false }) { Text(s.stopClearDates) }
    }
}
