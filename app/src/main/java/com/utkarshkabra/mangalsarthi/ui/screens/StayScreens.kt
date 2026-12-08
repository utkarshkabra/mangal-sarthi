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
 * Where guests stay: places (a hotel, a dharamshala, a relative's house), their rooms, and who is in each.
 * Organisers and collaborators can change everything and see guests' numbers; karyakartas can look.
 */

// ---------- Room status colours ----------

private enum class Fill { EMPTY, SPACE, FULL, OVER }

private fun fillOf(people: Int, capacity: Int): Fill = when {
    people == 0 -> Fill.EMPTY
    people > capacity -> Fill.OVER
    people == capacity -> Fill.FULL
    else -> Fill.SPACE
}

private val SpaceBg = Color(0xFFE3F1E4)
private val SpaceFg = Color(0xFF2E7D32)
private val FullBg = Color(0xFFFFF0CC)
private val FullFg = Color(0xFF8A5A00)

@Composable
private fun fillColors(f: Fill): Pair<Color, Color> = when (f) {
    Fill.SPACE -> SpaceBg to SpaceFg
    Fill.FULL -> FullBg to FullFg
    Fill.OVER -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    Fill.EMPTY -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurfaceVariant
}

/** A dashed outline, for empty rooms. */
private fun Modifier.dashed(color: Color, radius: Float): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
    )
}

private fun roomName(s: Strings, r: Room): String = s.roomLabel(r.name, Stays.isNumberLike(r.name))

private fun stayPeople(o: Occasion, st: Stay): Int = st.rooms.sumOf { o.headcount(it.id) }
private fun stayCapacity(st: Stay): Int = st.rooms.sumOf { it.capacity }

/** Digits typed for a number: a mobile becomes 10 digits, a landline stays as typed. */
private fun cleanPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length >= 10 && Phones.isValid(Phones.normalize(digits))) Phones.normalize(digits) else digits
}

// ---------- The overview, inside the व्यवस्था tab ----------

