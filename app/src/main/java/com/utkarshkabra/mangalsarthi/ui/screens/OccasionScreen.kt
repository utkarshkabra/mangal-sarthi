@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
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
import com.utkarshkabra.mangalsarthi.data.Vendor
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.allEvents
import com.utkarshkabra.mangalsarthi.i18n.allSet
import com.utkarshkabra.mangalsarthi.i18n.chooseEventForDuty
import com.utkarshkabra.mangalsarthi.i18n.fullDay
import com.utkarshkabra.mangalsarthi.i18n.morningOnly
import com.utkarshkabra.mangalsarthi.i18n.myDutiesCount
import com.utkarshkabra.mangalsarthi.i18n.noDate
import com.utkarshkabra.mangalsarthi.i18n.noEvents
import com.utkarshkabra.mangalsarthi.i18n.noOneYet
import com.utkarshkabra.mangalsarthi.i18n.nothingThatDay
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlan
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlanHelp
import com.utkarshkabra.mangalsarthi.i18n.tabDuties
import com.utkarshkabra.mangalsarthi.i18n.tabEvents
import com.utkarshkabra.mangalsarthi.i18n.unassignedCount
import com.utkarshkabra.mangalsarthi.i18n.whatsApp
import com.utkarshkabra.mangalsarthi.share.Messages
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.AvatarStack
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.OkPill
import com.utkarshkabra.mangalsarthi.ui.components.Pill
import com.utkarshkabra.mangalsarthi.ui.components.RoundAction
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.components.WarnPill
import com.utkarshkabra.mangalsarthi.ui.components.eventLook
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.components.timeParts
import com.utkarshkabra.mangalsarthi.ui.components.vendorLook
import com.utkarshkabra.mangalsarthi.ui.theme.Accent
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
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
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                // Big buttons at the bottom are easy to reach with one hand.
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    listOf(
                        s.tabEvents to Icons.Default.CalendarMonth,
                        s.tabDuties to Icons.Default.TaskAlt,
                        s.tabPeople to Icons.Default.Group,
                        s.tabVendors to Icons.Default.Storefront,
                    ).forEachIndexed { i, (label, icon) ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(icon, contentDescription = null) },
                            label = {
                                Text(
                                    label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.secondary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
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
        items(events, key = { it.id }) { e -> EventCard(nav, o, e, me, canEdit) }
    }
}

@Composable
private fun EventCard(nav: NavController, o: Occasion, e: Event, me: Person?, canEdit: Boolean) {
    val s = S
    val look = eventLook(e.name, MaterialTheme.colorScheme.primary)
    Card(
        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.event(o.id, e.id)) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            IconBadge(look.icon, look.color, 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(e.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val whenText = if (e.general) s.throughoutOccasion else Fmt.eventWhen(e, s)
                if (whenText.isNotBlank()) IconLine(Icons.Default.Schedule, whenText)
                if (e.venue.isNotBlank()) IconLine(Icons.Default.Place, e.venue)
                val mine = if (me == null) 0 else e.duties.count { me.id in it.personIds }
                val empty = e.duties.count { it.personIds.isEmpty() }
                val team = e.duties.flatMap { it.personIds }.distinct().mapNotNull { o.person(it) }
                FlowRow(
                    Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Pill(s.dutiesCount(e.duties.size))
                    if (mine > 0) Pill(s.myDutiesCount(mine), Accent.copy(alpha = 0.18f), MaterialTheme.colorScheme.onSurface, Icons.Default.Star)
                    if (canEdit && empty > 0) WarnPill(s.unassignedCount(empty))
                    if (canEdit && empty == 0 && e.duties.isNotEmpty()) OkPill(s.allSet)
                }
                if (team.isNotEmpty()) Box(Modifier.padding(top = 8.dp)) { AvatarStack(team, max = 5, size = 28.dp) }
            }
        }
    }
}

/** A small icon and one line of grey text: time, place. */
@Composable
private fun IconLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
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
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
    val team = d.personIds.mapNotNull { o.person(it) }
    Card(
        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.duty(o.id, r.e.id, d.id)) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (mine) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        border = if (mine) BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer) else null,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            // Time column: big "7:00", small "शाम" / "PM"
            Column(Modifier.width(54.dp)) {
                if (r.time != null && !r.repeats) {
                    val (big, small) = timeParts(r.time, s)
                    Text(big, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    if (small.isNotBlank()) Text(small, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                } else {
                    Icon(
                        if (r.repeats) Icons.Default.Repeat else Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp).size(22.dp),
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mine) {
                        Icon(Icons.Default.Star, contentDescription = s.myDuty, tint = Accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(d.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
                val venue = d.venue.ifBlank { r.e.venue }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!r.e.general) {
                        val look = eventLook(r.e.name, MaterialTheme.colorScheme.primary)
                        Pill(r.e.name, look.color, Color.White)
                    }
                    if (r.repeats) IconLine(Icons.Default.Repeat, Fmt.dutyWhen(r.e, d, s))
                    if (venue.isNotBlank()) IconLine(Icons.Default.Place, venue)
                }
                Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (team.isEmpty()) {
                        WarnPill(s.noOneYet, Icons.Default.PersonAdd)
                    } else {
                        AvatarStack(team)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            Fmt.teamNames(o, d, 2) + if (team.size > 2) " +${team.size - 2}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (team.isEmpty()) Spacer(Modifier.weight(1f))
                    if (d.family.isNotBlank()) Tag(d.family)
                }
            }
        }
    }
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
        // Two tiles per row; both tiles in a row are the same height.
        items(o.vendors.chunked(2), key = { row -> row.first().id }) { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { v -> VendorTile(v, canEdit, Modifier.weight(1f).fillMaxHeight()) { editing = v } }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    editing?.let { v -> VendorDialog(o, v) { editing = null } }
}

@Composable
private fun VendorTile(v: Vendor, canEdit: Boolean, modifier: Modifier, onEdit: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val look = vendorLook(v.category, MaterialTheme.colorScheme.primary)
    val hasPhone = v.phone.isNotBlank()
    Card(
        modifier.clickable(enabled = canEdit, onClick = onEdit),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasPhone) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
        ),
        border = if (hasPhone) null else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            IconBadge(look.icon, look.color, 40.dp)
            Text(v.category, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (v.name.isNotBlank()) Text(v.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (hasPhone) {
                Text(Phones.pretty(v.phone), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Spacer(Modifier.weight(1f))
                Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundAction(Icons.Default.Call, s.call, LeafGreen) { WhatsApp.call(context, v.phone) }
                    if (Phones.isValid(v.phone)) RoundAction(Icons.AutoMirrored.Filled.Chat, s.whatsApp, WhatsAppGreen) {
                        WhatsApp.chat(context, v.phone, "")
                    }
                }
            } else if (canEdit) {
                Spacer(Modifier.weight(1f))
                Text("+ " + s.addNumber, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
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
