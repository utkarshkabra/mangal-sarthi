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

// Guest screens of the ठहरना tab (split out of StayScreens.kt to keep each file a manageable size).

@Composable
fun GuestsScreen(nav: NavController, occId: String, mode: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val waitingOnly = mode == "wait" || mode.startsWith("wait:")
    // "wait:<place id>": without a room at that place's stop of the yatra.
    val stopOf = if (mode.startsWith("wait:")) o.stay(mode.removePrefix("wait:")) else null
    var query by rememberSaveable { mutableStateOf("") }
    var editingGuest by remember { mutableStateOf<Guest?>(null) }
    var moving by remember { mutableStateOf<Guest?>(null) }
    var filling by remember { mutableStateOf(false) }
    val base = when {
        stopOf != null -> o.waitingFor(stopOf)
        waitingOnly -> o.missingRoom()
        else -> o.guests
    }
    val anySpace = (if (stopOf != null) o.stays.filter { it.clashesWith(stopOf) } else o.stays).any { st -> st.rooms.any { it.capacity > o.headcount(it.id) } }
    val list = base.filter { Stays.matches(it, query) }

    Scaffold(
        topBar = {
            MsTopBar(
                if (stopOf != null) s.waitingAt(stopTitle(s, stopOf)) else if (waitingOnly) s.waitingTitle else s.guestsTitle,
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
            if (canEdit && (if (waitingOnly) base else o.missingRoom()).isNotEmpty() && anySpace) item {
                FilledTonalButton(onClick = { filling = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(s.autoFill, fontWeight = FontWeight.Bold)
                }
            }
            if (query.isNotBlank()) item { Text(if (list.isEmpty()) s.notFound else s.foundN(list.size), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary) }
            if (base.isEmpty() && waitingOnly) item { EmptyState(s.noneWaiting) }
            items(list, key = { it.id }) { g ->
                val where = o.roomsOf(g).firstOrNull()
                val lines = stayLines(s, o, g).map { "🏨 $it" } + missingStops(o, g).map { "⚠ " + s.noRoomAt(stopTitle(s, it)) }
                val place = lines.joinToString("\n").ifBlank { s.waitingTitle }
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
    moving?.let { g -> MoveGuest(o, g, at = stopOf) { moving = null } }
    if (filling) AutoFillDialog(o, stopOf) { filling = false }
}

// ---------- Adding guests ----------

/** Add guests to a room (or to the waiting list when [roomId] is "-"): from those without a room, the People list, phone contacts, or typed. */
@Composable
fun AddGuestScreen(nav: NavController, occId: String, roomId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val target = o.room(roomId)
    val toRoom = target?.second?.id ?: ""
    val waiting = target?.let { o.waitingFor(it.first) } ?: o.waitingGuests()
    var tab by rememberSaveable { mutableIntStateOf(if (target != null && waiting.isNotEmpty()) 0 else 1) }
    val pickedWaiting = remember { mutableStateListOf<String>() }
    val pickedPeople = remember { mutableStateListOf<String>() }
    val drafts = remember { mutableStateListOf<Guest>() }
    var query by remember { mutableStateOf("") }
    var waitQuery by remember { mutableStateOf("") }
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
                    if (waiting.isNotEmpty()) item { SearchPill(waitQuery, { waitQuery = it }, s.search, Modifier.padding(bottom = 8.dp)) }
                    if (waiting.isEmpty()) item { EmptyState(s.noneWaiting) }
                    val q = waitQuery.trim()
                    items(waiting.filter { Stays.matches(it, waitQuery) || (q.isNotBlank() && (it.from.contains(q, true) || it.through.contains(q, true) || (it.no > 0 && it.no.toString() == q.removePrefix("#")))) }, key = { it.id }) { g ->
                        PickRow(g.name, g.id, listOf(s.peopleN(g.count), g.from).filter { it.isNotBlank() }.joinToString(" · "), g.id in pickedWaiting) {
                            if (g.id in pickedWaiting) pickedWaiting.remove(g.id) else pickedWaiting.add(g.id)
                        }
                    }
                }
                1 -> Column(Modifier.fillMaxSize()) {
                    SearchPill(query, { query = it }, s.search, Modifier.padding(12.dp))
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 12.dp)) {
                        items(o.people.filter { HindiNames.matches(it, query) }.sortedBy { it.name }, key = { it.id }) { p ->
                            val asGuest = if (p.phone.isBlank()) null else o.guests.firstOrNull { it.phone == p.phone }
                            if (asGuest != null && target != null) {
                                // Already a yatri: pick them to give this room (another stop's room stays, the same stop's moves).
                                val here = o.roomsOf(asGuest).any { it.second.id == toRoom }
                                val where = stayLines(s, o, asGuest).joinToString(" · ").ifBlank { s.noRoomShort }
                                PickRow(p.name, p.id, if (here) s.inThisRoom else where, here || asGuest.id in pickedWaiting, enabled = !here) {
                                    if (asGuest.id in pickedWaiting) pickedWaiting.remove(asGuest.id) else pickedWaiting.add(asGuest.id)
                                }
                            } else {
                                val already = asGuest != null
                                PickRow(p.name, p.id, if (already) s.guestsTitle + " ✓" else Phones.pretty(p.phone), p.id in pickedPeople || already, enabled = !already) {
                                    if (p.id in pickedPeople) pickedPeople.remove(p.id) else pickedPeople.add(p.id)
                                }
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
internal fun PlaceDialog(o: Occasion, initial: Stay, onDone: (String?) -> Unit) {
    val s = S
    val isNew = o.stay(initial.id) == null
    var name by remember { mutableStateOf(initial.name) }
    var address by remember { mutableStateOf(initial.address) }
    var inName by remember { mutableStateOf(initial.inchargeName) }
    var inPhone by remember { mutableStateOf(initial.inchargePhone) }
    var notes by remember { mutableStateOf(initial.notes) }
    var city by remember { mutableStateOf(initial.city) }
    var fromDate by remember { mutableStateOf(initial.fromDate) }
    var toDate by remember { mutableStateOf(initial.toDate) }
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
                // A yatra's stops; a wedding's hotels need no city or dates.
                if (isYatra(o) || initial.city.isNotBlank() || initial.fromDate.isNotBlank())
                    StopFields(o, city, fromDate, toDate, onCity = { city = it }, onDates = { a, b -> fromDate = a; toDate = b })
                if (!isNew) TextButton(onClick = { confirmDelete = true }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                // A leaving day before the first night is dropped rather than saved wrong.
                val leave = toDate.takeIf { d -> Dates.parseDate(fromDate)?.let { a -> Dates.parseDate(d)?.isAfter(a) } ?: true }.orEmpty()
                Stays.upsertStay(o.id, initial.copy(name = name.trim(), address = address.trim(), inchargeName = inName.trim(), inchargePhone = cleanPhone(inPhone), notes = notes.trim(),
                    city = city.trim(), fromDate = fromDate, toDate = leave))
                onDone(if (isNew) initial.id else null)
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = { onDone(null) }) { Text(s.cancel) } },
    )
    if (confirmDelete) ConfirmDelete(initial.name, onConfirm = { Stays.deleteStay(o.id, initial.id); onDone(null) }, onDismiss = { confirmDelete = false })
}

/** Add or change a room: its name and size, and optional details. */
@Composable
internal fun RoomDialog(o: Occasion, stayId: String, initial: Room, onDone: () -> Unit) {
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
internal fun GuestDialog(o: Occasion, initial: Guest, onDone: () -> Unit) {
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