@Composable
fun StayOverview(nav: NavController, o: Occasion, canEdit: Boolean, makePdf: PdfMaker) {
    val s = S
    var addingPlace by remember { mutableStateOf(false) }
    val rooms = o.stays.flatMap { it.rooms }
    val people = rooms.sumOf { o.headcount(it.id) }
    val capacity = rooms.sumOf { it.capacity }
    val fills = rooms.map { fillOf(o.headcount(it.id), it.capacity) }
    val waiting = o.waitingGuests()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (o.stays.isNotEmpty()) item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.stayTotal, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(s.staySummary(o.stays.size, rooms.size), style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$people", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = if (people > capacity) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(" " + s.ofPeople(capacity), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 5.dp))
                        }
                    }
                    LinearProgressIndicator(
                        progress = { if (capacity == 0) 0f else (people.toFloat() / capacity).coerceAtMost(1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = if (people > capacity) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (capacity > people) StatPill(s.spacesFree(capacity - people), Fill.SPACE)
                        val space = fills.count { it == Fill.SPACE || it == Fill.EMPTY }
                        if (space > 0) StatPill(s.roomsWithSpace(space), Fill.SPACE)
                        val full = fills.count { it == Fill.FULL }
                        if (full > 0) StatPill(s.roomsFull(full), Fill.FULL)
                        val over = fills.count { it == Fill.OVER }
                        if (over > 0) StatPill(s.roomsOver(over), Fill.OVER)
                    }
                }
            }
        }
        if (waiting.isNotEmpty()) item {
            Card(
                Modifier.clickable { nav.navigate(Routes.guests(o.id, "wait")) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FullBg),
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = FullFg)
                    Spacer(Modifier.width(10.dp))
                    Text(s.unplaced(waiting.size), color = FullFg, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = FullFg)
                }
            }
        }
        if (canEdit) item { ImportCard { nav.navigate(Routes.importList(o.id, "-")) } }
        if (o.guests.isNotEmpty()) item {
            // Opens the search screen: who is staying where.
            Surface(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).clickable { nav.navigate(Routes.guests(o.id, "all")) },
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(50),
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(10.dp))
                    Text(s.searchGuests, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (o.stays.isEmpty()) item { EmptyState(s.noStays) }
        items(o.stays, key = { it.id }) { st -> PlaceCard(nav, o, st) }
        if (o.stays.any { it.rooms.isNotEmpty() }) item { Legend() }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (canEdit) Button(
                    onClick = { addingPlace = true },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(s.addPlace, fontWeight = FontWeight.Bold)
                }
                if (rooms.isNotEmpty()) OutlinedButton(
                    onClick = { makePdf(PlanPdf.Kind.ROOM_SLIPS, null) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(s.slipsPdf, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (canEdit && o.stays.isNotEmpty()) item {
            TextButton(onClick = { nav.navigate(Routes.addGuest(o.id, "-")) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(s.addWaitingGuest)
            }
        }
    }
    val newPlace = remember(addingPlace) { Stay(Ids.new(), "") }
    if (addingPlace) PlaceDialog(o, newPlace) { newId ->
        addingPlace = false
        if (newId != null) nav.navigate(Routes.stay(o.id, newId))
    }
}

/** "Add from a list": Excel, PDF, photo or pasted text. */
@Composable
private fun ImportCard(onClick: () -> Unit) {
    val s = S
    OutlinedCard(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Default.UploadFile, MaterialTheme.colorScheme.tertiary, 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.importList, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(s.importListHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StatPill(text: String, f: Fill) {
    val (bg, fg) = fillColors(f)
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(text, color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

@Composable
private fun PlaceCard(nav: NavController, o: Occasion, st: Stay) {
    val s = S
    val people = stayPeople(o, st)
    val cap = stayCapacity(st)
    Card(
        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.stay(o.id, st.id)) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Default.Hotel, MaterialTheme.colorScheme.primary, 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(st.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val line = listOf(st.address, s.roomsCount(st.rooms.size), st.inchargeName.takeIf { it.isNotBlank() }?.let { s.inchargeShort + ": " + it } ?: "")
                        .filter { it.isNotBlank() }.joinToString(" · ")
                    Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (st.rooms.isNotEmpty()) {
                    val (bg, fg) = fillColors(if (people > cap) Fill.OVER else if (people == cap) Fill.FULL else Fill.SPACE)
                    Surface(color = bg, shape = RoundedCornerShape(12.dp)) {
                        Text("$people/$cap", color = fg, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
            if (st.rooms.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                st.rooms.forEach { r -> RoomTile(o, r) { nav.navigate(Routes.room(o.id, st.id, r.id)) } }
            }
        }
    }
}

@Composable
private fun RoomTile(o: Occasion, r: Room, onClick: () -> Unit) {
    val n = o.headcount(r.id)
    val f = fillOf(n, r.capacity)
    val (bg, fg) = fillColors(f)
    Box(
        Modifier.widthIn(min = 58.dp).clip(RoundedCornerShape(10.dp)).background(bg)
            .then(if (f == Fill.EMPTY) Modifier.dashed(MaterialTheme.colorScheme.outline, 28f) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(r.name, fontWeight = FontWeight.Bold, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 90.dp))
            Text("$n/${r.capacity}", style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}

@Composable
private fun Legend() {
    val s = S
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
        listOf(Fill.SPACE to s.legendSpace, Fill.FULL to s.legendFull, Fill.OVER to s.legendOver, Fill.EMPTY to s.legendEmpty).forEach { (f, label) ->
            val (bg, _) = fillColors(f)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(bg)
                        .then(if (f == Fill.EMPTY) Modifier.dashed(MaterialTheme.colorScheme.outline, 8f) else Modifier),
                )
                Spacer(Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ---------- One place and its rooms ----------

@Composable
fun PlaceScreen(nav: NavController, occId: String, stayId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val st = o.stay(stayId) ?: run { LaunchedEffect(Unit) { nav.popBackStack() }; return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val makePdf = rememberPdfMaker(o)
    var editing by remember { mutableStateOf(false) }
    var addingRoom by remember { mutableStateOf(false) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val people = stayPeople(o, st)
    val cap = stayCapacity(st)
    val fills = st.rooms.associate { it.id to fillOf(o.headcount(it.id), it.capacity) }
    val shown = st.rooms.filter {
        when (filter) {
            1 -> fills[it.id] == Fill.SPACE || fills[it.id] == Fill.EMPTY
            2 -> fills[it.id] == Fill.FULL
            3 -> fills[it.id] == Fill.OVER
            else -> true
        }
    }

    Scaffold(
        topBar = {
            MsTopBar(st.name, subtitle = o.name, onBack = { nav.popBackStack() }) {
                if (canEdit) IconButton(onClick = { editing = true }) { Icon(Icons.Default.Edit, contentDescription = s.editPlace) }
            }
        },
        bottomBar = {
            if (st.rooms.isNotEmpty()) Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (canEdit) Button(
                        onClick = { sendPlaceList(context, s, o, st) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (Phones.isValid(st.inchargePhone)) s.sendListToIncharge else s.sendList, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { makePdf(PlanPdf.Kind.ROOM_SLIPS, "s:" + st.id) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(if (canEdit) 0.8f else 1f).height(48.dp),
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(s.slipsPdf, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (st.address.isNotBlank()) Text(st.address, style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$people", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = if (people > cap) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(" " + s.ofPeople(cap) + " · " + s.roomsCount(st.rooms.size), modifier = Modifier.padding(bottom = 4.dp))
                        }
                        if (st.inchargeName.isNotBlank() || st.inchargePhone.isNotBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Avatar(st.inchargeName.ifBlank { "?" }, st.id, 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(s.inchargeName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(st.inchargeName, fontWeight = FontWeight.SemiBold)
                                    if (st.inchargePhone.isNotBlank()) Text(Phones.pretty(st.inchargePhone), style = MaterialTheme.typography.bodySmall)
                                }
                                if (st.inchargePhone.isNotBlank()) {
                                    RoundAction(Icons.Default.Call, s.call, LeafGreen) { WhatsApp.call(context, st.inchargePhone) }
                                    Spacer(Modifier.width(8.dp))
                                    if (Phones.isValid(st.inchargePhone)) RoundAction(Icons.AutoMirrored.Filled.Chat, s.whatsApp, WhatsAppGreen) { WhatsApp.chat(context, st.inchargePhone, "") }
                                }
                            }
                        }
                        if (st.notes.isNotBlank()) Text(st.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (st.rooms.isNotEmpty()) item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountChip(s.filterAll, st.rooms.size, filter == 0) { filter = 0 }
                    val space = fills.values.count { it == Fill.SPACE || it == Fill.EMPTY }
                    if (space > 0) CountChip(s.filterSpace, space, filter == 1) { filter = if (filter == 1) 0 else 1 }
                    val full = fills.values.count { it == Fill.FULL }
                    if (full > 0) CountChip(s.filterFull, full, filter == 2) { filter = if (filter == 2) 0 else 2 }
                    val over = fills.values.count { it == Fill.OVER }
                    if (over > 0) CountChip(s.filterOver, over, filter == 3) { filter = if (filter == 3) 0 else 3 }
                }
            }
            if (st.rooms.isEmpty()) item { EmptyState(s.noRooms) }
            if (canEdit) item { ImportCard { nav.navigate(Routes.importList(o.id, st.id)) } }
            // Rooms grouped by floor, in the order they were added.
            val groups = shown.groupBy { it.floor.trim() }
            groups.forEach { (floor, list) ->
                if (floor.isNotBlank()) item(key = "floor-$floor") { SectionHeader(floor) }
                items(list, key = { it.id }) { r -> RoomRow(o, r, canEdit) { nav.navigate(Routes.room(o.id, st.id, r.id)) } }
            }
            if (canEdit) {
                item {
                    OutlinedButton(onClick = { addingRoom = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(s.addRoom)
                    }
                }
                item { BulkRooms(o, st) }
            }
        }
    }
    if (editing) PlaceDialog(o, st) { editing = false }
    val newRoom = remember(addingRoom) { Room(Ids.new(), "", capacity = st.rooms.lastOrNull()?.capacity ?: 2, floor = st.rooms.lastOrNull()?.floor ?: "") }
    if (addingRoom) RoomDialog(o, st.id, newRoom) { addingRoom = false }
}

@Composable
private fun RoomRow(o: Occasion, r: Room, canEdit: Boolean, onClick: () -> Unit) {
    val s = S
    val guests = o.guestsIn(r.id)
    val n = guests.sumOf { it.count }
    val f = fillOf(n, r.capacity)
    val (bg, fg) = fillColors(f)
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = if (f == Fill.OVER) BorderStroke(1.5.dp, MaterialTheme.colorScheme.error) else null,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)).background(bg)
                    .then(if (f == Fill.EMPTY) Modifier.dashed(MaterialTheme.colorScheme.outline, 30f) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(r.name, fontWeight = FontWeight.ExtraBold, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = if (r.name.length > 4) 13.sp else 17.sp)
                    Text("$n/${r.capacity}", style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (guests.isEmpty()) Text(s.legendEmpty, color = MaterialTheme.colorScheme.onSurfaceVariant)
                else Text(guests.joinToString(", ") { if (it.count > 1) "${it.name} (${it.count})" else it.name }, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val details = roomDetails(s, r)
                if (details.isNotBlank()) Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                when (f) {
                    Fill.OVER -> Text(s.overBy(n - r.capacity).substringBefore('.').substringBefore('।'), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                    Fill.SPACE -> Text(s.spaceLeft(r.capacity - n), style = MaterialTheme.typography.labelMedium, color = SpaceFg)
                    else -> {}
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun roomDetails(s: Strings, r: Room): String = buildList {
    addAll(r.features)
    if (r.beds > 0) add("${r.beds} ${s.beds}")
    if (r.mattresses > 0) add("${r.mattresses} ${s.mattresses}")
    if (r.notes.isNotBlank()) add(r.notes)
}.joinToString(" · ")

/** Add rooms 101 to 110 in one go. */
@Composable
private fun BulkRooms(o: Occasion, st: Stay) {
    val s = S
    var open by remember { mutableStateOf(st.rooms.isEmpty()) }
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var per by remember { mutableIntStateOf(2) }
    var floor by remember { mutableStateOf("") }
    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(s.addManyRooms, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(if (open) Icons.Default.Remove else Icons.Default.Add, contentDescription = null)
            }
            if (open) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(first, { first = it.filter(Char::isDigit).take(5) }, label = { Text(s.firstRoom) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(last, { last = it.filter(Char::isDigit).take(5) }, label = { Text(s.lastRoom) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.perRoom, modifier = Modifier.weight(1f))
                    Stepper(per, 1, 50) { per = it }
                }
                OutlinedTextField(floor, { floor = it }, label = { Text(s.floor + " " + s.ifYouLike) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                val a = first.toIntOrNull()
                val b = last.toIntOrNull()
                val ok = a != null && b != null && b >= a && b - a < 200
                Button(
                    onClick = {
                        Stays.addRange(o.id, st.id, a!!, b!!, per, floor.trim())
                        first = ""; last = ""
                    },
                    enabled = ok,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (ok) s.addNRooms(b!! - a!! + 1, a, b) else s.addRoom) }
            }
        }
    }
}

/** The list for the in-charge on WhatsApp: each room and who stays there. */
private fun sendPlaceList(context: Context, s: Strings, o: Occasion, st: Stay) {
    val text = buildString {
        append(s.placeListTitle(st.name, o.name))
        for (r in st.rooms) {
            val gs = o.guestsIn(r.id)
            append("\n\n*").append(roomName(s, r)).append("*  (").append(gs.sumOf { it.count }).append('/').append(r.capacity).append(')')
            if (gs.isEmpty()) append("\n").append(s.emptyRoom)
            gs.forEachIndexed { i, g ->
                append("\n").append(i + 1).append(". ").append(g.name)
                if (g.count > 1) append(" (").append(g.count).append(')')
                if (g.phone.isNotBlank()) append("  ").append(Phones.pretty(g.phone))
            }
        }
    }
    if (Phones.isValid(st.inchargePhone)) WhatsApp.chat(context, st.inchargePhone, text) else WhatsApp.share(context, text)
}

// ---------- One room ----------

@Composable
fun RoomScreen(nav: NavController, occId: String, stayId: String, roomId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val found = o.room(roomId)
    if (found == null) { LaunchedEffect(Unit) { nav.popBackStack() }; return }
    val (st, r) = found
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val makePdf = rememberPdfMaker(o)
    var editingRoom by remember { mutableStateOf(false) }
    var editingGuest by remember { mutableStateOf<Guest?>(null) }
    var moving by remember { mutableStateOf<Guest?>(null) }
    var sending by remember { mutableStateOf(false) }
    val guests = o.guestsIn(r.id)
    val n = guests.sumOf { it.count }

    Scaffold(
        topBar = {
            MsTopBar(roomName(s, r), subtitle = listOf(st.name, r.floor).filter { it.isNotBlank() }.joinToString(" · "), onBack = { nav.popBackStack() }) {
                if (canEdit) IconButton(onClick = { editingRoom = true }) { Icon(Icons.Default.Edit, contentDescription = s.edit) }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (canEdit) Button(
                        onClick = { nav.navigate(Routes.addGuest(o.id, r.id)) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(s.addGuest, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (canEdit && guests.any { Phones.isValid(it.phone) }) OutlinedButton(
                            onClick = { sending = true }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f),
                        ) { Text(s.sendRoomToAll, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        OutlinedButton(
                            onClick = { makePdf(PlanPdf.Kind.ROOM_SLIPS, "r:" + r.id) }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.thisRoomSlip, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                val f = fillOf(n, r.capacity)
                val (bg, fg) = fillColors(if (f == Fill.EMPTY) Fill.SPACE else f)
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = bg)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(s.howManyFit, style = MaterialTheme.typography.labelMedium, color = fg)
                                if (canEdit) Stepper(r.capacity, 1, 200) { Stays.upsertRoom(o.id, st.id, r.copy(capacity = it)) }
                                else Text("${r.capacity}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = fg)
                            }
                            Text("$n/${r.capacity}", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = fg)
                        }
                        when {
                            n > r.capacity -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.overBy(n - r.capacity), color = fg, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                            n < r.capacity -> Text(s.spaceLeft(r.capacity - n), color = fg, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            val details = roomDetails(s, r)
            if (details.isNotBlank() || canEdit) item {
                OutlinedCard(Modifier.fillMaxWidth().clickable(enabled = canEdit) { editingRoom = true }, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(s.roomDetails + " " + s.ifYouLike, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(details.ifBlank { "+ " + s.add }, fontWeight = if (details.isBlank()) FontWeight.Bold else FontWeight.Normal,
                            color = if (details.isBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            item { SectionHeader(s.stayingHere(guests.size, n)) }
            if (guests.isEmpty()) item { EmptyState(s.legendEmpty) }
            items(guests, key = { it.id }) { g ->
                GuestCard(o, g, canEdit, place = null,
                    onEdit = { editingGuest = g },
                    onMove = { moving = g },
                    onSend = { sendGuestRoom(context, s, o, g) },
                )
            }
        }
    }
    if (editingRoom) RoomDialog(o, st.id, r) { editingRoom = false }
    editingGuest?.let { g -> GuestDialog(o, g) { editingGuest = null } }
    moving?.let { g -> MoveGuest(o, g) { moving = null } }
    if (sending) SendEachDialog(o, guests) { sending = false }
}

/** One guest: name, number (organisers only), where from and when, with call, WhatsApp, move and the arrived tick. */
@Composable
private fun GuestCard(
    o: Occasion,
    g: Guest,
    canEdit: Boolean,
    place: String?,
    onEdit: () -> Unit,
    onMove: () -> Unit,
    onSend: () -> Unit,
    onOpen: (() -> Unit)? = null,
) {
    val s = S
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth().then(if (onOpen != null) Modifier.clickable(onClick = onOpen) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(g.name, g.id, 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(g.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val line = listOf(
                        if (canEdit && g.phone.isNotBlank()) Phones.pretty(g.phone) else "",
                        g.from.takeIf { it.isNotBlank() }?.let { s.fromPlace(it) } ?: "",
                    ).filter { it.isNotBlank() }.joinToString(" · ")
                    if (line.isNotBlank()) Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                    Text(s.peopleN(g.count), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
                if (canEdit) Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, contentDescription = null) }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem(text = { Text(s.editGuest) }, onClick = { menu = false; onEdit() })
                        if (g.roomId.isNotBlank()) DropdownMenuItem(text = { Text(s.backToWaiting) }, onClick = { menu = false; Stays.assign(o.id, listOf(g.id), "") })
                    }
                }
            }
            val dates = listOf(
                Dates.parseDate(g.arrive)?.let { s.arriveOn(Fmt.dateShort(it, s)) } ?: "",
                Dates.parseDate(g.leave)?.let { s.leaveOn(Fmt.dateShort(it, s)) } ?: "",
            ).filter { it.isNotBlank() }.joinToString(" · ")
            if (dates.isNotBlank()) Text(dates, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (place != null) Text(place, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold,
                color = if (g.roomId.isBlank() || o.room(g.roomId) == null) FullFg else MaterialTheme.colorScheme.secondary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canEdit && g.phone.isNotBlank()) RoundAction(Icons.Default.Call, s.call, LeafGreen, 36.dp) { WhatsApp.call(context, g.phone) }
                if (canEdit && Phones.isValid(g.phone) && o.room(g.roomId) != null) RoundAction(Icons.AutoMirrored.Filled.Chat, s.whatsApp, WhatsAppGreen, 36.dp, onSend)
                if (canEdit) AssistChip(
                    onClick = onMove,
                    label = { Text(if (o.room(g.roomId) == null) s.giveRoom else s.changeRoom) },
                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.weight(1f))
                if (o.room(g.roomId) != null) FilterChip(
                    selected = g.arrived,
                    onClick = { if (canEdit) Stays.setArrived(o.id, g.id, !g.arrived) },
                    enabled = canEdit || g.arrived,
                    label = { Text(s.arrivedTick) },
                    leadingIcon = if (g.arrived) { { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp)) } } else null,
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SpaceBg, selectedLabelColor = SpaceFg, selectedLeadingIconColor = SpaceFg),
                )
            }
        }
    }
}

private fun guestMessage(s: Strings, o: Occasion, g: Guest): String? {
    val (st, r) = o.room(g.roomId) ?: return null
    val more = buildString {
        if (st.address.isNotBlank()) append("\n📍 ").append(st.address)
        if (st.inchargeName.isNotBlank() || st.inchargePhone.isNotBlank()) append("\n").append(s.inchargeLine(st.inchargeName, Phones.pretty(st.inchargePhone)))
    }
    return s.guestRoomMessage(g.name, o.name, st.name, roomName(s, r), more)
}

private fun sendGuestRoom(context: Context, s: Strings, o: Occasion, g: Guest) {
    val text = guestMessage(s, o, g) ?: return
    WhatsApp.chat(context, g.phone, text)
}

/** WhatsApp can only open one chat at a time: one button per guest, ticked once sent. */
@Composable
private fun SendEachDialog(o: Occasion, guests: List<Guest>, onDismiss: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val sent = remember { mutableStateListOf<String>() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.sendRoomToAll) },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(guests.filter { Phones.isValid(it.phone) }, key = { it.id }) { g ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(g.name, g.id, 32.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(g.name, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (g.id in sent) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SpaceFg)
                        else RoundAction(Icons.AutoMirrored.Filled.Chat, s.whatsApp, WhatsAppGreen, 36.dp) {
                            sent += g.id
                            sendGuestRoom(context, s, o, g)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(s.done) } },
    )
}

// ---------- Choosing a room ----------

@Composable
private fun RoomPickerDialog(o: Occasion, current: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val s = S
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.chooseRoom) },
        text = {
            LazyColumn(Modifier.heightIn(max = 460.dp)) {
                o.stays.forEach { st ->
                    item(key = "h" + st.id) {
                        Text(st.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                    }
                    item(key = "g" + st.id) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            st.rooms.filter { it.id != current }.forEach { r -> RoomTile(o, r) { onPick(r.id) } }
                        }
                    }
                }
                if (o.stays.none { it.rooms.isNotEmpty() }) item { Text(s.noStaysForSlips) }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

/** Choose a room for a guest; if someone is already there, move in beside them or swap places with one of them. */
@Composable
private fun MoveGuest(o: Occasion, g: Guest, onDone: () -> Unit) {
    val s = S
    var target by remember { mutableStateOf<String?>(null) }
    val t = target
    if (t == null) {
        RoomPickerDialog(o, current = g.roomId, onDismiss = onDone) { picked ->
            if (o.guestsIn(picked).isEmpty()) {
                Stays.assign(o.id, listOf(g.id), picked)
                onDone()
            } else {
                target = picked
            }
        }
        return
    }
    val found = o.room(t)
    if (found == null) { onDone(); return }
    val (st, r) = found
    val others = o.guestsIn(t)
    val after = o.headcount(t) + g.count
    val hasRoom = o.room(g.roomId) != null
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(st.name + " · " + roomName(s, r)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (hasRoom) Text(s.swapHelp, style = MaterialTheme.typography.bodyMedium)
                Text(
                    s.roomWillBe(after, r.capacity),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (after > r.capacity) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (hasRoom) others.forEach { other ->
                    OutlinedButton(
                        onClick = { Stays.swap(o.id, g.id, other.id); onDone() },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.swapWith(other.name), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { Stays.assign(o.id, listOf(g.id), t); onDone() }) { Text(s.moveTo(roomName(s, r))) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
}

/** Puts guests without a room into rooms with space, in list order, after showing who goes where. */
@Composable
private fun AutoFillDialog(o: Occasion, onDone: () -> Unit) {
    val s = S
    var only by remember { mutableStateOf<String?>(null) }
    val waiting = o.waitingGuests()
    val plan = remember(o, only) { Stays.autoFill(o, waiting.map { it.id }, only?.let { setOf(it) }) }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.autoFill) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.autoFillHelp, style = MaterialTheme.typography.bodySmall)
                val withRooms = o.stays.filter { it.rooms.isNotEmpty() }
                if (withRooms.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = only == null, onClick = { only = null }, label = { Text(s.allPlaces) })
                    withRooms.forEach { st -> FilterChip(selected = only == st.id, onClick = { only = st.id }, label = { Text(st.name) }) }
                }
                if (plan.isEmpty()) Text(s.noFreeRooms, color = MaterialTheme.colorScheme.error)
                else Text(s.willFill(plan.size), fontWeight = FontWeight.Bold)
                val left = waiting.size - plan.size
                if (left > 0 && plan.isNotEmpty()) Text(s.noSpaceFor(left), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                LazyColumn(Modifier.heightIn(max = 280.dp)) {
                    items(plan.entries.toList(), key = { it.key }) { (gid, rid) ->
                        val g = o.guests.firstOrNull { it.id == gid }
                        val where = o.room(rid)
                        if (g != null && where != null) Row(Modifier.padding(vertical = 3.dp)) {
                            Text(g.name + if (g.count > 1) " (${g.count})" else "", modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("→ " + roomName(s, where.second), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = plan.isNotEmpty(), onClick = { Stays.assignMany(o.id, plan); onDone() }) { Text(s.fillNow) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
}

// ---------- Guests: search everyone, or the waiting list ----------

@Composable
fun GuestsScreen(nav: NavController, occId: String, mode: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val waitingOnly = mode == "wait"
    var query by rememberSaveable { mutableStateOf("") }
    var editingGuest by remember { mutableStateOf<Guest?>(null) }
    var moving by remember { mutableStateOf<Guest?>(null) }
    var filling by remember { mutableStateOf(false) }
    val base = if (waitingOnly) o.waitingGuests() else o.guests
    val anySpace = o.stays.any { st -> st.rooms.any { it.capacity > o.headcount(it.id) } }
    val list = base.filter { Stays.matches(it, query) }

    Scaffold(
        topBar = {
            MsTopBar(
                if (waitingOnly) s.waitingTitle else s.guestsTitle,
                subtitle = s.familiesPeople(base.size, base.sumOf { it.count }),
                onBack = { nav.popBackStack() },
            )
        },
        floatingActionButton = {
            if (canEdit) ExtendedFloatingActionButton(
                onClick = { nav.navigate(Routes.addGuest(o.id, "-")) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addWaitingGuest) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { SearchPill(query, { query = it }, s.searchGuests) }
            if (waitingOnly) item { Text(s.waitingHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (canEdit && o.waitingGuests().isNotEmpty() && anySpace) item {
                FilledTonalButton(onClick = { filling = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(s.autoFill, fontWeight = FontWeight.Bold)
                }
            }
            if (query.isNotBlank()) item { Text(if (list.isEmpty()) s.notFound else s.foundN(list.size), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary) }
            if (base.isEmpty() && waitingOnly) item { EmptyState(s.noneWaiting) }
            items(list, key = { it.id }) { g ->
                val where = o.room(g.roomId)
                val place = where?.let { (st, r) -> "🏨 " + st.name + " · " + roomName(s, r) } ?: s.waitingTitle
                GuestCard(o, g, canEdit, place = place,
                    onEdit = { editingGuest = g },
                    onMove = { moving = g },
                    onSend = { sendGuestRoom(context, s, o, g) },
                    onOpen = where?.let { (st, r) -> { nav.navigate(Routes.room(o.id, st.id, r.id)) } },
                )
            }
        }
    }
    editingGuest?.let { g -> GuestDialog(o, g) { editingGuest = null } }
    moving?.let { g -> MoveGuest(o, g) { moving = null } }
    if (filling) AutoFillDialog(o) { filling = false }
}

// ---------- Adding guests ----------

/** Add guests to a room (or to the waiting list when [roomId] is "-"): from those without a room, the People list, phone contacts, or typed. */
@Composable
fun AddGuestScreen(nav: NavController, occId: String, roomId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val target = o.room(roomId)
    val toRoom = target?.second?.id ?: ""
    val waiting = o.waitingGuests()
    var tab by rememberSaveable { mutableIntStateOf(if (target != null && waiting.isNotEmpty()) 0 else 1) }
    val pickedWaiting = remember { mutableStateListOf<String>() }
    val pickedPeople = remember { mutableStateListOf<String>() }
    val drafts = remember { mutableStateListOf<Guest>() }
    var query by remember { mutableStateOf("") }
    val total = pickedWaiting.size + pickedPeople.size + drafts.size
    val guestPhones = remember(o.guests) { o.guests.map { it.phone }.filter { it.isNotBlank() }.toSet() }

    val save = {
        val fresh = drafts.map { it.copy(roomId = toRoom) } +
            pickedPeople.mapNotNull { o.person(it) }.map { Stays.fromPerson(it).copy(roomId = toRoom) }
        if (fresh.isNotEmpty()) Stays.upsertGuests(o.id, fresh)
        if (pickedWaiting.isNotEmpty() && toRoom.isNotBlank()) Stays.assign(o.id, pickedWaiting.toList(), toRoom)
        nav.popBackStack()
        Unit
    }

    Scaffold(
        topBar = {
            MsTopBar(
                target?.let { (_, r) -> s.addToRoom(roomName(s, r)) } ?: s.addWaitingGuest,
                subtitle = target?.first?.name ?: o.name,
                onBack = { nav.popBackStack() },
            )
        },
        bottomBar = { SaveBar(s.addNGuests(total), enabled = total > 0, onSave = save) },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            val tabs = buildList {
                if (target != null) add(0 to s.tabWaiting(waiting.size))
                add(1 to s.tabFromPeople)
                add(2 to s.orTypeName.replaceFirstChar { it.uppercase() })
            }
            TabRow(selectedTabIndex = tabs.indexOfFirst { it.first == tab }.coerceAtLeast(0)) {
                tabs.forEach { (id, label) ->
                    Tab(selected = tab == id, onClick = { tab = id }, text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                }
            }
            when (tab) {
                0 -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
                    if (waiting.isEmpty()) item { EmptyState(s.noneWaiting) }
                    items(waiting, key = { it.id }) { g ->
                        PickRow(g.name, g.id, listOf(s.peopleN(g.count), g.from).filter { it.isNotBlank() }.joinToString(" · "), g.id in pickedWaiting) {
                            if (g.id in pickedWaiting) pickedWaiting.remove(g.id) else pickedWaiting.add(g.id)
                        }
                    }
                }
                1 -> Column(Modifier.fillMaxSize()) {
                    SearchPill(query, { query = it }, s.search, Modifier.padding(12.dp))
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 12.dp)) {
                        items(o.people.filter { HindiNames.matches(it, query) }.sortedBy { it.name }, key = { it.id }) { p ->
                            val already = p.phone.isNotBlank() && p.phone in guestPhones
                            PickRow(p.name, p.id, if (already) s.guestsTitle + " ✓" else Phones.pretty(p.phone), p.id in pickedPeople || already, enabled = !already) {
                                if (p.id in pickedPeople) pickedPeople.remove(p.id) else pickedPeople.add(p.id)
                            }
                        }
                    }
                }
                else -> NewGuestForm(o, drafts)
            }
        }
    }
}

@Composable
private fun PickRow(name: String, key: String, sub: String, checked: Boolean, enabled: Boolean = true, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onToggle).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(name, key, 36.dp, muted = !enabled)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Checkbox(checked = checked, onCheckedChange = { onToggle() }, enabled = enabled)
    }
}

/** Phone contacts (one at a time, no permission needed) or a typed name, with how many people come. */
@Composable
private fun NewGuestForm(o: Occasion, drafts: MutableList<Guest>) {
    val s = S
    val context = LocalContext.current
    var pickingMany by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var count by remember { mutableIntStateOf(1) }
    var more by remember { mutableStateOf(false) }
    var from by remember { mutableStateOf("") }
    var arrive by remember { mutableStateOf("") }
    var leave by remember { mutableStateOf("") }
    val pickContact = rememberSystemContactPicker { c -> drafts.add(Stays.fromContact(c.name, c.phone)) }
    // Many contacts at once needs permission to read contacts; without it, one at a time.
    val askPermission = rememberContactsPermission { granted -> if (granted) pickingMany = true else pickContact() }
    LazyColumn(Modifier.fillMaxSize().imePadding(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Button(
                onClick = { if (hasContactsPermission(context)) pickingMany = true else askPermission() },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Default.GroupAdd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(s.manyContacts)
            }
        }
        item {
            OutlinedButton(onClick = pickContact, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Icon(Icons.Default.Contacts, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(s.fromPhoneContacts)
            }
        }
        item { Text(s.orTypeName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)) }
        item { OutlinedTextField(name, { name = it }, label = { Text(s.guestName) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item {
            OutlinedTextField(phone, { phone = it }, label = { Text(s.mobile + " " + s.ifYouLike) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.howMany, modifier = Modifier.weight(1f))
                Stepper(count, 1, 50) { count = it }
            }
        }
        item {
            TextButton(onClick = { more = !more }) { Text(s.moreInfo) }
        }
        if (more) {
            item { OutlinedTextField(from, { from = it }, label = { Text(s.fromWhere) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            item { DateField(s.arriveDate, arrive) { arrive = it } }
            item { DateField(s.leaveDate, leave) { leave = it } }
        }
        item {
            Button(
                onClick = {
                    val p = HindiNames.newPerson(name.trim(), cleanPhone(phone))
                    drafts.add(Guest(Ids.new(), p.name, nameEn = p.nameEn, phone = p.phone, count = count, from = from.trim(), arrive = arrive, leave = leave))
                    name = ""; phone = ""; count = 1; from = ""; arrive = ""; leave = ""
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(s.add)
            }
        }
        items(drafts.toList(), key = { it.id }) { g ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(g.name, g.id, 32.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(g.name, fontWeight = FontWeight.SemiBold)
                    Text(listOf(Phones.pretty(g.phone), s.peopleN(g.count)).filter { it.isNotBlank() }.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                }
                // How many people come with this guest.
                Stepper(g.count, 1, 50) { c -> val i = drafts.indexOfFirst { it.id == g.id }; if (i >= 0) drafts[i] = g.copy(count = c) }
                IconButton(onClick = { drafts.removeAll { it.id == g.id } }) { Icon(Icons.Default.Remove, contentDescription = s.delete) }
            }
        }
    }
    if (pickingMany) {
        val taken = (o.guests.map { it.phone } + drafts.map { it.phone }).filter { it.isNotBlank() }.toSet()
        ContactPickerDialog(o, already = taken, onDismiss = { pickingMany = false }) { chosen ->
            drafts.addAll(chosen.map { Stays.fromContact(it.name, it.phone) })
            pickingMany = false
        }
    }
}

// ---------- Small pieces ----------

@Composable
internal fun Stepper(value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onClick = { if (value > min) onChange(value - 1) }, enabled = value > min, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Remove, contentDescription = null)
        }
        Text("$value", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.widthIn(min = 36.dp).padding(horizontal = 6.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        FilledTonalIconButton(onClick = { if (value < max) onChange(value + 1) }, enabled = value < max, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Add, contentDescription = null)
        }
    }
}

/** Add or change a place. Returns the new place's id (or null) through [onDone]. */
@Composable
private fun PlaceDialog(o: Occasion, initial: Stay, onDone: (String?) -> Unit) {
    val s = S
    val isNew = o.stay(initial.id) == null
    var name by remember { mutableStateOf(initial.name) }
    var address by remember { mutableStateOf(initial.address) }
    var inName by remember { mutableStateOf(initial.inchargeName) }
    var inPhone by remember { mutableStateOf(initial.inchargePhone) }
    var notes by remember { mutableStateOf(initial.notes) }
    var confirmDelete by remember { mutableStateOf(false) }
    val pickContact = rememberSystemContactPicker { c -> inName = HindiNames.newPerson(c.name, c.phone).name; inPhone = c.phone }
    AlertDialog(
        onDismissRequest = { onDone(null) },
        title = { Text(if (isNew) s.addPlace else s.editPlace) },
        text = {
            Column(Modifier.verticalScrollable(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.placeName) }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text(s.placeAddress + " " + s.ifYouLike) }, singleLine = true)
                OutlinedTextField(inName, { inName = it }, label = { Text(s.inchargeName) }, singleLine = true,
                    trailingIcon = { IconButton(onClick = pickContact) { Icon(Icons.Default.Contacts, contentDescription = s.fromPhoneContacts) } })
                OutlinedTextField(inPhone, { inPhone = it }, label = { Text(s.inchargeMobile) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(notes, { notes = it }, label = { Text(s.notes + " " + s.ifYouLike) })
                if (!isNew) TextButton(onClick = { confirmDelete = true }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                Stays.upsertStay(o.id, initial.copy(name = name.trim(), address = address.trim(), inchargeName = inName.trim(), inchargePhone = cleanPhone(inPhone), notes = notes.trim()))
                onDone(if (isNew) initial.id else null)
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = { onDone(null) }) { Text(s.cancel) } },
    )
    if (confirmDelete) ConfirmDelete(initial.name, onConfirm = { Stays.deleteStay(o.id, initial.id); onDone(null) }, onDismiss = { confirmDelete = false })
}

/** Add or change a room: its name and size, and optional details. */
@Composable
private fun RoomDialog(o: Occasion, stayId: String, initial: Room, onDone: () -> Unit) {
    val s = S
    val isNew = o.room(initial.id) == null
    var name by remember { mutableStateOf(initial.name) }
    var capacity by remember { mutableIntStateOf(initial.capacity) }
    var floor by remember { mutableStateOf(initial.floor) }
    val features = remember { mutableStateListOf<String>().apply { addAll(initial.features) } }
    var beds by remember { mutableIntStateOf(initial.beds) }
    var mattresses by remember { mutableIntStateOf(initial.mattresses) }
    var notes by remember { mutableStateOf(initial.notes) }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(if (isNew) s.addRoom else roomName(s, initial)) },
        text = {
            Column(Modifier.verticalScrollable(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.roomName) }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.howManyFit, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Stepper(capacity, 1, 200) { capacity = it }
                }
                Text(s.roomDetails + " " + s.ifYouLike, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (s.roomFeatures + features.filter { it !in s.roomFeatures }).forEach { f ->
                        FilterChip(selected = f in features, onClick = { if (f in features) features.remove(f) else features.add(f) }, label = { Text(f) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.beds, modifier = Modifier.weight(1f))
                    Stepper(beds, 0, 50) { beds = it }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.mattresses, modifier = Modifier.weight(1f))
                    Stepper(mattresses, 0, 50) { mattresses = it }
                }
                OutlinedTextField(floor, { floor = it }, label = { Text(s.floor) }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text(s.notes) })
                if (!isNew) TextButton(onClick = { confirmDelete = true }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                Stays.upsertRoom(o.id, stayId, initial.copy(name = name.trim(), capacity = capacity, floor = floor.trim(), features = features.toList(), beds = beds, mattresses = mattresses, notes = notes.trim()))
                onDone()
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
    if (confirmDelete) ConfirmDelete(roomName(s, initial), onConfirm = { Stays.deleteRoom(o.id, stayId, initial.id); onDone() }, onDismiss = { confirmDelete = false })
}

/** Change a guest's name, number, how many come, from where and dates. */
@Composable
private fun GuestDialog(o: Occasion, initial: Guest, onDone: () -> Unit) {
    val s = S
    var name by remember { mutableStateOf(initial.name) }
    var phone by remember { mutableStateOf(initial.phone) }
    var count by remember { mutableIntStateOf(initial.count) }
    var from by remember { mutableStateOf(initial.from) }
    var arrive by remember { mutableStateOf(initial.arrive) }
    var leave by remember { mutableStateOf(initial.leave) }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.editGuest) },
        text = {
            Column(Modifier.verticalScrollable(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.guestName) }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(s.mobile) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.howMany, modifier = Modifier.weight(1f))
                    Stepper(count, 1, 50) { count = it }
                }
                OutlinedTextField(from, { from = it }, label = { Text(s.fromWhere) }, singleLine = true)
                DateField(s.arriveDate, arrive) { arrive = it }
                DateField(s.leaveDate, leave) { leave = it }
                TextButton(onClick = { confirmDelete = true }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                // A new Hindi name gets a fresh English spelling for search.
                val en = if (name.trim() == initial.name) initial.nameEn else HindiNames.newPerson(name.trim(), "").nameEn
                Stays.upsertGuests(o.id, listOf(initial.copy(name = name.trim(), nameEn = en, phone = cleanPhone(phone), count = count, from = from.trim(), arrive = arrive, leave = leave)))
                onDone()
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
    if (confirmDelete) ConfirmDelete(initial.name, onConfirm = { Stays.deleteGuest(o.id, initial.id); onDone() }, onDismiss = { confirmDelete = false })
}

@Composable
private fun Modifier.verticalScrollable(): Modifier = this.verticalScroll(rememberScrollState())
