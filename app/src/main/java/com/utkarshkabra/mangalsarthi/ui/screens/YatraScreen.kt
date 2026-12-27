@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Checkroom
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateListOf
import com.utkarshkabra.mangalsarthi.data.Groups
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
import androidx.compose.material.icons.automirrored.filled.Chat
import com.utkarshkabra.mangalsarthi.data.Links
import com.utkarshkabra.mangalsarthi.ui.components.GiveDutyDialog
import com.utkarshkabra.mangalsarthi.ui.components.PutInGroupDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Journey
import com.utkarshkabra.mangalsarthi.data.Journeys
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.SearchPill
import java.time.LocalDate
import java.time.LocalDateTime

/*
 * A yatra has its own tabs: आज · सफ़र · ठहरना · यात्री · काम (see OccasionScreen).
 * This file holds the parts that only a yatra has: the overview on आज and the यात्री tab.
 */

/** A plan is a yatra when it was made as one, has a train or bus, or is called a yatra. */
fun isYatra(o: Occasion): Boolean =
    o.kind == Occasion.YATRA || o.events.any { it.journey != null } ||
        Regex("""(?i)yatra|yaatra|jatra|यात्रा|जात्रा""").containsMatchIn(o.name)

/** The day the yatra leaves: its first dated train, bus or stage. */
fun yatraStart(o: Occasion): Pair<LocalDate, String>? =
    o.events.filter { !it.general && it.localDate() != null }
        .minWithOrNull(compareBy<Event>({ it.localDate() }, { it.time.ifBlank { "99" } }))
        ?.let { it.localDate()!! to it.name }

/** The old yatra page's address now opens the plan itself, which shows the yatra's tabs. */
@Composable
fun YatraScreen(nav: NavController, occId: String) = OccasionScreen(nav, occId)

