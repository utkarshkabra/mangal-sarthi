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
import com.utkarshkabra.mangalsarthi.ui.components.StayListDialog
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

internal enum class Fill { EMPTY, SPACE, FULL, OVER }

internal fun fillOf(people: Int, capacity: Int): Fill = when {
    people == 0 -> Fill.EMPTY
    people > capacity -> Fill.OVER
    people == capacity -> Fill.FULL
    else -> Fill.SPACE
}

internal val SpaceBg = Color(0xFFE3F1E4)
internal val SpaceFg = Color(0xFF2E7D32)
internal val FullBg = Color(0xFFFFF0CC)
internal val FullFg = Color(0xFF8A5A00)

@Composable
internal fun fillColors(f: Fill): Pair<Color, Color> = when (f) {
    Fill.SPACE -> SpaceBg to SpaceFg
    Fill.FULL -> FullBg to FullFg
    Fill.OVER -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    Fill.EMPTY -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurfaceVariant
}

/** A dashed outline, for empty rooms. */
internal fun Modifier.dashed(color: Color, radius: Float): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
    )
}

internal fun roomName(s: Strings, r: Room): String = s.roomLabel(r.name, Stays.isNumberLike(r.name))

private fun stayPeople(o: Occasion, st: Stay): Int = st.rooms.sumOf { o.headcount(it.id) }
private fun stayCapacity(st: Stay): Int = st.rooms.sumOf { it.capacity }

