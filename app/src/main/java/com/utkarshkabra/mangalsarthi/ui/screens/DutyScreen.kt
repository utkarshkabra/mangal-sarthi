package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.firstReminderShort
import com.utkarshkabra.mangalsarthi.i18n.minutesText
import com.utkarshkabra.mangalsarthi.i18n.noOneYet
import com.utkarshkabra.mangalsarthi.i18n.readyCount
import com.utkarshkabra.mangalsarthi.i18n.remindAllOnWa
import com.utkarshkabra.mangalsarthi.i18n.reminderChoices
import com.utkarshkabra.mangalsarthi.i18n.reminderFromOccasion
import com.utkarshkabra.mangalsarthi.i18n.reminderLabel
import com.utkarshkabra.mangalsarthi.i18n.reminderOwn
import com.utkarshkabra.mangalsarthi.i18n.reminderSummary
import com.utkarshkabra.mangalsarthi.i18n.reminderWhereHelp
import com.utkarshkabra.mangalsarthi.i18n.samagri
import com.utkarshkabra.mangalsarthi.i18n.saveAndShare
import com.utkarshkabra.mangalsarthi.i18n.secondReminderShort
import com.utkarshkabra.mangalsarthi.i18n.sendToPerson
import com.utkarshkabra.mangalsarthi.i18n.tapWhenReady
import com.utkarshkabra.mangalsarthi.i18n.tickedBy
import com.utkarshkabra.mangalsarthi.i18n.useOccasionSetting
import com.utkarshkabra.mangalsarthi.i18n.whoWillDoIt
import com.utkarshkabra.mangalsarthi.i18n.karyakartaHeading
import com.utkarshkabra.mangalsarthi.i18n.yatrisHeading
import com.utkarshkabra.mangalsarthi.share.Messages
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.Avatar
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.DutyTripBlock
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.IconLine
import com.utkarshkabra.mangalsarthi.ui.components.LoudRow
import com.utkarshkabra.mangalsarthi.ui.components.MemberLine
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.Pill
import com.utkarshkabra.mangalsarthi.ui.components.RoundAction
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.components.TimeField
import com.utkarshkabra.mangalsarthi.ui.components.WarnPill
import com.utkarshkabra.mangalsarthi.ui.components.eventLook
import com.utkarshkabra.mangalsarthi.ui.components.rememberLeaveGuard
import com.utkarshkabra.mangalsarthi.ui.components.rememberMemberTicks
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import com.utkarshkabra.mangalsarthi.ui.theme.Maroon
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
import com.utkarshkabra.mangalsarthi.ui.theme.skinBrush

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DutyScreen(nav: NavController, occId: String, eventId: String, dutyId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: return
    val event = o.events.firstOrNull { it.id == eventId } ?: return
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val existing = event.duties.firstOrNull { it.id == dutyId }
    val newId = remember { Ids.new() }
    val base = existing ?: Duty(id = newId, title = "", date = event.date.ifBlank { Dates.fmt(java.time.LocalDate.now()) })

    var title by rememberSaveable(base.id) { mutableStateOf(base.title) }
    var date by rememberSaveable(base.id) { mutableStateOf(base.date) }
    var repeat by rememberSaveable(base.id) { mutableStateOf(base.endDate.isNotBlank()) }
    var endDate by rememberSaveable(base.id) { mutableStateOf(base.endDate.ifBlank { base.date }) }
    var time by rememberSaveable(base.id) { mutableStateOf(base.time) }
    var venue by rememberSaveable(base.id) { mutableStateOf(base.venue) }
    var family by rememberSaveable(base.id) { mutableStateOf(base.family) }
    var notes by rememberSaveable(base.id) { mutableStateOf(base.notes) }
    var r1 by rememberSaveable(base.id) { mutableStateOf(base.remindFirstMin) }
    var r2 by rememberSaveable(base.id) { mutableStateOf(base.remindSecondMin) }
    var editingReminders by remember { mutableStateOf(false) }
    val items = remember(base.id) { mutableStateListOf<String>().apply { addAll(base.items) } }
    val team = remember(base.id) { mutableStateListOf<String>().apply { addAll(base.personIds) } }
    var newItem by remember { mutableStateOf("") }
    var picking by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    // Everyone first sees the duty itself; organisers tap the pencil to change it.
    var editing by rememberSaveable(base.id) { mutableStateOf(existing == null) }
    if (existing != null && !(canEdit && editing)) {
        DutyView(nav, o, event, existing, canEdit, profile.phone, onEdit = { editing = true })
        return
    }

    // Samagri typed in the box but not yet added with + is saved too.
    val pending = newItem.split(',', '\n').map { it.trim() }.filter { it.isNotBlank() }
    val allItems = items.toList() + pending
    val current = base.copy(
        title = title.trim(), date = date, endDate = if (repeat) endDate else "", time = time,
        venue = venue.trim(), family = family, notes = notes.trim(), items = allItems, personIds = team.toList(),
        remindFirstMin = r1, remindSecondMin = r2,
        done = base.done.filter { it in allItems },
    )
    val changed = existing == null || current != existing.copy(updatedAt = current.updatedAt)
    val canSave = title.isNotBlank()
    // A new, still empty duty can be left without asking.
    val dirty = canEdit && if (existing == null) title.isNotBlank() || allItems.isNotEmpty() || team.isNotEmpty() else changed

    fun save() {
        Repo.upsertDuty(o.id, event.id, current)
        items.clear(); items.addAll(allItems); newItem = ""
        if (existing != null) editing = false else nav.popBackStack()
    }
    val back = rememberLeaveGuard(dirty, canSave, onSave = { save() }) {
        if (existing != null) editing = false else nav.popBackStack()
    }
    // Phone's back button while editing with nothing changed: back to the read view, not out of the screen.
    BackHandler(enabled = existing != null && !dirty) { editing = false }

    Scaffold(
        bottomBar = {
            if (canEdit) {
                SaveBar(
                    s.save,
                    enabled = changed && canSave,
                    onSave = { save() },
                    leading = {
                        // Saves first if needed, then sends the duty as it now stands.
                        if (existing != null) RoundAction(Icons.AutoMirrored.Filled.Chat, s.saveAndShare, WhatsAppGreen, size = 50.dp) {
                            val toSend = if (changed && canSave) current.also { save() } else existing
                            WhatsApp.share(context, Messages.duty(o, event, toSend, s))
                        }
                    },
                )
            }
        },
        topBar = {
            MsTopBar(
                title = if (existing == null) s.newDuty else existing.title,
                subtitle = if (event.general) o.name else event.name,
                onBack = back,
                actions = {
                    if (existing != null) IconButton(onClick = { WhatsApp.share(context, Messages.duty(o, event, existing, s)) }) {
                        Icon(Icons.Default.Share, contentDescription = s.shareDuty)
                    }
                    if (canEdit && existing != null) IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = s.deleteDuty)
                    }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (canEdit) {
                OutlinedTextField(title, { title = it }, label = { Text(s.dutyTitle) }, modifier = Modifier.fillMaxWidth())
                DateField(s.date, date) { date = it; if (endDate < it) endDate = it }
                Row(Modifier.fillMaxWidth().clickable { repeat = !repeat }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(repeat, { repeat = it })
                    Text(s.repeatDaily, style = MaterialTheme.typography.bodyLarge)
                }
                if (repeat) DateField(s.repeatUntil, endDate) { endDate = it }
                TimeField(s.time, time) { time = it }
                ReminderRow(o, r1, r2, hasTime = time.isNotBlank() || (event.time.isNotBlank() && !repeat), canEdit = true) {
                    editingReminders = true
                }
                OutlinedTextField(venue, { venue = it }, label = { Text(s.venue + " " + s.optional) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (o.families.isNotEmpty()) {
                    Text(s.familySide, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = family.isBlank(), onClick = { family = "" }, label = { Text(s.bothSides) })
                        o.families.forEach { f -> FilterChip(selected = family == f, onClick = { family = f }, label = { Text(f) }) }
                    }
                }
            } else {
                ReadOnlyHeader(o, event, current)
                ReminderRow(o, r1, r2, hasTime = current.localTime() != null || (current.endDate.isBlank() && event.localTime() != null), canEdit = false) {}
            }

            // Team
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(s.team + " (${team.size})", Modifier.weight(1f))
                if (canEdit) OutlinedButton(onClick = { picking = true }) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null)
                    Text(" " + s.assignPeople)
                }
            }
            if (team.isEmpty()) Text(s.noOneAssigned, color = MaterialTheme.colorScheme.onSurfaceVariant)
            team.forEach { pid ->
                val p = o.person(pid) ?: return@forEach
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Row(Modifier.fillMaxWidth().padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                            Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            if (p.phone.isNotBlank()) Text(Phones.pretty(p.phone), style = MaterialTheme.typography.bodySmall)
                        }
                        if (p.phone.isNotBlank()) IconButton(onClick = { WhatsApp.call(context, p.phone) }) {
                            Icon(Icons.Default.Call, contentDescription = s.call, tint = LeafGreen)
                        }
                        if (canEdit) IconButton(onClick = { team.remove(pid) }) {
                            Icon(Icons.Default.Close, contentDescription = s.delete)
                        }
                    }
                }
            }

            // Items
            SectionHeader(s.itemsToArrange + if (items.isNotEmpty()) " (${items.size})" else "")
            items.forEachIndexed { i, item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("• $item", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    if (canEdit) IconButton(onClick = { items.removeAt(i) }) { Icon(Icons.Default.Close, contentDescription = s.delete) }
                }
            }
            if (canEdit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(newItem, { newItem = it }, label = { Text(s.addItem) }, singleLine = true, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        // Allow pasting several items separated by commas.
                        newItem.split(',', '\n').map { it.trim() }.filter { it.isNotBlank() }.forEach { items.add(it) }
                        newItem = ""
                    }, enabled = newItem.isNotBlank()) { Icon(Icons.Default.Add, contentDescription = s.add) }
                }
                OutlinedTextField(notes, { notes = it }, label = { Text(s.notes) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            } else if (notes.isNotBlank()) {
                Text("📝 $notes", style = MaterialTheme.typography.bodyLarge)
            }

            // Status to organiser
            if (existing != null && o.organizerPhone.isNotBlank() && o.organizerPhone != profile.phone) {
                HorizontalDivider()
                SectionHeader(s.sendStatus)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(s.statusDone, s.statusOnWay, s.statusNeedHelp).forEach { st ->
                        AssistChip(
                            onClick = {
                                Live.setDutyState(o.id, existing.id, st)
                                WhatsApp.chat(context, o.organizerPhone, Messages.status(existing, st, s))
                            },
                            label = { Text(st) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (editingReminders) {
        ReminderDialog(
            first = r1 ?: o.remindFirstMin,
            second = r2 ?: o.remindSecondMin,
            onDefault = { r1 = null; r2 = null; editingReminders = false },
            onDone = { a, b -> r1 = a; r2 = b; editingReminders = false },
            onDismiss = { editingReminders = false },
        )
    }
    if (picking) {
        PeoplePicker(o, team.toList(), onDone = { picked -> team.clear(); team.addAll(picked); picking = false }, onDismiss = { picking = false })
    }
    if (confirmDelete && existing != null) {
        ConfirmDelete(existing.title, onConfirm = {
            Repo.deleteDuty(o.id, event.id, existing.id)
            nav.popBackStack()
        }, onDismiss = { confirmDelete = false })
    }
}

/** When this duty's reminders come, and (for organisers) a button to change them for this duty only. */
@Composable
private fun ReminderRow(o: Occasion, r1: Int?, r2: Int?, hasTime: Boolean, canEdit: Boolean, onEdit: () -> Unit) {
    val s = S
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("⏰ " + s.reminderLabel, style = MaterialTheme.typography.labelLarge)
                if (hasTime) {
                    Text(s.reminderSummary(r1 ?: o.remindFirstMin, r2 ?: o.remindSecondMin), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (r1 == null && r2 == null) s.reminderFromOccasion else s.reminderOwn,
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(s.dateOnlyReminder, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (canEdit && hasTime) TextButton(onClick = onEdit) { Text(s.edit) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderDialog(first: Int, second: Int, onDefault: () -> Unit, onDone: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    val s = S
    var a by remember { mutableStateOf(first) }
    var b by remember { mutableStateOf(second) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.reminderLabel) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.firstReminderShort, style = MaterialTheme.typography.labelLarge)
                ReminderChoices(a) { a = it }
                Text(s.secondReminderShort, style = MaterialTheme.typography.labelLarge)
                ReminderChoices(b) { b = it }
                TextButton(onClick = onDefault) { Text(s.useOccasionSetting) }
                Text(s.reminderWhereHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = { onDone(a, b) }) { Text(s.done) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderChoices(value: Int, set: (Int) -> Unit) {
    val s = S
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (reminderChoices + value).distinct().sorted().forEach { m ->
            FilterChip(selected = value == m, onClick = { set(m) }, label = { Text(s.minutesText(m)) })
        }
    }
}

@Composable
private fun ReadOnlyHeader(o: Occasion, event: com.utkarshkabra.mangalsarthi.data.Event, d: Duty) {
    val s = S
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(d.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Maroon)
        if (!event.general) Text("🎉 " + event.name, style = MaterialTheme.typography.bodyLarge)
        Text("🕐 " + Fmt.dutyWhen(event, d, s), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
        val venue = d.venue.ifBlank { event.venue }
        if (venue.isNotBlank()) Text("📍 $venue", style = MaterialTheme.typography.bodyLarge)
        if (d.family.isNotBlank()) Tag(d.family)
        Text(o.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Who does a duty: karyakartas, and on a yatra the yatris too. A yatri picked here is added to the People list
 * (same name and number) the moment the choice is saved, so duties, reminders and WhatsApp work for them as usual.
 */
@Composable
private fun PeoplePicker(o: Occasion, selected: List<String>, onDone: (List<String>) -> Unit, onDismiss: () -> Unit) {
    val s = S
    var query by remember { mutableStateOf("") }
    val picked = remember { mutableStateListOf<String>().apply { addAll(selected) } }
    // Yatris who are not in the People list yet (matched by mobile, or by name when there is no mobile).
    val yatris = remember(o) {
        val phones = o.people.map { it.phone }.filter { it.isNotBlank() }.toSet()
        val names = o.people.map { it.name.trim() }.toSet()
        o.guests.filter { g -> if (g.phone.isNotBlank()) g.phone !in phones else g.name.trim() !in names }
            .distinctBy { it.phone.ifBlank { it.name.trim() } }
    }
    val list = o.people
        .filter { HindiNames.matches(it, query) }
        .sortedWith(compareByDescending<com.utkarshkabra.mangalsarthi.data.Person> { it.id in selected }.thenBy { it.name })
    val guestList = yatris.filter { Stays.matches(it, query) || (it.no > 0 && it.no.toString() == query.trim().removePrefix("#")) }
        .sortedWith(compareBy({ if (it.no > 0) it.no else Int.MAX_VALUE }, { it.name }))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.assignPeople + " (${picked.size})") },
        text = {
            Column {
                OutlinedTextField(query, { query = it }, placeholder = { Text(s.search) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                if (o.people.isEmpty() && yatris.isEmpty()) Text(s.noPeople)
                LazyColumn(Modifier.heightIn(max = 380.dp)) {
                    if (yatris.isNotEmpty() && list.isNotEmpty()) item(key = "h-people") { PickHeading(s.karyakartaHeading) }
                    items(list, key = { it.id }) { p ->
                        PickLine(p.name, Phones.pretty(p.phone), p.id in picked) { if (p.id in picked) picked.remove(p.id) else picked.add(p.id) }
                    }
                    if (guestList.isNotEmpty()) item(key = "h-yatris") { PickHeading(s.yatrisHeading) }
                    items(guestList, key = { "g:" + it.id }) { g ->
                        val key = "g:" + g.id
                        val sub = listOf(if (g.no > 0) "#${g.no}" else "", Phones.pretty(g.phone), g.through).filter { it.isNotBlank() }.joinToString(" · ")
                        PickLine(g.name, sub, key in picked) { if (key in picked) picked.remove(key) else picked.add(key) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // Yatris become people first, then the duty gets their new ids.
                val fresh = picked.filter { it.startsWith("g:") }.mapNotNull { key -> o.guests.firstOrNull { it.id == key.drop(2) } }
                    .map { g -> com.utkarshkabra.mangalsarthi.data.Person(Ids.new(), g.name, nameEn = g.nameEn, phone = g.phone) }
                if (fresh.isNotEmpty()) Repo.upsertPeople(o.id, fresh)
                onDone(picked.filter { !it.startsWith("g:") } + fresh.map { it.id })
            }) { Text(s.done) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

@Composable
private fun PickHeading(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
}

@Composable
private fun PickLine(name: String, sub: String, checked: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onToggle), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
        Column {
            Text(name, style = MaterialTheme.typography.bodyLarge)
            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(4.dp))
    }
}

/** What everyone sees first: the duty, who does it, the samagri to tick, and WhatsApp buttons. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DutyView(nav: NavController, o: Occasion, event: Event, d: Duty, canEdit: Boolean, myPhone: String, onEdit: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val me = o.personByPhone(myPhone)
    val mine = me != null && me.id in d.personIds
    val mayTick = canEdit || mine
    val team = d.personIds.mapNotNull { o.person(it) }
    var picking by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var ownTicks by remember(d.id) { mutableStateOf(if (canEdit) emptySet() else Prefs.ticks(d.id)) }
    // Organisers also see what the team ticked on their own phones (live plans).
    val memberTicks = if (canEdit) rememberMemberTicks(o, d) else emptyMap()
    val done = d.done.toSet() + ownTicks + memberTicks.keys
    val look = eventLook(event.name, MaterialTheme.colorScheme.primary)
    val hasTime = d.localTime() != null || (d.endDate.isBlank() && event.localTime() != null)
    val white = Color.White.copy(alpha = 0.92f)

    fun toggle(item: String) {
        if (canEdit) {
            Repo.upsertDuty(o.id, event.id, d.copy(done = if (item in d.done) d.done - item else d.done + item))
        } else {
            ownTicks = if (item in ownTicks) ownTicks - item else ownTicks + item
            Prefs.setTicks(d.id, ownTicks)
            Live.publishStatus(o.id)
        }
    }

    Scaffold(
        bottomBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Button(
                    onClick = { WhatsApp.share(context, Messages.duty(o, event, d, s)) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).height(50.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (canEdit) s.remindAllOnWa else s.shareDuty, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(bottom = pad.calculateBottomPadding()).verticalScroll(rememberScrollState())) {
            // ---- Coloured header ----
            Column(Modifier.fillMaxWidth().background(skinBrush()).statusBarsPadding().padding(bottom = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White) }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { WhatsApp.share(context, Messages.duty(o, event, d, s)) }) {
                        Icon(Icons.Default.Share, contentDescription = s.shareDuty, tint = Color.White)
                    }
                    if (canEdit) {
                        IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = s.edit, tint = Color.White) }
                        IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, contentDescription = s.deleteDuty, tint = Color.White) }
                    }
                }
                Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!event.general) Pill(event.name, Color.White.copy(alpha = 0.2f), Color.White, look.icon)
                    Text(d.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    IconLine(Icons.Default.Schedule, Fmt.dutyWhen(event, d, s), white)
                    val venue = d.venue.ifBlank { event.venue }
                    if (venue.isNotBlank()) IconLine(Icons.Default.Place, venue, white)
                    IconLine(
                        Icons.Default.NotificationsActive,
                        if (hasTime) s.reminderSummary(d.remindFirstMin ?: o.remindFirstMin, d.remindSecondMin ?: o.remindSecondMin) else s.dateOnlyReminder,
                        white,
                    )
                    if (d.family.isNotBlank()) Pill(d.family, Color.White.copy(alpha = 0.2f), Color.White)
                }
            }

            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DutyTripBlock(o, event, d, canEdit) { evId -> nav.navigate(Routes.ride(o.id, evId)) }
                LoudRow(o, event.id, d, canEdit, mine)

                // ---- Who will do it ----
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ViewLabel(s.whoWillDoIt + " · " + team.size, Modifier.weight(1f))
                    if (canEdit) TextButton(onClick = { picking = true }) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" " + s.assignPeople)
                    }
                }
                if (team.isEmpty()) WarnPill(s.noOneYet, Icons.Default.PersonAdd, if (canEdit) ({ picking = true }) else null)
                team.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p.name, p.id, 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            if (p.phone.isNotBlank()) Text(Phones.pretty(p.phone), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (canEdit) MemberLine(o, d, p)
                        }
                        if (p.phone.isNotBlank()) {
                            RoundAction(Icons.Default.Call, s.call, LeafGreen) { WhatsApp.call(context, p.phone) }
                            Spacer(Modifier.width(8.dp))
                            RoundAction(Icons.AutoMirrored.Filled.Chat, s.sendToPerson, WhatsAppGreen) {
                                WhatsApp.chat(context, p.phone, Messages.duty(o, event, d, s))
                            }
                        }
                    }
                }

                // ---- Samagri tick-list ----
                if (d.items.isNotEmpty()) {
                    val n = d.items.count { it in done }
                    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        ViewLabel(s.samagri, Modifier.weight(1f))
                        Text(
                            s.readyCount(n, d.items.size), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                            color = if (n == d.items.size) LeafGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.outlineVariant)) {
                        Box(
                            Modifier.fillMaxWidth(n.toFloat() / d.items.size).height(8.dp).clip(RoundedCornerShape(4.dp))
                                .background(if (n == d.items.size) LeafGreen else MaterialTheme.colorScheme.primary),
                        )
                    }
                    if (mayTick) Text(s.tapWhenReady, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    d.items.forEach { item ->
                        val isDone = item in done
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = mayTick) { toggle(item) }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isDone) LeafGreen else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    item,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (isDone) TextDecoration.LineThrough else null,
                                )
                                memberTicks[item]?.let { names ->
                                    Text(s.tickedBy(names.joinToString(", ")), style = MaterialTheme.typography.labelSmall, color = LeafGreen)
                                }
                            }
                        }
                    }
                }

                // ---- Notes ----
                if (d.notes.isNotBlank()) {
                    Card(
                        Modifier.padding(top = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(12.dp)) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(d.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // ---- Tell the organiser ----
                if (o.organizerPhone.isNotBlank() && o.organizerPhone != myPhone) {
                    ViewLabel(s.sendStatus, Modifier.padding(top = 10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(s.statusDone, s.statusOnWay, s.statusNeedHelp).forEach { st ->
                            AssistChip(
                                onClick = {
                                    // Shown to the organiser in the app (live plans), and sent on WhatsApp too.
                                    Live.setDutyState(o.id, d.id, st)
                                    WhatsApp.chat(context, o.organizerPhone, Messages.status(d, st, s))
                                },
                                label = { Text(st) },
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (picking) {
        PeoplePicker(o, d.personIds, onDone = { picked ->
            Repo.upsertDuty(o.id, event.id, d.copy(personIds = picked))
            picking = false
        }, onDismiss = { picking = false })
    }
    if (confirmDelete) {
        ConfirmDelete(d.title, onConfirm = {
            Repo.deleteDuty(o.id, event.id, d.id)
            nav.popBackStack()
        }, onDismiss = { confirmDelete = false })
    }
}

@Composable
private fun ViewLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
}
