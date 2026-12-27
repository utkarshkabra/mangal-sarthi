@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Groups
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Journey
import com.utkarshkabra.mangalsarthi.data.Journeys
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.data.Ticket
import com.utkarshkabra.mangalsarthi.data.Yatris
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.PutInGroupDialog
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion

/** One yatri: number, group, phone, their seat on every train and bus, their room, and their kurta. */
@Composable
fun YatriScreen(nav: NavController, occId: String, guestId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val g = o.guests.firstOrNull { it.id == guestId } ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    var editing by remember { mutableStateOf(false) }
    var seatFor by remember { mutableStateOf<Event?>(null) }
    // A room for one leg of the yatra: the room picker shows only the hotels of that stop.
    var roomFor by remember { mutableStateOf<com.utkarshkabra.mangalsarthi.data.Stay?>(null) }
    var roomAnywhere by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var grouping by remember { mutableStateOf(false) }
    val rides = Journeys.of(o)
    val stays = o.roomsOf(g)

    Scaffold(
        topBar = {
            MsTopBar(
                g.name,
                subtitle = listOfNotNull(if (g.no > 0) s.memberNo(g.no) else null, g.nameEn.ifBlank { null }).joinToString(" · "),
                onBack = { nav.popBackStack() },
                actions = {
                    if (canEdit) IconButton(onClick = { editing = true }) { Icon(Icons.Default.Edit, contentDescription = s.editYatri) }
                    if (canEdit) IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, contentDescription = s.delete) }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // ---- who ----
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val who = listOfNotNull(
                        when (g.gender) { "M" -> s.genderMale; "F" -> s.genderFemale; else -> null },
                        if (g.age > 0) s.ageYears(g.age) else null,
                        if (g.count > 1) s.peopleN(g.count) else null,
                        g.from.ifBlank { null },
                    )
                    if (who.isNotEmpty()) Text(who.joinToString(" · "), style = MaterialTheme.typography.bodyLarge)
                    if (g.through.isNotBlank()) Text(s.throughLabel + ": " + g.through, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    val groups = Groups.of(o, g)
                    if (groups.isNotEmpty() || canEdit) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        groups.forEach { t -> AssistChip(onClick = { nav.navigate(Routes.group(o.id, "g:" + t.id)) }, label = { Text("👥 " + t.name) }) }
                        if (canEdit) AssistChip(onClick = { grouping = true }, label = { Text("+ " + s.putInGroup) })
                    }
                    if (g.tags.isNotEmpty()) Text(g.tags.joinToString(" · "), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    if (g.aadhaar4.isNotBlank()) Text(s.aadhaarShown(g.aadhaar4), style = MaterialTheme.typography.bodyMedium)
                    if (g.phone.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Phones.pretty(g.phone), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { WhatsApp.call(context, g.phone) }) { Icon(Icons.Default.Call, contentDescription = s.call) }
                        if (Phones.isValid(g.phone)) IconButton(onClick = { WhatsApp.chat(context, g.phone, "") }) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = s.whatsApp)
                        }
                    }
                }
            }

            // ---- all of it on WhatsApp ----
            if (canEdit) Button(
                onClick = { nav.navigate(Routes.sendDetails(o.id, Groups.keyFor(listOf(g.id)))) },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen), shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(s.sendDetails, fontWeight = FontWeight.Bold)
            }

            // ---- seats ----
            Text(s.seatsTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            if (rides.isEmpty()) Text(s.noRidesShort, color = MaterialTheme.colorScheme.onSurfaceVariant)
            rides.forEach { e ->
                val t = g.ticket(e.id)
                Line(
                    if (e.journey?.mode == Journey.BUS) Icons.Default.DirectionsBus else Icons.Default.Train,
                    e.name,
                    t?.let { s.ticketText(it) + if (it.self) " · " + s.selfBooked else "" } ?: s.noTicket,
                    strong = t?.seated == true,
                ) { if (canEdit) seatFor = e else nav.navigate(Routes.coaches(o.id, e.id)) }
            }

            // ---- where they stay: every stop in travel order, and stops still without a room ----
            Text(if (hasStops(o)) s.staysTitle else s.roomTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            val missing = missingStops(o, g)
            if (stays.isEmpty() && missing.isEmpty()) Line(Icons.Default.Hotel, s.noRoomYet, if (canEdit) s.giveRoom else s.roomsAndChanges, strong = false) {
                if (canEdit) roomAnywhere = true else nav.navigate(Routes.guests(o.id, "wait"))
            }
            stays.forEach { (st, r) ->
                Line(
                    Icons.Default.Hotel,
                    listOf(st.name, if (st.city.isNotBlank() || st.fromDate.isNotBlank()) stopTitle(s, st) else "").filter { it.isNotBlank() }.joinToString(" · "),
                    s.roomLabel(r.name, Stays.isNumberLike(r.name)),
                    strong = true,
                ) { nav.navigate(Routes.room(o.id, st.id, r.id)) }
            }
            missing.forEach { st ->
                Line(Icons.Default.Hotel, stopTitle(s, st), if (canEdit) s.giveRoom else s.noRoomAt(stopName(st)), strong = false) {
                    if (canEdit) roomFor = st else nav.navigate(Routes.guests(o.id, "wait:" + st.id))
                }
            }

            // ---- सेवा पारी turns ----
            YatriSevaSection(nav, o, g)

            // ---- kurta ----
            Text(s.kurtaTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            KurtaPicker(g, canEdit) { size, given -> Yatris.update(o.id, g.id) { it.copy(kurta = size, kurtaGiven = given) } }
        }
    }
    if (grouping) PutInGroupDialog(o, listOf(g.id), onDismiss = { grouping = false }) { grouping = false }
    roomFor?.let { st -> MoveGuest(o, g, at = st) { roomFor = null } }
    if (roomAnywhere) MoveGuest(o, g) { roomAnywhere = false }
    if (editing) YatriDialog(g, onDelete = { editing = false; confirmDelete = true }) { changed -> changed?.let { c -> Yatris.update(o.id, g.id) { c } }; editing = false }
    if (confirmDelete) ConfirmDelete(g.name, onConfirm = {
        confirmDelete = false
        Stays.deleteGuest(o.id, g.id)
        nav.popBackStack()
    }, onDismiss = { confirmDelete = false })
    seatFor?.let { e -> TicketDialog(e, g.ticket(e.id)) { result, clear ->
        if (clear) Yatris.setTicket(o.id, g.id, e.id, null) else if (result != null) Yatris.setTicket(o.id, g.id, e.id, result)
        seatFor = null
    } }
}