/** Digits typed for a number: a mobile becomes 10 digits, a landline stays as typed. */
internal fun cleanPhone(raw: String): String {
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
    val stops = o.stops()
    val byStop = hasStops(o)
    var listing by remember { mutableStateOf(false) }
    if (listing) StayListDialog(o, onDismiss = { listing = false }) { choice -> listing = false; makePdf(PlanPdf.Kind.STAY_LIST, choice) }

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
        if (waiting.isNotEmpty() && !byStop) item {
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
        if (rooms.size > 1) item { RoomSortRow(rooms) }
        if (byStop) stops.forEachIndexed { i, stop ->
            item(key = "stop-" + stop.first().id) { StopHeader(nav, o, stop, stops.take(i), canEdit) }
            items(stop, key = { it.id }) { st -> PlaceCard(nav, o, st) }
        } else items(o.stays, key = { it.id }) { st -> PlaceCard(nav, o, st) }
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
        // Everyone in one list, city by city (the slips are one per room).
        if (rooms.isNotEmpty()) item {
            OutlinedButton(onClick = { listing = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(s.stayListPdf, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    val line = listOf(if (hasStops(o)) "" else stopDates(s, st), st.address, s.roomsCount(st.rooms.size), st.inchargeName.takeIf { it.isNotBlank() }?.let { s.inchargeShort + ": " + it } ?: "")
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
                RoomSorting.sorted(o, st.rooms).forEach { r -> RoomTile(o, r) { nav.navigate(Routes.room(o.id, st.id, r.id)) } }
            }
        }
    }
}

@Composable
internal fun RoomTile(o: Occasion, r: Room, onClick: () -> Unit) {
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
    var listing by remember { mutableStateOf(false) }
    if (listing) StayListDialog(o, hotel = st, onDismiss = { listing = false }) { choice -> listing = false; makePdf(PlanPdf.Kind.STAY_LIST, choice) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val people = stayPeople(o, st)
    val cap = stayCapacity(st)
    val fills = st.rooms.associate { it.id to fillOf(o.headcount(it.id), it.capacity) }
    val shown = RoomSorting.sorted(o, st.rooms).filter {
        when (filter) {
            1 -> fills[it.id] == Fill.SPACE || fills[it.id] == Fill.EMPTY
            2 -> fills[it.id] == Fill.FULL
            3 -> fills[it.id] == Fill.OVER
            else -> true
        }
    }

    Scaffold(
        topBar = {
            MsTopBar(st.name, subtitle = if (st.city.isNotBlank() || st.fromDate.isNotBlank()) stopTitle(s, st) else o.name, onBack = { nav.popBackStack() }) {
                if (canEdit) IconButton(onClick = { editing = true }) { Icon(Icons.Default.Edit, contentDescription = s.editPlace) }
            }
        },
        bottomBar = {
            if (st.rooms.isNotEmpty()) Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                TextButton(onClick = { listing = true }, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.stayListPdf, fontWeight = FontWeight.Bold)
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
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
            if (hasStops(o) && st.rooms.isNotEmpty()) item {
                val stops = o.stops()
                val i = stops.indexOfFirst { stop -> stop.any { it.id == st.id } }
                if (i >= 0) StopHeader(nav, o, stops[i], stops.take(i), canEdit)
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
            if (st.rooms.size > 1) item { RoomSortRow(st.rooms) }
            if (st.rooms.isEmpty()) item { EmptyState(s.noRooms) }
            if (canEdit) item { ImportCard { nav.navigate(Routes.importList(o.id, st.id)) } }
            // Rooms under their floor headings when sorted by number or floor; otherwise one list in the chosen order.
            val groups = if (RoomSorting.groupByFloor(RoomSorting.mode)) shown.groupBy { it.floor.trim() } else mapOf("" to shown)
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

internal fun roomDetails(s: Strings, r: Room): String = buildList {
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
                    onSend = { sendGuestRoom(context, s, o, g, st) },
                    at = st,
                )
            }
        }
    }
    if (editingRoom) RoomDialog(o, st.id, r) { editingRoom = false }
    editingGuest?.let { g -> GuestDialog(o, g) { editingGuest = null } }
    moving?.let { g -> MoveGuest(o, g, at = st) { moving = null } }
    if (sending) SendEachDialog(o, guests, st) { sending = false }
}

/** One guest: name, number (organisers only), where from and when, with call, WhatsApp, move and the arrived tick. */
@Composable
internal fun GuestCard(
    o: Occasion,
    g: Guest,
    canEdit: Boolean,
    place: String?,
    onEdit: () -> Unit,
    onMove: () -> Unit,
    onSend: () -> Unit,
    onOpen: (() -> Unit)? = null,
    /** The place this card is shown under (a room's screen): "remove from room" takes them out there only. */
    at: Stay? = null,
) {
    val s = S
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    val rooms = o.roomsOf(g)
    val hasRoom = if (at != null) o.roomAt(g, at) != null else rooms.isNotEmpty()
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
                        val from = at ?: rooms.singleOrNull()?.first
                        if (from != null && o.roomAt(g, from) != null) DropdownMenuItem(text = { Text(s.backToWaiting) }, onClick = { menu = false; Stays.unassign(o.id, g.id, from.id) })
                    }
                }
            }
            val dates = listOf(
                Dates.parseDate(g.arrive)?.let { s.arriveOn(Fmt.dateShort(it, s)) } ?: "",
                Dates.parseDate(g.leave)?.let { s.leaveOn(Fmt.dateShort(it, s)) } ?: "",
            ).filter { it.isNotBlank() }.joinToString(" · ")
            if (dates.isNotBlank()) Text(dates, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (place != null) Text(place, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold,
                color = if (rooms.isEmpty() || missingStops(o, g).isNotEmpty()) FullFg else MaterialTheme.colorScheme.secondary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canEdit && g.phone.isNotBlank()) RoundAction(Icons.Default.Call, s.call, LeafGreen, 36.dp) { WhatsApp.call(context, g.phone) }
                if (canEdit && Phones.isValid(g.phone) && hasRoom) RoundAction(Icons.AutoMirrored.Filled.Chat, s.whatsApp, WhatsAppGreen, 36.dp, onSend)
                if (canEdit) AssistChip(
                    onClick = onMove,
                    label = { Text(if (!hasRoom || (at == null && missingStops(o, g).isNotEmpty())) s.giveRoom else s.changeRoom) },
                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.weight(1f))
                if (hasRoom) FilterChip(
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

/** Their room at the stop of [at], or (no stop given) the first room with every other stop listed after it. */
private fun guestMessage(s: Strings, o: Occasion, g: Guest, at: Stay?): String? {
    val all = o.roomsOf(g)
    val (st, r) = (if (at != null) o.roomAt(g, at) else all.firstOrNull()) ?: return null
    val many = hasStops(o)
    val more = buildString {
        if (st.address.isNotBlank()) append("\n📍 ").append(st.address)
        if (st.inchargeName.isNotBlank() || st.inchargePhone.isNotBlank()) append("\n").append(s.inchargeLine(st.inchargeName, Phones.pretty(st.inchargePhone)))
        if (at == null) for ((st2, r2) in all.drop(1)) {
            append("\n\n🏨 *").append(st2.name).append("*")
            if (many) append(" (").append(stopTitle(s, st2)).append(")")
            append("\n🚪 *").append(roomName(s, r2)).append("*")
            if (st2.address.isNotBlank()) append("\n📍 ").append(st2.address)
        }
    }
    val place = if (many) st.name + " (" + stopTitle(s, st) + ")" else st.name
    return s.guestRoomMessage(g.name, o.name, place, roomName(s, r), more)
}

internal fun sendGuestRoom(context: Context, s: Strings, o: Occasion, g: Guest, at: Stay? = null) {
    val text = guestMessage(s, o, g, at) ?: return
    WhatsApp.chat(context, g.phone, text)
}

/** WhatsApp can only open one chat at a time: one button per guest, ticked once sent. */
@Composable
private fun SendEachDialog(o: Occasion, guests: List<Guest>, at: Stay, onDismiss: () -> Unit) {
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
                            sendGuestRoom(context, s, o, g, at)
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
private fun RoomPickerDialog(o: Occasion, current: Set<String>, onDismiss: () -> Unit, onlyAt: Stay? = null, onPick: (String) -> Unit) {
    val s = S
    // Only the hotels of one stop when [onlyAt] is given (a room for that leg of the yatra).
    val places = o.stops().flatten().filter { onlyAt == null || it.clashesWith(onlyAt) }
    val byStop = hasStops(o) && onlyAt == null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (onlyAt != null && hasStops(o)) s.chooseRoomAt(stopTitle(s, onlyAt)) else s.chooseRoom) },
        text = {
            LazyColumn(Modifier.heightIn(max = 460.dp)) {
                places.forEachIndexed { i, st ->
                    val newStop = byStop && (i == 0 || places[i - 1].stopKey() != st.stopKey())
                    if (newStop) item(key = "p" + st.id) {
                        Text(stopTitle(s, st), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 14.dp))
                    }
                    item(key = "h" + st.id) {
                        Text(st.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                    }
                    item(key = "g" + st.id) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            st.rooms.filter { it.id !in current }.forEach { r -> RoomTile(o, r) { onPick(r.id) } }
                        }
                    }
                }
                if (places.none { it.rooms.isNotEmpty() }) item { Text(s.noStaysForSlips) }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

/**
 * Choose a room for a guest; if someone is already there, move in beside them or swap places with one of them.
 * With [at], only rooms at that stop are offered.
 */
@Composable
internal fun MoveGuest(o: Occasion, g: Guest, at: Stay? = null, onDone: () -> Unit) {
    val s = S
    var target by remember { mutableStateOf<String?>(null) }
    val t = target
    if (t == null) {
        RoomPickerDialog(o, current = o.roomsOf(g).map { it.second.id }.toSet(), onDismiss = onDone, onlyAt = at) { picked ->
            // An empty room: moved there at that stop, or (another stop) the room is added to theirs.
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
    // Swapping makes sense only with a room at this same stop.
    val hasRoom = o.roomAt(g, st) != null
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(st.name + " · " + roomName(s, r)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (hasRoom) Text(s.swapHelp, style = MaterialTheme.typography.bodyMedium)
                else if (o.roomsOf(g).isNotEmpty()) Text(s.addsRoomHelp, style = MaterialTheme.typography.bodyMedium)
                Text(
                    s.roomWillBe(after, r.capacity),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (after > r.capacity) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (hasRoom) others.forEach { other ->
                    OutlinedButton(
                        onClick = { Stays.swap(o.id, g.id, other.id, t); onDone() },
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
            TextButton(onClick = { Stays.assign(o.id, listOf(g.id), t); onDone() }) {
                Text(if (!hasRoom && o.roomsOf(g).isNotEmpty()) s.addsRoom(roomName(s, r)) else s.moveTo(roomName(s, r)))
            }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
}

/** Puts guests without a room into rooms with space, in list order, after showing who goes where. */
@Composable
internal fun AutoFillDialog(o: Occasion, stopOf: Stay? = null, onDone: () -> Unit) {
    val s = S
    var only by remember { mutableStateOf<String?>(null) }
    // With stops, rooms are filled one stop at a time: the given one, or the first that still needs rooms.
    val stops = o.stops().filter { stop -> stop.any { it.rooms.isNotEmpty() } }
    var stopIndex by remember {
        mutableIntStateOf(
            stopOf?.let { st -> stops.indexOfFirst { stop -> stop.any { it.id == st.id } } }?.takeIf { it >= 0 }
                ?: stops.indexOfFirst { stop -> o.waitingFor(stop.first()).isNotEmpty() }.coerceAtLeast(0),
        )
    }
    val stop = if (stops.size > 1) stops.getOrNull(stopIndex) else null
    val waiting = if (stop != null) o.waitingFor(stop.first()) else o.waitingGuests()
    val placeIds = only?.let { setOf(it) } ?: stop?.map { it.id }?.toSet()
    val plan = remember(o, only, stopIndex) { Stays.autoFill(o, waiting.map { it.id }, placeIds) }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.autoFill) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.autoFillHelp, style = MaterialTheme.typography.bodySmall)
                if (stops.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    stops.forEachIndexed { i, st ->
                        FilterChip(selected = i == stopIndex, onClick = { stopIndex = i; only = null }, label = { Text(stopTitle(s, st.first()), maxLines = 1) })
                    }
                }
                val withRooms = (stop ?: o.stays).filter { it.rooms.isNotEmpty() }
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
