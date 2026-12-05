@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.utkarshkabra.mangalsarthi.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Today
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
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Duty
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
import com.utkarshkabra.mangalsarthi.i18n.allEvents
import com.utkarshkabra.mangalsarthi.i18n.allowContacts
import com.utkarshkabra.mangalsarthi.i18n.chooseEventForDuty
import com.utkarshkabra.mangalsarthi.i18n.contactsPermissionHelp
import com.utkarshkabra.mangalsarthi.i18n.fullDay
import com.utkarshkabra.mangalsarthi.i18n.morningOnly
import com.utkarshkabra.mangalsarthi.i18n.myDutiesCount
import com.utkarshkabra.mangalsarthi.i18n.noDate
import com.utkarshkabra.mangalsarthi.i18n.noEvents
import com.utkarshkabra.mangalsarthi.i18n.nothingThatDay
import com.utkarshkabra.mangalsarthi.i18n.peopleAdded
import com.utkarshkabra.mangalsarthi.i18n.pickContacts
import com.utkarshkabra.mangalsarthi.i18n.pickOneInstead
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlan
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlanHelp
import com.utkarshkabra.mangalsarthi.i18n.tabDuties
import com.utkarshkabra.mangalsarthi.i18n.tabEvents
import com.utkarshkabra.mangalsarthi.i18n.unassignedCount
import com.utkarshkabra.mangalsarthi.share.Messages
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import com.utkarshkabra.mangalsarthi.ui.theme.Maroon
import java.time.LocalDate
import java.time.LocalTime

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
    // Organisers start on Events; karyakartas start on their own duties.
    var tab by rememberSaveable { mutableIntStateOf(if (canEdit) TAB_EVENTS else TAB_DUTIES) }
    var menu by remember { mutableStateOf(false) }
    var onlyMine by rememberSaveable { mutableStateOf(!canEdit && me != null) }
    var eventFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var dayPlan by remember { mutableStateOf(false) }
    var pickEvent by remember { mutableStateOf(false) }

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
            if (canEdit && tab == TAB_EVENTS) ExtendedFloatingActionButton(
                onClick = { nav.navigate(Routes.addEvent(o.id)) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addEvent) },
            )
            if (canEdit && tab == TAB_DUTIES && o.events.isNotEmpty()) ExtendedFloatingActionButton(
                onClick = {
                    val only = eventFilter?.let { id -> o.events.firstOrNull { it.id == id } } ?: o.events.singleOrNull()
                    if (only != null) nav.navigate(Routes.duty(o.id, only.id, "new")) else pickEvent = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addDuty) },
            )
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            PrimaryTabRow(selectedTabIndex = tab) {
                listOf(s.tabEvents, s.tabDuties, s.tabPeople, s.tabVendors).forEachIndexed { i, label ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label, maxLines = 1) })
                }
            }
            when (tab) {
                TAB_EVENTS -> EventsTab(nav, o, me, canEdit)
                TAB_DUTIES -> DutiesTab(nav, o, me, canEdit, onlyMine, { onlyMine = it }, eventFilter, { eventFilter = it })
                TAB_PEOPLE -> PeopleTab(nav, o, canEdit)
                else -> VendorsTab(o, canEdit)
            }
        }
    }
    if (dayPlan) DayPlanDialog(o) { dayPlan = false }
    if (pickEvent) {
        AlertDialog(
            onDismissRequest = { pickEvent = false },
            title = { Text(s.chooseEventForDuty) },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(sortedEvents(o), key = { it.id }) { e ->
                        Column(
                            Modifier.fillMaxWidth().clickable {
                                pickEvent = false
                                nav.navigate(Routes.duty(o.id, e.id, "new"))
                            }.padding(vertical = 10.dp),
                        ) {
                            Text(e.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            val w = if (e.general) s.throughoutOccasion else Fmt.eventWhen(e, s)
                            if (w.isNotBlank()) Text(w, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        HorizontalDivider()
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { pickEvent = false }) { Text(s.cancel) } },
        )
    }
}

private const val TAB_EVENTS = 0
private const val TAB_DUTIES = 1
private const val TAB_PEOPLE = 2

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
private fun PlanNote(o: Occasion, canEdit: Boolean) {
    val s = S
    Column {
        Text(s.planVersion(o.version), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!canEdit) Text(s.readOnlyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Events only (Haldi, Mayra, Phere...). Tap one to see and add its duties. */
@Composable
private fun EventsTab(nav: NavController, o: Occasion, me: Person?, canEdit: Boolean) {
    val s = S
    val events = sortedEvents(o)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { PlanNote(o, canEdit) }
        if (events.isEmpty()) item { EmptyState(s.noEvents) }
        items(events, key = { it.id }) { e ->
            ElevatedCard(Modifier.fillMaxWidth().clickable { nav.navigate(Routes.event(o.id, e.id)) }) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(e.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Maroon)
                    val whenText = if (e.general) s.throughoutOccasion else Fmt.eventWhen(e, s)
                    if (whenText.isNotBlank()) Text(whenText, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyMedium)
                    if (e.venue.isNotBlank()) Text("📍 " + e.venue, style = MaterialTheme.typography.bodyMedium)
                    val mine = if (me == null) 0 else e.duties.count { me.id in it.personIds }
                    val empty = e.duties.count { it.personIds.isEmpty() }
                    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Tag(s.dutiesCount(e.duties.size))
                        if (mine > 0) Tag(s.myDutiesCount(mine), color = LeafGreen.copy(alpha = 0.18f), textColor = MaterialTheme.colorScheme.onSurface)
                        if (canEdit && empty > 0) Tag(
                            s.unassignedCount(empty),
                            color = MaterialTheme.colorScheme.errorContainer,
                            textColor = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }
    }
}

private class DutyRow(val e: Event, val d: Duty, val start: LocalDate?, val time: LocalTime?, val repeats: Boolean)

/** Every duty in one list, day by day and in time order, with filters for "mine" and one event. */
@Composable
private fun DutiesTab(
    nav: NavController, o: Occasion, me: Person?, canEdit: Boolean,
    onlyMine: Boolean, setOnlyMine: (Boolean) -> Unit,
    eventFilter: String?, setEventFilter: (String?) -> Unit,
) {
    val s = S
    var eventMenu by remember { mutableStateOf(false) }
    val events = sortedEvents(o)
    val filterEvent = eventFilter?.let { id -> o.events.firstOrNull { it.id == id } }

    val rows = o.allDuties()
        .filter { (e, d) -> (filterEvent == null || e.id == filterEvent.id) && (!onlyMine || me == null || me.id in d.personIds) }
        .map { (e, d) ->
            val start = d.startDate() ?: e.localDate()
            val end = d.endDateOrStart()
            val repeats = d.endDate.isNotBlank() && start != null && end != null && end.isAfter(start)
            DutyRow(e, d, start, d.localTime() ?: if (repeats) null else e.localTime(), repeats)
        }
    val order = compareBy<DutyRow>({ it.time ?: LocalTime.MIN }, { it.e.name }, { it.d.title })
    val throughout = rows.filter { it.repeats || (it.start == null && it.e.general) }.sortedWith(compareBy<DutyRow>({ it.start ?: LocalDate.MIN }).then(order))
    val byDay = rows.filter { !it.repeats && it.start != null }.groupBy { it.start!! }.toSortedMap()
    val undated = rows.filter { !it.repeats && it.start == null && !it.e.general }.sortedWith(order)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item(key = "filters") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (me != null) FilterChip(selected = onlyMine, onClick = { setOnlyMine(!onlyMine) }, label = { Text(s.onlyMyDuties) })
                Box {
                    FilterChip(
                        selected = filterEvent != null,
                        onClick = { eventMenu = true },
                        label = { Text(filterEvent?.name ?: s.allEvents, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    )
                    DropdownMenu(expanded = eventMenu, onDismissRequest = { eventMenu = false }) {
                        DropdownMenuItem(text = { Text(s.allEvents) }, onClick = { eventMenu = false; setEventFilter(null) })
                        events.forEach { e ->
                            DropdownMenuItem(text = { Text(e.name) }, onClick = { eventMenu = false; setEventFilter(e.id) })
                        }
                    }
                }
            }
        }
        item(key = "note") { PlanNote(o, canEdit) }
        if (rows.isEmpty()) item(key = "empty") { EmptyState(if (onlyMine) s.noUpcomingDuties else s.noDuties) }

        fun section(key: String, title: String, list: List<DutyRow>) {
            if (list.isEmpty()) return
            item(key = "h-$key") { SectionHeader(title, Modifier.padding(top = 10.dp)) }
            items(list, key = { "${it.e.id}/${it.d.id}" }) { r -> DutyCard(nav, o, me, r) }
        }
        section("all", s.throughoutOccasion, throughout)
        byDay.forEach { (day, list) -> section(day.toString(), Fmt.date(day, s), list.sortedWith(order)) }
        section("none", s.noDate, undated)
    }
}

@Composable
private fun DutyCard(nav: NavController, o: Occasion, me: Person?, r: DutyRow) {
    val s = S
    val d = r.d
    val mine = me != null && me.id in d.personIds
    Card(
        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.duty(o.id, r.e.id, d.id)) },
        colors = CardDefaults.cardColors(
            containerColor = if (mine) LeafGreen.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mine) Icon(Icons.Default.Star, contentDescription = s.myDuty, tint = LeafGreen, modifier = Modifier.size(18.dp))
                    if (mine) Spacer(Modifier.width(4.dp))
                    Text(d.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
                val whenText = when {
                    r.repeats -> Fmt.dutyWhen(r.e, d, s)
                    r.time != null -> Fmt.time(r.time, s)
                    else -> null
                }
                val eventText = if (r.e.general) null else "🎉 " + r.e.name
                val line = listOfNotNull(whenText?.let { "🕐 $it" }, eventText).joinToString("  ·  ")
                if (line.isNotBlank()) Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                val venue = d.venue.ifBlank { r.e.venue }
                if (venue.isNotBlank()) Text("📍 $venue", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val team = Fmt.teamNames(o, d, 3)
                Text(
                    if (team.isBlank()) s.noOneAssigned else "👥 $team" + if (d.personIds.size > 3) " +${d.personIds.size - 3}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (team.isBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
            if (d.family.isNotBlank()) Tag(d.family)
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

    var askContacts by remember { mutableStateOf(false) }
    var pickingMany by remember { mutableStateOf(false) }
    val pickOne = { contactLauncher.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) }
    // If contacts are not allowed, picking one at a time still works without the permission.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) pickingMany = true else pickOne()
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
                        if (context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                            pickingMany = true
                        } else {
                            askContacts = true
                        }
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
    if (askContacts) {
        AlertDialog(
            onDismissRequest = { askContacts = false },
            icon = { Icon(Icons.Default.Contacts, contentDescription = null) },
            title = { Text(s.pickContacts) },
            text = { Text(s.contactsPermissionHelp) },
            confirmButton = {
                TextButton(onClick = { askContacts = false; permissionLauncher.launch(Manifest.permission.READ_CONTACTS) }) {
                    Text(s.allowContacts)
                }
            },
            dismissButton = { TextButton(onClick = { askContacts = false; pickOne() }) { Text(s.pickOneInstead) } },
        )
    }
    if (pickingMany) {
        ContactPickerDialog(o, onDismiss = { pickingMany = false }) { chosen ->
            Repo.upsertPeople(o.id, chosen.map { Person(Ids.new(), it.name, phone = it.phone) })
            Toast.makeText(context, s.peopleAdded(chosen.size), Toast.LENGTH_SHORT).show()
            pickingMany = false
        }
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
