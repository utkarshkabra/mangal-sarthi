@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.utkarshkabra.mangalsarthi.ui.screens

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Today
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Role
import com.utkarshkabra.mangalsarthi.data.Vendor
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.fullDay
import com.utkarshkabra.mangalsarthi.i18n.morningOnly
import com.utkarshkabra.mangalsarthi.i18n.nothingThatDay
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlan
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlanHelp
import com.utkarshkabra.mangalsarthi.share.Messages
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import com.utkarshkabra.mangalsarthi.ui.theme.Maroon

/** Events sorted the way the day runs: "throughout" first, then by date and time. */
fun sortedEvents(o: Occasion): List<Event> =
    o.events.sortedWith(compareBy<Event>({ !it.general }, { it.date }, { it.time.ifBlank { "99" } }))

@Composable
fun OccasionScreen(nav: NavController, occId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val me = o.personByPhone(profile.phone)
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    var onlyMine by rememberSaveable { mutableStateOf(!canEdit) }
    var dayPlan by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MsTopBar(o.name, subtitle = Fmt.occasionRange(o, s), onBack = { nav.popBackStack() }, actions = {
                IconButton(onClick = { menu = true }) { Icon(Icons.Default.Share, contentDescription = s.share) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    if (canEdit) {
                        DropdownMenuItem(
                            text = { Column { Text(s.inviteTeam, fontWeight = FontWeight.SemiBold); Text(s.inviteTeamHelp, style = MaterialTheme.typography.bodySmall) } },
                            leadingIcon = { Icon(Icons.Default.GroupAdd, contentDescription = null) },
                            onClick = { menu = false; WhatsApp.share(context, Messages.invite(o, s)) },
                        )
                    }
                    DropdownMenuItem(
                        text = { Column { Text(s.shareUpdate, fontWeight = FontWeight.SemiBold); Text(s.shareUpdateHelp, style = MaterialTheme.typography.bodySmall) } },
                        leadingIcon = { Icon(Icons.Default.Sync, contentDescription = null) },
                        onClick = { menu = false; WhatsApp.share(context, Messages.update(o, s)) },
                    )
                    DropdownMenuItem(
                        text = { Column { Text(s.shareDayPlan, fontWeight = FontWeight.SemiBold); Text(s.shareDayPlanHelp, style = MaterialTheme.typography.bodySmall) } },
                        leadingIcon = { Icon(Icons.Default.Today, contentDescription = null) },
                        onClick = { menu = false; dayPlan = true },
                    )
                }
                if (canEdit) IconButton(onClick = { nav.navigate(Routes.occSettings(o.id)) }) {
                    Icon(Icons.Default.MoreVert, contentDescription = s.settings)
                }
            })
        },
        floatingActionButton = {
            if (canEdit && tab == 0) ExtendedFloatingActionButton(
                onClick = { nav.navigate(Routes.addEvent(o.id)) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addEvent) },
            )
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            PrimaryTabRow(selectedTabIndex = tab) {
                listOf(s.tabSchedule, s.tabPeople, s.tabVendors).forEachIndexed { i, label ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
                }
            }
            when (tab) {
                0 -> ScheduleTab(nav, o, me, canEdit, onlyMine) { onlyMine = it }
                1 -> PeopleTab(nav, o, canEdit)
                else -> VendorsTab(o, canEdit)
            }
        }
    }
    if (dayPlan) DayPlanDialog(o) { dayPlan = false }
}