@Composable
private fun Line(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, line: String, strong: Boolean, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(line, style = MaterialTheme.typography.titleMedium, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private val KURTA_SIZES = listOf("S", "M", "L", "XL", "XXL", "3XL", "4XL")

/** Kurta: on the list or not, its size, and whether it has been given. */
@Composable
fun KurtaPicker(g: Guest, canEdit: Boolean, onChange: (String, Boolean) -> Unit) {
    val s = S
    var custom by remember(g.id) { mutableStateOf(if (g.kurta in KURTA_SIZES || g.kurta == Ticket.KURTA_NO_SIZE) "" else g.kurta) }
    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (g.kurta.isBlank()) {
                Text(s.notOnKurtaList, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (canEdit) TextButton(onClick = { onChange(Ticket.KURTA_NO_SIZE, false) }) { Text(s.addToKurtaList) }
                return@Column
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KURTA_SIZES.forEach { size ->
                    FilterChip(selected = g.kurta == size, onClick = { if (canEdit) onChange(size, g.kurtaGiven) }, label = { Text(size) })
                }
            }
            if (canEdit) OutlinedTextField(
                custom, { custom = it.uppercase().take(6) },
                label = { Text(s.kurtaSize + " (40, 42…)") }, singleLine = true,
                trailingIcon = { TextButton(enabled = custom.isNotBlank(), onClick = { onChange(custom.trim(), g.kurtaGiven) }) { Text(s.save) } },
                modifier = Modifier.fillMaxWidth(),
            )
            if (g.kurta == Ticket.KURTA_NO_SIZE) Text(s.kurtaNoSize, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth().clickable(enabled = canEdit) { onChange(g.kurta, !g.kurtaGiven) }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = g.kurtaGiven, onCheckedChange = if (canEdit) { v: Boolean -> onChange(g.kurta, v) } else null)
                Text(s.kurtaGiven, style = MaterialTheme.typography.bodyLarge)
            }
            if (canEdit) TextButton(onClick = { onChange("", false) }) { Text(s.removeFromKurtaList, color = MaterialTheme.colorScheme.error) }
        }
    }
}