/** On a yatra's आज tab: the next food stop, the route, the places, the yatris and the work stage by stage. */
@Composable
fun YatraTodayPart(nav: NavController, o: Occasion, canEdit: Boolean, onYatris: () -> Unit) {
    val s = S
    val rides = Journeys.of(o)
    val now = LocalDateTime.now()
    // The next tea or meal on a train or bus that is still ahead.
    val nextFood = o.allDuties()
        .filter { (_, d) -> d.stopId.isNotBlank() && d.status != Duty.DONE }
        .mapNotNull { (e, d) ->
            val day = d.startDate() ?: return@mapNotNull null
            val at = LocalDateTime.of(day, d.localTime() ?: java.time.LocalTime.NOON)
            if (at.isBefore(now)) null else Triple(e, d, at)
        }
        .minByOrNull { it.third }
    val stages = sortedEvents(o).filter { it.journey == null && it.seva == null && it.duties.isNotEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        nextFood?.let { (e, d, at) ->
            Card(
                Modifier.fillMaxWidth().clickable { nav.navigate(Routes.duty(o.id, e.id, d.id)) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Restaurant, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.nextFood, style = MaterialTheme.typography.labelLarge)
                        Text(d.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val team = d.personIds.mapNotNull { o.person(it)?.name }
                        Text(
                            listOf(Fmt.dateShort(at.toLocalDate(), s) + " " + Fmt.time(at.toLocalTime(), s), team.joinToString(", ").ifBlank { s.noOneFood })
                                .joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        // ---- Route ----
        Heading(s.yatraRoute)
        if (rides.isEmpty()) Text(s.noRidesShort, color = MaterialTheme.colorScheme.onSurfaceVariant)
        rides.forEach { e -> RideRow(e) { nav.navigate(Routes.ride(o.id, e.id)) } }
        if (canEdit) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
                onClick = { nav.navigate(Routes.rideEdit(o.id, "-")) },
                label = { Text(s.addRide) },
                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
            )
            AssistChip(
                onClick = { nav.navigate(Routes.yatraPack(o.id)) },
                label = { Text(s.planTitle) },
                leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
            )
        }

        // ---- सेवा पारी: who sits now and next, or a badge to add one ----
        SevaTodayPart(nav, o, canEdit)

        // ---- Places to stay ----
        Heading(s.yatraStays)
        if (o.stays.isEmpty()) Text(s.noPlacesYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
        o.stops().flatten().forEach { st ->
            val placed = st.rooms.sumOf { o.headcount(it.id) }
            val title = if (st.city.isNotBlank() || st.fromDate.isNotBlank()) st.name + " · " + stopTitle(s, st) else st.name
            Tile(Icons.Default.Hotel, title, s.stayLine(st.rooms.size, st.rooms.sumOf { it.capacity }, placed)) {
                nav.navigate(Routes.stay(o.id, st.id))
            }
        }

        // ---- Yatris ----
        val stillNeed = o.missingRoom().sumOf { it.count }
        Tile(Icons.Default.Group, s.yatris, if (hasStops(o)) s.missingRoomsLine(o.guests.sumOf { it.count }, stillNeed) else s.yatrisLine(o.guests.sumOf { it.count }, stillNeed), onYatris)

        // ---- Work, stage by stage ----
        if (stages.isNotEmpty()) Heading(s.yatraWork)
        stages.forEach { e -> StageRow(e) { nav.navigate(Routes.event(o.id, e.id)) } }
    }
}

/** यात्री: everyone on the yatra, with search, and where each one stays. Rooms are given and changed on the guests screen. */
@Composable
fun YatrisTab(nav: NavController, o: Occasion, canEdit: Boolean) {
    val s = S
    var query by rememberSaveable { mutableStateOf("") }
    var noRoomOnly by rememberSaveable { mutableStateOf(false) }
    // Shown: one group, or the yatris one person referred ("" for everybody).
    var set by rememberSaveable { mutableStateOf("") }
    // With stops: everyone still missing a room at some stop.
    val waiting = o.missingRoom()
    val own = remember(o) { Groups.own(o) }
    val referred = remember(o) { Groups.referred(o) }
    val shownSet = (own + referred).firstOrNull { it.key == set }
    val base = (if (noRoomOnly) waiting else o.guests).filter { shownSet == null || it.id in shownSet.ids }
    val q = query.trim()
    val list = base.filter {
        Stays.matches(it, query) || (q.isNotBlank() && (it.from.contains(q, ignoreCase = true) || it.through.contains(q, ignoreCase = true) || (it.no > 0 && it.no.toString() == q.removePrefix("#"))))
    }.sortedWith(compareBy({ if (it.no > 0) it.no else Int.MAX_VALUE }, { it.nameEn.ifBlank { it.name } }))
    // Short names for rides: "12779" rather than the whole name.
    val rideNames = Journeys.of(o).associate { e -> e.id to (e.journey?.number?.ifBlank { null } ?: e.name) }
    // Choosing several yatris, to put them in a group or give them all a duty.
    var picking by remember { mutableStateOf(false) }
    val chosen = remember { mutableStateListOf<String>() }
    var grouping by remember { mutableStateOf(false) }
    var giving by remember { mutableStateOf<List<String>?>(null) }
    fun toggle(id: String) { if (id in chosen) chosen.remove(id) else chosen.add(id) }
    fun keysOf(guests: List<Guest>) = guests.map { Links.of(o).key(it) }
    BackHandler(picking) { picking = false; chosen.clear() }

    var addingGroup by remember { mutableStateOf(false) }
    if (addingGroup) GroupEditor(o, null) { addingGroup = false }
    if (grouping) PutInGroupDialog(o, chosen.toList(), onDismiss = { grouping = false }) { grouping = false; picking = false; chosen.clear() }
    giving?.let { keys -> GiveDutyDialog(o, keys, onDismiss = { giving = null }) { giving = null; picking = false; chosen.clear() } }

    Column(Modifier.fillMaxSize()) {
    if (picking) Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.pickedYatris(chosen.size), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { list.forEach { if (it.id !in chosen) chosen.add(it.id) } }) { Text(s.pickAllShown(list.size)) }
                TextButton(onClick = { picking = false; chosen.clear() }) { Text(s.cancel) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(enabled = chosen.isNotEmpty(), onClick = { grouping = true }, modifier = Modifier.weight(1f)) { Text(s.putInGroup, maxLines = 1) }
                FilledTonalButton(enabled = chosen.isNotEmpty(), onClick = { giving = keysOf(o.guests.filter { it.id in chosen }) }, modifier = Modifier.weight(1f)) { Text(s.giveDuty, maxLines = 1) }
                FilledTonalButton(enabled = chosen.isNotEmpty(), onClick = { nav.navigate(Routes.sendDetails(o.id, Groups.keyFor(chosen))) }) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = s.sendDetails, tint = WhatsAppGreen)
                }
            }
        }
    }
    LazyColumn(
        Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "search") { SearchPill(query, { query = it }, s.searchYatris) }
        item(key = "chips") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !noRoomOnly, onClick = { noRoomOnly = false }, label = { Text(s.allYatrisChip(o.guests.sumOf { it.count })) })
                FilterChip(selected = noRoomOnly, onClick = { noRoomOnly = true }, label = { Text(if (hasStops(o)) s.roomStillNeededChip(waiting.sumOf { it.count }) else s.noRoomChip(waiting.sumOf { it.count })) })
                if (own.isNotEmpty()) SetMenu(s.groupsTitle, s.allGroupsFilter, own, set) { set = it }
                if (referred.isNotEmpty()) SetMenu(s.throughLabel, s.allReferred, referred, set) { set = it }
            }
        }
        // Groups: open them, or make one straight away.
        if (o.guests.isNotEmpty() && (canEdit || own.isNotEmpty())) item(key = "groups") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { nav.navigate(Routes.groups(o.id)) }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Group, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(s.groupsTitle + if (own.isNotEmpty()) " · ${own.size}" else "", maxLines = 1, fontWeight = FontWeight.Bold)
                }
                if (canEdit) FilledTonalButton(onClick = { addingGroup = true }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(s.newGroup, maxLines = 1, fontWeight = FontWeight.Bold)
                }
            }
        }
        item(key = "lists") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canEdit && !picking && o.guests.isNotEmpty()) AssistChip(
                    onClick = { picking = true },
                    label = { Text(s.pickYatris) },
                    leadingIcon = { Icon(Icons.Default.Checklist, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                )
                if (canEdit && !picking && shownSet != null && shownSet.guests.isNotEmpty()) {
                    AssistChip(
                        onClick = { giving = keysOf(shownSet.guests) },
                        label = { Text(shownSet.name + ": " + s.giveDuty) },
                        leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                    )
                    AssistChip(
                        onClick = { nav.navigate(Routes.sendDetails(o.id, shownSet.key)) },
                        label = { Text(shownSet.name + ": " + s.sendDetails) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = WhatsAppGreen) },
                        shape = RoundedCornerShape(12.dp),
                    )
                }
                if (canEdit) AssistChip(
                    onClick = { nav.navigate(Routes.charts(o.id)) },
                    label = { Text(s.chartsFill) },
                    leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                )
                if (canEdit || o.guests.any { it.kurta.isNotBlank() }) AssistChip(
                    onClick = { nav.navigate(Routes.kurta(o.id)) },
                    label = { Text(s.kurtaListTitle + " · " + o.guests.count { it.kurta.isNotBlank() }) },
                    leadingIcon = { Icon(Icons.Default.Checkroom, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
        if (canEdit && o.guests.isNotEmpty()) item(key = "manage") {
            FilledTonalButton(
                onClick = { nav.navigate(Routes.guests(o.id, if (noRoomOnly) "wait" else "all")) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.EditNote, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(s.roomsAndChanges, fontWeight = FontWeight.Bold)
            }
        }
        if (o.guests.isEmpty()) item(key = "empty") { EmptyState(s.noYatrisYet) }
        if (query.isNotBlank()) item(key = "found") {
            Text(if (list.isEmpty()) s.notFound else s.foundN(list.size), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        }
        items(list, key = { it.id }) { g ->
            val stays = stayLines(s, o, g)
            val missing = missingStops(o, g)
            Card(
                Modifier.fillMaxWidth().clickable { if (picking) toggle(g.id) else nav.navigate(Routes.yatri(o.id, g.id)) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (picking) Checkbox(checked = g.id in chosen, onCheckedChange = { toggle(g.id) })
                    Column(Modifier.weight(1f)) {
                        Text(
                            (if (g.no > 0) s.memberNo(g.no) + "  " else "") + g.name,
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        val extra = listOfNotNull(
                            g.gender.ifBlank { null }?.plus(if (g.age > 0) "${g.age}" else ""),
                            g.through.ifBlank { null },
                            g.from.ifBlank { null },
                            if (g.count > 1) s.peopleN(g.count) else null,
                            g.phone.ifBlank { null },
                        ).joinToString(" · ")
                        if (extra.isNotBlank()) Text(extra, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val inGroups = own.filter { g.id in it.ids }
                        if (inGroups.isNotEmpty()) Text("👥 " + inGroups.joinToString(" · ") { it.name }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        val seats = g.tickets.mapNotNull { t -> rideNames[t.rideId]?.let { it + ": " + s.ticketText(t) } }
                        if (seats.isNotEmpty()) Text("🚆 " + seats.joinToString(" · "), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        // Every stay in travel order, then the stops still without a room.
                        if (stays.isEmpty() && missing.isEmpty()) Text("🏨 " + s.noRoomYet, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                        stays.forEach { line ->
                            Text("🏨 $line", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                        }
                        missing.forEach { st ->
                            Text("⚠ " + s.noRoomAt(stopTitle(s, st)), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    }
}

/** A filter chip that opens a list of groups. */
@Composable
private fun SetMenu(title: String, all: String, sets: List<Groups.Set>, chosen: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val on = sets.firstOrNull { it.key == chosen }
    Box {
        FilterChip(
            selected = on != null,
            onClick = { open = true },
            label = { Text(on?.name ?: title, maxLines = 1) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text(all) }, onClick = { onPick(""); open = false })
            sets.forEach { g -> DropdownMenuItem(text = { Text(g.name + " · " + g.guests.size) }, onClick = { onPick(g.key); open = false }) }
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(top = 10.dp, start = 4.dp),
    )
}

@Composable
private fun Tile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, line: String, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, MaterialTheme.colorScheme.primary, 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RideRow(e: Event, onClick: () -> Unit) {
    val s = S
    val j = e.journey ?: return
    val food = e.duties.count { it.stopId.isNotBlank() }
    val line = listOfNotNull(
        e.localDate()?.let { Fmt.dateShort(it, s) },
        Dates.parseTime(e.time)?.let { Fmt.time(it, s) },
        if (food > 0) s.foodStops(food) else null,
    ).joinToString(" · ")
    Tile(if (j.mode == Journey.BUS) Icons.Default.DirectionsBus else Icons.Default.Train, e.name, line, onClick)
}

@Composable
private fun StageRow(e: Event, onClick: () -> Unit) {
    val done = e.duties.count { it.status == Duty.DONE }
    val total = e.duties.size
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(e.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$done / $total", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.outlineVariant)) {
                Box(
                    Modifier.fillMaxWidth(if (total == 0) 0f else done.toFloat() / total).fillMaxHeight().clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}
