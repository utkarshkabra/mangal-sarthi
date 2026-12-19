@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Ticket
import com.utkarshkabra.mangalsarthi.data.Yatris
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.PlanPdf
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.components.rememberPdfMaker

/** A ride's coach list: coach by coach with berths and the coach leader, then RAC, waiting, joining later, bus, not coming. */
@Composable
fun CoachScreen(nav: NavController, occId: String, rideId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val ride = o.events.firstOrNull { it.id == rideId } ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val groups = Yatris.groups(o, rideId)
    val tickets = o.guests.mapNotNull { it.ticket(rideId) }
    val leaders = ride.journey?.leaders.orEmpty()
    var pickFor by remember { mutableStateOf<Yatris.Group?>(null) }
    val makePdf = rememberPdfMaker(o)

    Scaffold(
        topBar = {
            MsTopBar(s.coachList, subtitle = ride.name, onBack = { nav.popBackStack() }, actions = {
                if (groups.isNotEmpty()) IconButton(onClick = { makePdf(PlanPdf.Kind.COACHES, rideId) }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = s.pdfDownload)
                }
                if (groups.isNotEmpty()) IconButton(onClick = { WhatsApp.share(context, coachText(s, o, ride.name, groups, leaders)) }) {
                    Icon(Icons.Default.Share, contentDescription = s.shareCoachList)
                }
            })
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "sum") {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(s.onRideLine(tickets.count { it.onRide }, tickets.count { it.seated }), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            groups.forEach { g ->
                                Text(
                                    (if (g.coach.isNotBlank()) g.coach else s.groupTitle("", g.status, g.note)) + " ${g.people.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (groups.isEmpty()) {
                item(key = "empty") { EmptyState(s.noTicketsYet) }
                if (canEdit) item(key = "fill") {
                    AssistChip(
                        onClick = { nav.navigate(Routes.charts(o.id)) },
                        label = { Text(s.chartsFill) },
                        leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            }
            groups.forEach { g ->
                item(key = "h-" + g.key) {
                    Column(Modifier.padding(top = 12.dp, start = 4.dp)) {
                        Text(s.groupTitle(g.coach, g.status, g.note) + " · ${g.people.size}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        if (g.coach.isNotBlank()) {
                            val leader = leaders[g.coach]?.let { id -> o.guests.firstOrNull { it.id == id } }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 4.dp))
                                Text(
                                    s.coachLeader + ": " + (leader?.name ?: s.noLeaderYet),
                                    Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (leader != null) FontWeight.SemiBold else FontWeight.Normal,
                                )
                                if (canEdit) TextButton(onClick = { pickFor = g }) { Text(s.chooseLeader) }
                            }
                        }
                    }
                }
                items(g.people, key = { g.key + "-" + it.first.id }) { (guest, t) ->
                    PersonRow(guest, if (t.seated) listOf(t.berth, t.type).filter { it.isNotBlank() }.joinToString(" ") else s.ticketText(t),
                        leader = leaders[t.coach] == guest.id && t.seated,
                        onCall = { WhatsApp.call(context, guest.phone) }) { nav.navigate(Routes.yatri(o.id, guest.id)) }
                }
            }
        }
    }
    pickFor?.let { g ->
        AlertDialog(
            onDismissRequest = { pickFor = null },
            title = { Text(s.chooseLeader + " · " + g.coach) },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(g.people, key = { it.first.id }) { (guest, t) ->
                        Text(
                            "${t.berth}  ${guest.name}",
                            Modifier.fillMaxWidth().clickable { Yatris.setLeader(o.id, rideId, g.coach, guest.id); pickFor = null }.padding(vertical = 10.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { Yatris.setLeader(o.id, rideId, g.coach, null); pickFor = null }) { Text(s.clearLeader) } },
            dismissButton = { TextButton(onClick = { pickFor = null }) { Text(s.cancel) } },
        )
    }
}

@Composable
private fun PersonRow(g: Guest, seat: String, leader: Boolean, onCall: () -> Unit, onClick: () -> Unit) {
    val s = S
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (leader) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(seat, Modifier.width(92.dp), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2)
            Column(Modifier.weight(1f)) {
                Text(g.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val line = listOfNotNull(if (g.no > 0) s.memberNo(g.no) else null, g.gender.ifBlank { null }?.plus(if (g.age > 0) "${g.age}" else ""), g.through.ifBlank { null })
                if (line.isNotEmpty()) Text(line.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (g.phone.isNotBlank()) IconButton(onClick = onCall) { Icon(Icons.Default.Call, contentDescription = s.call) }
        }
    }
}

/** The coach list as a WhatsApp message. */
private fun coachText(s: Strings, o: Occasion, rideName: String, groups: List<Yatris.Group>, leaders: Map<String, String>): String = buildString {
    append("🚆 *").append(rideName).append("*\n").append(s.coachList).append("\n")
    groups.forEach { g ->
        append("\n*").append(s.groupTitle(g.coach, g.status, g.note)).append("* (").append(g.people.size).append(")")
        leaders[g.coach]?.let { id -> o.guests.firstOrNull { it.id == id } }?.let { append(" · ").append(s.coachLeader).append(": ").append(it.name) }
        append("\n")
        g.people.forEach { (guest, t) ->
            if (t.seated) append(t.berth).append(if (t.type.isNotBlank()) " " + t.type else "").append("  ")
            else if (t.note.isNotBlank() && t.status != Ticket.OWN) append(t.note).append("  ")
            append(guest.name)
            if (guest.phone.isNotBlank()) append("  ").append(guest.phone)
            append("\n")
        }
    }
}

/** Everyone on the kurta list: sizes, who still needs a size, and who has been given one. */
@Composable
fun KurtaScreen(nav: NavController, occId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val onList = o.guests.filter { it.kurta.isNotBlank() }.sortedBy { it.nameEn.ifBlank { it.name } }
    val noSize = onList.filter { it.kurta == Ticket.KURTA_NO_SIZE }
    val notGiven = onList.filter { !it.kurtaGiven }
    val list = when (filter) { 1 -> noSize; 2 -> notGiven; else -> onList }
    val sizes = onList.filter { it.kurta != Ticket.KURTA_NO_SIZE }.groupingBy { it.kurta }.eachCount().toSortedMap()
    val makePdf = rememberPdfMaker(o)

    Scaffold(
        topBar = {
            MsTopBar(s.kurtaListTitle, subtitle = o.name, onBack = { nav.popBackStack() }, actions = {
                if (onList.isNotEmpty()) IconButton(onClick = { makePdf(PlanPdf.Kind.KURTA, null) }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = s.pdfDownload)
                }
                if (onList.isNotEmpty()) IconButton(onClick = {
                    val text = buildString {
                        append("👕 *").append(s.kurtaListTitle).append("* · ").append(o.name).append("\n")
                        append(sizes.entries.joinToString(" · ") { "${it.key}: ${it.value}" }).append("\n")
                        if (noSize.isNotEmpty()) append(s.kurtaNoSize).append(": ").append(noSize.size).append("\n")
                        append("\n")
                        onList.forEach { g ->
                            append(if (g.kurta == Ticket.KURTA_NO_SIZE) "—" else g.kurta).append("  ").append(g.name)
                            if (g.kurtaGiven) append(" ✓")
                            append("\n")
                        }
                    }
                    WhatsApp.share(context, text)
                }) { Icon(Icons.Default.Share, contentDescription = s.shareKurtaList) }
            })
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "sum") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(s.kurtaSummary(onList.size, onList.size - noSize.size, onList.count { it.kurtaGiven }), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (sizes.isNotEmpty()) Text(sizes.entries.joinToString(" · ") { "${it.key}: ${it.value}" }, style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = filter == 0, onClick = { filter = 0 }, label = { Text(s.allYatrisChip(onList.size)) })
                        FilterChip(selected = filter == 1, onClick = { filter = 1 }, label = { Text(s.filterNoSize + " ${noSize.size}") })
                        FilterChip(selected = filter == 2, onClick = { filter = 2 }, label = { Text(s.filterNotGiven + " ${notGiven.size}") })
                    }
                }
            }
            if (onList.isEmpty()) item(key = "empty") { EmptyState(s.notOnKurtaList) }
            items(list, key = { it.id }) { g ->
                Card(
                    Modifier.fillMaxWidth().clickable { nav.navigate(Routes.yatri(o.id, g.id)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (g.kurta == Ticket.KURTA_NO_SIZE) "—" else g.kurta,
                            Modifier.width(56.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (g.kurta == Ticket.KURTA_NO_SIZE) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(g.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (g.no > 0) Text(s.memberNo(g.no), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Checkbox(
                            checked = g.kurtaGiven,
                            onCheckedChange = if (canEdit) { v: Boolean -> Yatris.update(o.id, g.id) { it.copy(kurtaGiven = v) } } else null,
                        )
                        Spacer(Modifier.width(2.dp))
                    }
                }
            }
        }
    }
}
