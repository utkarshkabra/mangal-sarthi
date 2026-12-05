package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.PlanOps
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Templates
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.components.TimeField
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.Maroon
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
    val changed = existing == null || name != base.name || date != base.date || time != base.time || venue != base.venue || notes != base.notes

    fun save() {
        Repo.upsertEvent(o.id, base.copy(name = name.trim(), date = date, time = time, venue = venue.trim(), notes = notes.trim()))
        if (existing == null) nav.navigate(Routes.event(o.id, base.id)) { popUpTo(Routes.occ(o.id)) }
    }

    Scaffold(
        topBar = {
            MsTopBar(
                title = if (existing == null) s.newEvent else existing.name,
                subtitle = o.name,
                onBack = { nav.popBackStack() },
                actions = {
                    if (canEdit && existing != null) IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = s.deleteEvent)
                    }
                },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad).imePadding(),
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
                if (changed) item {
                    Button(onClick = { save() }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Text(s.save, style = MaterialTheme.typography.titleMedium)
                    }
                }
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