/** Pick a day and morning / whole day, then send one WhatsApp message with every duty in time order. */
@Composable
private fun DayPlanDialog(o: Occasion, onDismiss: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val tomorrow = java.time.LocalDate.now().plusDays(1)
    val range = o.dateRange()
    val initial = when {
        range == null -> tomorrow
        tomorrow.isBefore(range.first) -> range.first
        tomorrow.isAfter(range.second) -> range.first
        else -> tomorrow
    }
    var day by remember { mutableStateOf(Dates.fmt(initial)) }
    var morning by remember { mutableStateOf(true) }
    val text = Dates.parseDate(day)?.let { Messages.dayPlan(o, it, s, morning) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.shareDayPlan) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DateField(s.date, day) { day = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = morning, onClick = { morning = true }, label = { Text(s.morningOnly) })
                    FilterChip(selected = !morning, onClick = { morning = false }, label = { Text(s.fullDay) })
                }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Text(
                        text ?: s.nothingThatDay,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp).heightIn(max = 260.dp).verticalScroll(rememberScrollState()),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = text != null, onClick = { text?.let { WhatsApp.share(context, it) }; onDismiss() }) {
                Text(s.shareDuty)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

@Composable
private fun ScheduleTab(nav: NavController, o: Occasion, me: Person?, canEdit: Boolean, onlyMine: Boolean, setOnlyMine: (Boolean) -> Unit) {
    val s = S
    val events = sortedEvents(o).let { list ->
        if (onlyMine && me != null) list.filter { e -> e.duties.any { me.id in it.personIds } } else list
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (me != null) FilterChip(selected = onlyMine, onClick = { setOnlyMine(!onlyMine) }, label = { Text(s.onlyMyDuties) })
                Spacer(Modifier.weight(1f))
                Text(s.planVersion(o.version), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!canEdit) Text(s.readOnlyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (events.isEmpty()) item { EmptyState(if (onlyMine) s.noUpcomingDuties else s.noDuties) }
        items(events, key = { it.id }) { e ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.clickable { nav.navigate(Routes.event(o.id, e.id)) }.padding(14.dp)) {
                    Text(e.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Maroon)
                    val whenText = if (e.general) s.throughoutOccasion else Fmt.eventWhen(e, s)
                    Text(whenText, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyMedium)
                    if (e.venue.isNotBlank()) Text("📍 " + e.venue, style = MaterialTheme.typography.bodyMedium)
                }
                val duties = if (onlyMine && me != null) e.duties.filter { me.id in it.personIds } else e.duties
                duties.forEach { d ->
                    HorizontalDivider()
                    Row(
                        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.duty(o.id, e.id, d.id)) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val mine = me != null && me.id in d.personIds
                        if (mine) Icon(Icons.Default.Star, contentDescription = s.myDuty, tint = LeafGreen, modifier = Modifier.size(18.dp))
                        if (mine) Spacer(Modifier.width(6.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.title, style = MaterialTheme.typography.bodyLarge, fontWeight = if (mine) FontWeight.SemiBold else FontWeight.Normal)
                            val sub = listOfNotNull(
                                if (e.general || d.endDate.isNotBlank() || d.time.isNotBlank()) Fmt.dutyWhen(e, d, s) else null,
                                Fmt.teamNames(o, d, 3).ifBlank { null },
                            ).joinToString(" · ")
                            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Tag(if (d.personIds.isEmpty()) "0 👥" else "${d.personIds.size} 👥")
                    }
                }
            }
        }
    }
}

// ---------------- People ----------------

@Composable
private fun PeopleTab(nav: NavController, o: Occasion, canEdit: Boolean) {
    val s = S
    val context = LocalContext.current
    var editing by remember { mutableStateOf<Person?>(null) }
    var query by rememberSaveable { mutableStateOf("") }

    val contactLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val uri = res.data?.data
        if (res.resultCode != Activity.RESULT_OK || uri == null) return@rememberLauncherForActivityResult
        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
            null, null, null,
        )?.use { c ->
            if (c.moveToFirst()) {
                val name = c.getString(0) ?: ""
                val phone = Phones.normalize(c.getString(1) ?: "")
                editing = o.personByPhone(phone) ?: Person(Ids.new(), name, phone = phone)
            }
        }
    }

    val people = o.people
        .filter { query.isBlank() || it.name.contains(query, true) || it.nameEn.contains(query, true) || it.phone.contains(query) }
        .sortedWith(compareByDescending<Person> { it.role }.thenBy { it.name })
    val dutyCount: (Person) -> Int = { p -> o.allDuties().count { p.id in it.second.personIds } }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (canEdit) item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {
                        contactLauncher.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                    },
                    label = { Text(s.addFromContacts) },
                    leadingIcon = { Icon(Icons.Default.Contacts, contentDescription = null) },
                )
                AssistChip(
                    onClick = { editing = Person(Ids.new(), "") },
                    label = { Text(s.addManually) },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                )
                AssistChip(
                    onClick = { nav.navigate(Routes.paste(o.id)) },
                    label = { Text(s.pasteList) },
                    leadingIcon = { Icon(Icons.Default.ContentPaste, contentDescription = null) },
                )
            }
        }
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text(s.search + " · " + s.peopleCount(o.people.size)) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
        }
        if (people.isEmpty()) item { EmptyState(s.noPeople) }
        items(people, key = { it.id }) { p ->
            Card(
                Modifier.fillMaxWidth().clickable { editing = p },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            listOf(Phones.pretty(p.phone), s.dutiesOf(dutyCount(p))).filter { it.isNotBlank() }.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    if (p.role >= Role.COLLABORATOR) {
                        Tag(if (p.role == Role.ORGANIZER) s.roleOrganizer else s.roleCollaborator)
                    }
                    if (p.phone.isNotBlank()) IconButton(onClick = { WhatsApp.call(context, p.phone) }) {
                        Icon(Icons.Default.Call, contentDescription = s.call, tint = LeafGreen)
                    }
                }
            }
        }
    }

    editing?.let { p ->
        PersonDialog(o, p, canEdit, onDismiss = { editing = null })
    }
}