/** Name, member number, mobile, M/F, age and group. Null when cancelled. */
@Composable
private fun YatriDialog(g: Guest, onDelete: () -> Unit, onDone: (Guest?) -> Unit) {
    val s = S
    var en by remember { mutableStateOf(g.nameEn.ifBlank { g.name }) }
    var no by remember { mutableStateOf(if (g.no > 0) g.no.toString() else "") }
    var phone by remember { mutableStateOf(g.phone) }
    var gender by remember { mutableStateOf(g.gender) }
    var age by remember { mutableStateOf(if (g.age > 0) g.age.toString() else "") }
    var through by remember { mutableStateOf(g.through) }
    var aadhaar by remember { mutableStateOf(g.aadhaar4) }
    AlertDialog(
        onDismissRequest = { onDone(null) },
        title = { Text(s.editYatri) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(en, { en = it }, label = { Text(s.nameLabel) }, singleLine = true)
                OutlinedTextField(no, { no = it.filter(Char::isDigit).take(4) }, label = { Text(s.memberNoLabel) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(phone, { phone = it }, label = { Text(s.mobile) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gender == "M", onClick = { gender = if (gender == "M") "" else "M" }, label = { Text(s.genderMale) })
                    FilterChip(selected = gender == "F", onClick = { gender = if (gender == "F") "" else "F" }, label = { Text(s.genderFemale) })
                }
                OutlinedTextField(age, { age = it.filter(Char::isDigit).take(3) }, label = { Text(s.ageLabel) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(through, { through = it }, label = { Text(s.throughLabel) }, singleLine = true)
                OutlinedTextField(
                    aadhaar, { aadhaar = Guest.aadhaarLast4(it) },
                    label = { Text(s.aadhaarLabel) },
                    supportingText = { Text(s.aadhaarHelp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                TextButton(onClick = onDelete) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = en.isNotBlank(), onClick = {
                val nameChanged = en.trim() != g.nameEn.ifBlank { g.name }
                val hindi = if (nameChanged) HindiNames.newPerson(en.trim(), g.phone).name else g.name
                onDone(g.copy(
                    name = hindi,
                    nameEn = if (nameChanged) en.trim() else g.nameEn,
                    no = no.toIntOrNull() ?: 0,
                    phone = if (phone.isBlank()) "" else Phones.normalize(phone),
                    gender = gender,
                    age = age.toIntOrNull() ?: 0,
                    through = through.trim(),
                    aadhaar4 = Guest.aadhaarLast4(aadhaar),
                ))
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = { onDone(null) }) { Text(s.cancel) } },
    )
}

/** A seat on one ride: status, coach, berth, berth type, number or place, self-booked, PNR. */
@Composable
fun TicketDialog(ride: Event, initial: Ticket?, onDone: (Ticket?, Boolean) -> Unit) {
    val s = S
    var status by remember { mutableStateOf(initial?.status ?: Ticket.SEAT) }
    var coach by remember { mutableStateOf(initial?.coach.orEmpty()) }
    var berth by remember { mutableStateOf(initial?.berth.orEmpty()) }
    var type by remember { mutableStateOf(initial?.type.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var self by remember { mutableStateOf(initial?.self ?: false) }
    var pnr by remember { mutableStateOf(initial?.pnr.orEmpty()) }
    AlertDialog(
        onDismissRequest = { onDone(null, false) },
        title = { Text(ride.name) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.statusLabel2, style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(Ticket.SEAT, Ticket.RAC, Ticket.WL, Ticket.CNF, Ticket.NA, Ticket.OWN, Ticket.BUS, Ticket.NO).forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(s.statusName(st)) })
                    }
                }
                if (status == Ticket.SEAT) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(coach, { coach = it.uppercase().take(4) }, label = { Text(s.coachLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(berth, { berth = it.filter(Char::isDigit).take(3) }, label = { Text(s.berthLabel) }, singleLine = true,
                            modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                    Text(s.berthType, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Ticket.TYPES.forEach { ty -> FilterChip(selected = type == ty, onClick = { type = if (type == ty) "" else ty }, label = { Text(ty) }) }
                    }
                }
                if (status in setOf(Ticket.RAC, Ticket.WL, Ticket.OWN, Ticket.NA)) {
                    OutlinedTextField(note, { note = it }, label = { Text(s.numberOrPlace) }, singleLine = true)
                }
                Row(Modifier.fillMaxWidth().clickable { self = !self }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = self, onCheckedChange = { self = it })
                    Text(s.selfBooked)
                }
                OutlinedTextField(pnr, { pnr = it.filter(Char::isDigit).take(10) }, label = { Text(s.pnrLabel) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                if (initial != null) TextButton(onClick = { onDone(null, true) }) { Text(s.clearTicket, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val seat = status == Ticket.SEAT
                onDone(Ticket(
                    rideId = ride.id,
                    coach = if (seat) coach.trim() else "",
                    berth = if (seat) berth.trim() else "",
                    type = if (seat) type else "",
                    status = if (seat && coach.isBlank()) Ticket.NA else status,
                    note = if (seat) "" else note.trim(),
                    self = self,
                    pnr = pnr,
                ), false)
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = { onDone(null, false) }) { Text(s.cancel) } },
    )
}
