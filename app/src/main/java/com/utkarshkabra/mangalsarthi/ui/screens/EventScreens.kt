package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.PlanOps
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Templates
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.DutyCard
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.EventStatus
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.IconLine
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.components.TimeField
import com.utkarshkabra.mangalsarthi.ui.components.eventLook
import com.utkarshkabra.mangalsarthi.ui.components.rememberLeaveGuard
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.Maroon
import com.utkarshkabra.mangalsarthi.ui.theme.headingStyle
import com.utkarshkabra.mangalsarthi.ui.theme.skinBrush
import java.time.LocalDate

@Composable
fun AddEventScreen(nav: NavController, occId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: return
    val mainDate = Dates.parseDate(PlanOps.guessMainDate(o)) ?: LocalDate.now()

    Scaffold(topBar = { MsTopBar(s.addEventTitle, subtitle = o.name, onBack = { nav.popBackStack() }) }) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Button(
                    onClick = { nav.navigate(Routes.event(o.id, "new")) { popUpTo(Routes.occ(o.id)) } },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text("  " + s.customEvent)
                }
            }
            item { SectionHeader(s.fromList) }
            items(Templates.eventLibrary, key = { it.hi + it.day }) { te ->
                Card(
                    Modifier.fillMaxWidth().clickable {
                        val ev = Templates.buildEvent(te, mainDate, s.code, o.families, System.currentTimeMillis())
                        Repo.upsertEvent(o.id, ev)
                        nav.navigate(Routes.event(o.id, ev.id)) { popUpTo(Routes.occ(o.id)) }
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(Templates.name(te, s.code), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        if (te.duties.isNotEmpty()) {
                            Text(te.duties.joinToString(", ") { if (s.code == "en") it.en else it.hi },
                                style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventScreen(nav: NavController, occId: String, eventId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: return
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val existing = o.events.firstOrNull { it.id == eventId }
    val defaultDate = Dates.parseDate(PlanOps.guessMainDate(o))?.let { Dates.fmt(it) } ?: Dates.fmt(LocalDate.now())
    val newId = remember { Ids.new() }
    val base = existing ?: Event(id = newId, name = "", date = defaultDate)

    var name by rememberSaveable(base.id) { mutableStateOf(base.name) }
    var date by rememberSaveable(base.id) { mutableStateOf(base.date) }
    var time by rememberSaveable(base.id) { mutableStateOf(base.time) }
    var venue by rememberSaveable(base.id) { mutableStateOf(base.venue) }
    var notes by rememberSaveable(base.id) { mutableStateOf(base.notes) }
    var confirmDelete by remember { mutableStateOf(false) }
    // Everyone first sees the event and its duties; organisers tap the pencil to change it.
    var editing by rememberSaveable(base.id) { mutableStateOf(existing == null) }
    if (existing != null && !(canEdit && editing)) {
        EventView(nav, o, existing, canEdit, profile.phone, onEdit = { editing = true })
        return
    }
    val changed = existing == null || name != base.name || date != base.date || time != base.time || venue != base.venue || notes != base.notes

    fun save() {
        Repo.upsertEvent(o.id, base.copy(name = name.trim(), date = date, time = time, venue = venue.trim(), notes = notes.trim()))
        if (existing == null) nav.navigate(Routes.event(o.id, base.id)) { popUpTo(Routes.occ(o.id)) } else editing = false
    }
    // A new, still empty event can be left without asking.
    val dirty = canEdit && if (existing == null) name.isNotBlank() else changed
    val back = rememberLeaveGuard(dirty, name.isNotBlank(), onSave = { save() }) {
        if (existing != null) editing = false else nav.popBackStack()
    }
    // Phone's back button while editing with nothing changed: back to the read view, not out of the screen.
    BackHandler(enabled = existing != null && !dirty) { editing = false }

    Scaffold(
        bottomBar = { if (canEdit) SaveBar(s.save, enabled = changed && name.isNotBlank(), onSave = { save() }) },
        topBar = {
            MsTopBar(
                title = if (existing == null) s.newEvent else existing.name,
                subtitle = o.name,
                onBack = back,
                actions = {
                    if (canEdit && existing != null) IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = s.deleteEvent)
                    }
                },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (canEdit) {
                item {
                    OutlinedTextField(name, { name = it }, label = { Text(s.eventName) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (!base.general) {
                    item { DateField(s.date, date) { date = it } }
                    item { TimeField(s.time, time) { time = it } }
                }
                item { OutlinedTextField(venue, { venue = it }, label = { Text(s.venue) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(notes, { notes = it }, label = { Text(s.notes) }, modifier = Modifier.fillMaxWidth(), minLines = 2) }
            } else if (existing != null) {
                item {
                    Column {
                        Text(existing.name, style = MaterialTheme.typography.titleLarge, color = Maroon, fontWeight = FontWeight.Bold)
                        Text(if (existing.general) s.throughoutOccasion else Fmt.eventWhen(existing, s), color = MaterialTheme.colorScheme.secondary)
                        if (existing.venue.isNotBlank()) Text("📍 " + existing.venue)
                        if (existing.notes.isNotBlank()) Text("📝 " + existing.notes)
                    }
                }
            }

            if (existing != null) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionHeader(s.duties, Modifier.weight(1f))
                        if (canEdit) OutlinedButton(onClick = { nav.navigate(Routes.duty(o.id, existing.id, "new")) }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(" " + s.addDuty)
                        }
                    }
                }
                if (existing.duties.isEmpty()) item { EmptyState(s.noDuties) }
                items(existing.duties, key = { it.id }) { d ->
                    ElevatedCard(Modifier.fillMaxWidth().clickable { nav.navigate(Routes.duty(o.id, existing.id, d.id)) }) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(d.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(Fmt.dutyWhen(existing, d, s), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            val team = Fmt.teamNames(o, d, 4)
                            Text(if (team.isBlank()) s.noOneAssigned else team, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (d.family.isNotBlank()) Tag(d.family)
                                if (d.items.isNotEmpty()) Tag("🧾 ${d.items.size}")
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(40.dp)) }
            }
        }
    }

    if (confirmDelete && existing != null) {
        ConfirmDelete(existing.name, onConfirm = {
            Repo.deleteEvent(o.id, existing.id)
            nav.popBackStack()
        }, onDismiss = { confirmDelete = false })
    }
}

/** The event as everyone sees it: a coloured header and its duties as cards. */
@Composable
private fun EventView(nav: NavController, o: Occasion, e: Event, canEdit: Boolean, myPhone: String, onEdit: () -> Unit) {
    val s = S
    val me = o.personByPhone(myPhone)
    val look = eventLook(e.name, MaterialTheme.colorScheme.primary)
    var confirmDelete by remember { mutableStateOf(false) }
    val white = Color.White.copy(alpha = 0.92f)
    val duties = e.duties.sortedWith(compareBy<Duty>({ it.startDate() ?: e.localDate() }, { (it.localTime() ?: e.localTime())?.toString() ?: "99" }))

    Scaffold(
        floatingActionButton = {
            if (canEdit) ExtendedFloatingActionButton(
                onClick = { nav.navigate(Routes.duty(o.id, e.id, "new")) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addDuty) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = pad.calculateBottomPadding() + 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "header") {
                Column(Modifier.fillMaxWidth().background(skinBrush()).statusBarsPadding().padding(bottom = 18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White) }
                        Spacer(Modifier.weight(1f))
                        if (canEdit) {
                            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = s.edit, tint = Color.White) }
                            IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, contentDescription = s.deleteEvent, tint = Color.White) }
                        }
                    }
                    Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.Top) {
                        IconBadge(look.icon, look.color, 52.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(e.name, style = headingStyle(26), color = Color.White)
                            IconLine(Icons.Default.Schedule, if (e.general) s.throughoutOccasion else Fmt.eventWhen(e, s), white)
                            if (e.venue.isNotBlank()) IconLine(Icons.Default.Place, e.venue, white)
                            if (e.notes.isNotBlank()) IconLine(Icons.Default.Info, e.notes, white)
                        }
                    }
                }
            }
            item(key = "status") {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(
                        s.duties + " · " + e.duties.size, style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    EventStatus(o, e, me, canEdit)
                }
            }
            if (duties.isEmpty()) item(key = "empty") { EmptyState(s.noDuties) }
            items(duties, key = { it.id }) { d ->
                Box(Modifier.padding(horizontal = 12.dp)) {
                    DutyCard(o, e, d, me, onClick = { nav.navigate(Routes.duty(o.id, e.id, d.id)) }, showEvent = false)
                }
            }
        }
    }
    if (confirmDelete) {
        ConfirmDelete(e.name, onConfirm = {
            Repo.deleteEvent(o.id, e.id)
            nav.popBackStack()
        }, onDismiss = { confirmDelete = false })
    }
}