@Composable
fun PersonDialog(o: Occasion, initial: Person, canEdit: Boolean, onDismiss: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val isNew = o.people.none { it.id == initial.id }
    var name by remember { mutableStateOf(initial.name) }
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var phone by remember { mutableStateOf(initial.phone) }
    var role by remember { mutableIntStateOf(initial.role) }
    var confirmDelete by remember { mutableStateOf(false) }
    val norm = Phones.normalize(phone)
    val duplicate = o.people.any { it.id != initial.id && norm.isNotBlank() && it.phone == norm }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) s.add else initial.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.name) }, singleLine = true, enabled = canEdit)
                OutlinedTextField(nameEn, { nameEn = it }, label = { Text(s.englishName + " " + s.optional) }, singleLine = true, enabled = canEdit)
                OutlinedTextField(
                    phone, { phone = it }, label = { Text(s.mobile) }, singleLine = true, enabled = canEdit,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = duplicate || (phone.isNotBlank() && !Phones.isValid(norm)),
                    supportingText = { if (duplicate) Text(s.alreadyAdded) else if (phone.isNotBlank() && !Phones.isValid(norm)) Text(s.invalidMobile) },
                )
                if (canEdit && role != Role.ORGANIZER) {
                    TextButton(onClick = { role = if (role == Role.COLLABORATOR) Role.KARYAKARTA else Role.COLLABORATOR }) {
                        Text(if (role == Role.COLLABORATOR) s.makeKaryakarta else s.makeCollaborator)
                    }
                }
                if (!isNew && initial.phone.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { WhatsApp.call(context, initial.phone) }, label = { Text(s.call) },
                            leadingIcon = { Icon(Icons.Default.Call, contentDescription = null) })
                        AssistChip(onClick = { WhatsApp.chat(context, initial.phone, Messages.personInvite(o, initial.name, s)) },
                            label = { Text(s.sendPlan) },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) })
                    }
                }
                if (canEdit && !isNew && initial.role != Role.ORGANIZER) {
                    TextButton(onClick = { confirmDelete = true }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            if (canEdit) TextButton(
                enabled = name.isNotBlank() && !duplicate,
                onClick = {
                    Repo.upsertPeople(o.id, listOf(initial.copy(name = name.trim(), nameEn = nameEn.trim(), phone = norm, role = role)))
                    onDismiss()
                },
            ) { Text(s.save) } else TextButton(onClick = onDismiss) { Text(s.ok) }
        },
        dismissButton = { if (canEdit) TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
    if (confirmDelete) ConfirmDelete(initial.name, onConfirm = { Repo.deletePerson(o.id, initial.id); onDismiss() }, onDismiss = { confirmDelete = false })
}

// ---------------- Vendors ----------------

@Composable
private fun VendorsTab(o: Occasion, canEdit: Boolean) {
    val s = S
    val context = LocalContext.current
    var editing by remember { mutableStateOf<Vendor?>(null) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (canEdit) item {
            AssistChip(
                onClick = { editing = Vendor(Ids.new(), "") },
                label = { Text(s.addVendor) },
                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
            )
        }
        if (o.vendors.isEmpty()) item { EmptyState(s.noVendors) }
        items(o.vendors, key = { it.id }) { v ->
            Card(
                Modifier.fillMaxWidth().clickable(enabled = canEdit) { editing = v },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(v.category, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        val detail = listOf(v.name, Phones.pretty(v.phone)).filter { it.isNotBlank() }.joinToString(" · ")
                        Text(
                            detail.ifBlank { if (canEdit) s.addNumber else s.none },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (detail.isBlank()) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (v.phone.isNotBlank()) IconButton(onClick = { WhatsApp.call(context, v.phone) }) {
                        Icon(Icons.Default.Call, contentDescription = s.call, tint = LeafGreen)
                    }
                }
            }
        }
    }
    editing?.let { v -> VendorDialog(o, v) { editing = null } }
}

@Composable
private fun VendorDialog(o: Occasion, initial: Vendor, onDismiss: () -> Unit) {
    val s = S
    val isNew = o.vendors.none { it.id == initial.id }
    var category by remember { mutableStateOf(initial.category) }
    var name by remember { mutableStateOf(initial.name) }
    var phone by remember { mutableStateOf(initial.phone) }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) s.addVendor else initial.category) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(category, { category = it }, label = { Text(s.category) }, singleLine = true)
                OutlinedTextField(name, { name = it }, label = { Text(s.vendorName) }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(s.mobile) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                if (!isNew) TextButton(onClick = { confirmDelete = true }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = category.isNotBlank(), onClick = {
                // Landlines (with STD code) are kept as typed digits.
                val digits = phone.filter { it.isDigit() }
                val p = if (digits.length >= 10 && Phones.isValid(Phones.normalize(digits))) Phones.normalize(digits) else digits
                Repo.upsertVendor(o.id, initial.copy(category = category.trim(), name = name.trim(), phone = p))
                onDismiss()
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
    if (confirmDelete) ConfirmDelete(initial.category, onConfirm = { Repo.deleteVendor(o.id, initial.id); onDismiss() }, onDismiss = { confirmDelete = false })
}
