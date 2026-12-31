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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Train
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Vendor
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.allEvents
import com.utkarshkabra.mangalsarthi.i18n.byStage
import com.utkarshkabra.mangalsarthi.i18n.partJourney
import com.utkarshkabra.mangalsarthi.i18n.statusCheck
import com.utkarshkabra.mangalsarthi.i18n.statusTodo
import com.utkarshkabra.mangalsarthi.i18n.chooseEventForDuty
import com.utkarshkabra.mangalsarthi.i18n.endedNote
import com.utkarshkabra.mangalsarthi.i18n.filterAll
import com.utkarshkabra.mangalsarthi.i18n.filterMine
import com.utkarshkabra.mangalsarthi.i18n.filterNeedsNumber
import com.utkarshkabra.mangalsarthi.i18n.filterNoOne
import com.utkarshkabra.mangalsarthi.i18n.fullDay
import com.utkarshkabra.mangalsarthi.i18n.liveLinksMenu
import com.utkarshkabra.mangalsarthi.i18n.liveLinksMenuHelp
import com.utkarshkabra.mangalsarthi.i18n.liveMenu
import com.utkarshkabra.mangalsarthi.i18n.liveMenuHelp
import com.utkarshkabra.mangalsarthi.i18n.morningOnly
import com.utkarshkabra.mangalsarthi.i18n.noDate
import com.utkarshkabra.mangalsarthi.i18n.noEvents
import com.utkarshkabra.mangalsarthi.i18n.pdfDownload
import com.utkarshkabra.mangalsarthi.i18n.pdfDownloadHelp
import com.utkarshkabra.mangalsarthi.i18n.nothingThatDay
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlan
import com.utkarshkabra.mangalsarthi.i18n.shareDayPlanHelp
import com.utkarshkabra.mangalsarthi.i18n.tabDuties
import com.utkarshkabra.mangalsarthi.i18n.tabEvents
import com.utkarshkabra.mangalsarthi.i18n.tabToday
import com.utkarshkabra.mangalsarthi.i18n.throughoutShort
import com.utkarshkabra.mangalsarthi.i18n.whatsApp
import com.utkarshkabra.mangalsarthi.i18n.tabArrange
import com.utkarshkabra.mangalsarthi.i18n.partStay
import com.utkarshkabra.mangalsarthi.i18n.partVendors
import com.utkarshkabra.mangalsarthi.i18n.addYatri
import com.utkarshkabra.mangalsarthi.i18n.yatraContacts
import com.utkarshkabra.mangalsarthi.i18n.yatraTeam
import com.utkarshkabra.mangalsarthi.i18n.yatris
import com.utkarshkabra.mangalsarthi.i18n.exportPlan
import com.utkarshkabra.mangalsarthi.i18n.exportPlanHelp
import com.utkarshkabra.mangalsarthi.share.Messages
import com.utkarshkabra.mangalsarthi.share.PlanExport
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.CareMenu
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.CountChip
import com.utkarshkabra.mangalsarthi.ui.components.DarkStatusIcons
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.DayChip
import com.utkarshkabra.mangalsarthi.ui.components.DutyCard
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.GoLiveDialog
import com.utkarshkabra.mangalsarthi.ui.components.LiveDot
import com.utkarshkabra.mangalsarthi.ui.components.LiveLinksDialog
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.MyChangesBanner
import com.utkarshkabra.mangalsarthi.ui.components.PdfSheet
import com.utkarshkabra.mangalsarthi.ui.components.Pill
import com.utkarshkabra.mangalsarthi.ui.components.RoundAction
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.TabTopBar
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.components.ThroughoutTile
import com.utkarshkabra.mangalsarthi.ui.components.TimelineEvent
import com.utkarshkabra.mangalsarthi.ui.components.dutyTiming
import com.utkarshkabra.mangalsarthi.ui.components.eventLook
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.components.rememberPdfMaker
import com.utkarshkabra.mangalsarthi.ui.components.vendorLook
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
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val me = o.personByPhone(profile.phone)
    var tab by rememberSaveable { mutableIntStateOf(TAB_TODAY) }
    // Karyakartas see their own duties first; organisers see all.
    var dutyFilter by rememberSaveable { mutableIntStateOf(if (!canEdit && me != null) DF_MINE else DF_ALL) }
    var eventFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var peopleFilter by rememberSaveable { mutableIntStateOf(PF_ALL) }
    var dayPlan by remember { mutableStateOf(false) }
    var pickEvent by remember { mutableStateOf(false) }
    var pdfSheet by remember { mutableStateOf(false) }
    val makePdf = rememberPdfMaker(o)
    // A yatra has its own tabs; its काम tab also holds the team and the contacts.
    val yatra = isYatra(o)
    var workPart by rememberSaveable { mutableIntStateOf(0) }

    DarkStatusIcons(dark = tab != TAB_TODAY)

    val actions: @Composable () -> Unit = { OccasionActions(nav, o, canEdit, onPdf = { pdfSheet = true }) { dayPlan = true } }
    val tabs = if (yatra) listOf(
        Triple(s.tabToday, Icons.Default.Home, TAB_TODAY),
        Triple(s.partJourney, Icons.Default.Train, TAB_ROUTE),
        Triple(s.partStay, Icons.Default.Hotel, TAB_STAY),
        Triple(s.yatris, Icons.Default.Group, TAB_YATRIS),
        Triple(s.tabDuties, Icons.Default.TaskAlt, TAB_DUTIES),
    ) else listOf(
        Triple(s.tabToday, Icons.Default.Home, TAB_TODAY),
        Triple(s.tabEvents, Icons.Default.CalendarMonth, TAB_EVENTS),
        Triple(s.tabDuties, Icons.Default.TaskAlt, TAB_DUTIES),
        Triple(s.tabPeople, Icons.Default.Group, TAB_PEOPLE),
        Triple(s.tabArrange, Icons.Default.Hotel, TAB_VENDORS),
    )
    // A tab that this kind of plan does not have (say, after a plan became a yatra) falls back to आज.
    if (tabs.none { it.third == tab }) tab = TAB_TODAY

    Scaffold(
        topBar = {
            if (tab != TAB_TODAY) TabTopBar(tabs.firstOrNull { it.third == tab }?.first ?: o.name, o.name, onBack = { nav.popBackStack() }, actions = actions)
        },
        bottomBar = {
            Column {
                // "Your duty changed" until you tap seen (live plans).
                MyChangesBanner(o, profile.phone) { dutyFilter = DF_MINE; eventFilter = null; workPart = 0; tab = TAB_DUTIES }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                // Big buttons at the bottom are easy to reach with one hand.
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    tabs.forEach { (label, icon, id) ->
                        NavigationBarItem(
                            selected = tab == id,
                            onClick = { tab = id },
                            icon = { Icon(icon, contentDescription = null) },
                            label = {
                                Text(
                                    label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (tab == id) FontWeight.Bold else FontWeight.Medium,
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
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
            if (canEdit && tab == TAB_YATRIS) ExtendedFloatingActionButton(
                onClick = { nav.navigate(Routes.addGuest(o.id, "-")) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addYatri) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
            if (canEdit && tab == TAB_DUTIES && (!yatra || workPart == 0) && o.events.isNotEmpty()) ExtendedFloatingActionButton(
                onClick = {
                    val only = eventFilter?.let { id -> o.events.firstOrNull { it.id == id } } ?: o.events.singleOrNull()
                    if (only != null) nav.navigate(Routes.duty(o.id, only.id, "new")) else pickEvent = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addDuty) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
        },
    ) { pad ->
        // The आज tab draws its own coloured band behind the status bar.
        val inner = if (tab == TAB_TODAY) PaddingValues(bottom = pad.calculateBottomPadding()) else pad
        Column(Modifier.fillMaxSize().padding(inner)) {
            when (tab) {
                TAB_TODAY -> TodayTab(
                    nav, o, me, canEdit,
                    onBack = { nav.popBackStack() },
                    actions = actions,
                    showNoOne = { dutyFilter = DF_NO_ONE; eventFilter = null; workPart = 0; tab = TAB_DUTIES },
                    showNoNumber = {
                        peopleFilter = PF_NO_NUMBER
                        if (yatra) { workPart = 1; tab = TAB_DUTIES } else tab = TAB_PEOPLE
                    },
                    showYatris = { tab = TAB_YATRIS },
                )
                TAB_EVENTS -> EventsTab(nav, o, me, canEdit)
                TAB_DUTIES -> if (yatra) YatraWorkTab(
                    workPart, { workPart = it },
                    work = { DutiesTab(nav, o, me, canEdit, dutyFilter, { dutyFilter = it }, eventFilter, { eventFilter = it }, onPdf = { pdfSheet = true }) },
                    team = { PeopleTab(nav, o, canEdit, peopleFilter, setFilter = { peopleFilter = it }, makePdf = makePdf, openPdf = { pdfSheet = true }) },
                    contacts = { VendorsTab(o, canEdit) },
                ) else DutiesTab(nav, o, me, canEdit, dutyFilter, { dutyFilter = it }, eventFilter, { eventFilter = it }, onPdf = { pdfSheet = true })
                TAB_PEOPLE -> PeopleTab(nav, o, canEdit, peopleFilter, setFilter = { peopleFilter = it }, makePdf = makePdf, openPdf = { pdfSheet = true })
                TAB_ROUTE -> JourneyPart(nav, o, canEdit)
                TAB_STAY -> StayOverview(nav, o, canEdit, makePdf)
                TAB_YATRIS -> YatrisTab(nav, o, canEdit)
                else -> ArrangeTab(nav, o, canEdit, makePdf)
            }
        }
    }
    if (dayPlan) DayPlanDialog(o) { dayPlan = false }
    if (pdfSheet) PdfSheet(o, makePdf) { pdfSheet = false }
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

/** Share menu (invite, update, day plan) and the occasion's settings, shown in every tab's top bar. */
@Composable
private fun OccasionActions(nav: NavController, o: Occasion, canEdit: Boolean, onPdf: () -> Unit, onDayPlan: () -> Unit) {
    val s = S
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    var liveDialog by remember { mutableStateOf(false) }
    val links by Live.links.collectAsState()
    val live = links[o.id]
    Box {
        IconButton(onClick = { menu = true }) { Icon(Icons.Default.Share, contentDescription = s.share) }
        if (live != null) LiveDot(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 10.dp))
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            // A live plan is shared once with its two links; the plan file is no longer needed.
            if (live != null) {
                DropdownMenuItem(
                    text = { Column { Text(s.liveLinksMenu, fontWeight = FontWeight.SemiBold); Text(s.liveLinksMenuHelp, style = MaterialTheme.typography.bodySmall) } },
                    leadingIcon = { Icon(Icons.Default.CloudDone, contentDescription = null, tint = LeafGreen) },
                    onClick = { menu = false; liveDialog = true },
                )
            } else if (canEdit && Live.available && !o.sample) {
                DropdownMenuItem(
                    text = { Column { Text(s.liveMenu, fontWeight = FontWeight.SemiBold); Text(s.liveMenuHelp, style = MaterialTheme.typography.bodySmall) } },
                    leadingIcon = { Icon(Icons.Default.CloudUpload, contentDescription = null, tint = LeafGreen) },
                    onClick = { menu = false; liveDialog = true },
                )
            }
            if (canEdit && live == null) {
                DropdownMenuItem(
                    text = { Column { Text(s.inviteTeam, fontWeight = FontWeight.SemiBold); Text(s.inviteTeamHelp, style = MaterialTheme.typography.bodySmall) } },
                    leadingIcon = { Icon(Icons.Default.GroupAdd, contentDescription = null) },
                    onClick = { menu = false; WhatsApp.share(context, Messages.invite(o, s)) },
                )
            }
            if (live == null) DropdownMenuItem(
                text = { Column { Text(s.shareUpdate, fontWeight = FontWeight.SemiBold); Text(s.shareUpdateHelp, style = MaterialTheme.typography.bodySmall) } },
                leadingIcon = { Icon(Icons.Default.Sync, contentDescription = null) },
                onClick = { menu = false; WhatsApp.share(context, Messages.update(o, s)) },
            )
            DropdownMenuItem(
                text = { Column { Text(s.shareDayPlan, fontWeight = FontWeight.SemiBold); Text(s.shareDayPlanHelp, style = MaterialTheme.typography.bodySmall) } },
                leadingIcon = { Icon(Icons.Default.Today, contentDescription = null) },
                onClick = { menu = false; onDayPlan() },
            )
            DropdownMenuItem(
                text = { Column { Text(s.pdfDownload, fontWeight = FontWeight.SemiBold); Text(s.pdfDownloadHelp, style = MaterialTheme.typography.bodySmall) } },
                leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                onClick = { menu = false; onPdf() },
            )
            // The whole plan as one file, also for a live plan (whose share-file option is hidden).
            if (canEdit) DropdownMenuItem(
                text = { Column { Text(s.exportPlan, fontWeight = FontWeight.SemiBold); Text(s.exportPlanHelp, style = MaterialTheme.typography.bodySmall) } },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                onClick = { menu = false; PlanExport.share(context, o, s.exportPlan) },
            )
        }
    }
    if (canEdit) IconButton(onClick = { nav.navigate(Routes.occSettings(o.id)) }) {
        Icon(Icons.Default.MoreVert, contentDescription = s.settings)
    } else {
        // Karyakartas (and everyone once it has ended) can still leave the aayojan.
        CareMenu(nav, o)
    }
    if (liveDialog) {
        if (live != null) LiveLinksDialog(o, live) { liveDialog = false } else GoLiveDialog(o) { liveDialog = false }
    }
}

private const val TAB_TODAY = 0
private const val TAB_EVENTS = 1
private const val TAB_DUTIES = 2
private const val TAB_PEOPLE = 3
private const val TAB_VENDORS = 4
// A yatra's own tabs (with आज and काम shared with every plan).
private const val TAB_ROUTE = 5
private const val TAB_STAY = 6
private const val TAB_YATRIS = 7

private const val DF_ALL = 0
private const val DF_MINE = 1
private const val DF_NO_ONE = 2
private const val DF_TODO = 3
private const val DF_CHECK = 4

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
        if (o.ended) Text(s.endedNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        else if (!canEdit) Text(s.readOnlyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Events as a timeline: pick a day at the top; "throughout" events sit in a small row above. */
@Composable
private fun EventsTab(nav: NavController, o: Occasion, me: Person?, canEdit: Boolean) {
    val s = S
    val today = LocalDate.now()
    val general = o.events.filter { it.general }
    val dated = o.events.filter { !it.general && it.localDate() != null }
    val undated = o.events.filter { !it.general && it.localDate() == null }
    val days = dated.mapNotNull { it.localDate() }.distinct().sorted()
    val main = mainDay(o)?.first
    val firstPick = when {
        today in days -> today.toString()
        else -> days.firstOrNull { it.isAfter(today) }?.toString() ?: ALL_DAYS
    }
    var picked by rememberSaveable(o.id) { mutableStateOf(firstPick) }
    val shown = if (picked == ALL_DAYS) days else days.filter { it.toString() == picked }
    val open: (Event) -> Unit = { e -> nav.navigate(Routes.event(o.id, e.id)) }
    val byTime = compareBy<Event> { it.time.ifBlank { "99" } }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (days.isNotEmpty()) item(key = "days") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 6.dp)) {
                item { DayChip(s.filterAll, dated.size.toString(), picked == ALL_DAYS, false) { picked = ALL_DAYS } }
                items(days, key = { it.toString() }) { d ->
                    DayChip(Fmt.weekdayShort(d, s), d.dayOfMonth.toString(), picked == d.toString(), d == main) { picked = d.toString() }
                }
            }
        }
        if (general.isNotEmpty()) item(key = "throughout") {
            Column(Modifier.padding(top = 6.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.throughoutShort, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                general.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { e -> ThroughoutTile(e, { open(e) }, Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        if (o.events.isEmpty()) item(key = "empty") { EmptyState(s.noEvents) }
        shown.forEach { d ->
            item(key = "h-$d") { DayLabel(Fmt.dayLong(d, s) + if (d == today) " · " + s.today else "") }
            items(dated.filter { it.localDate() == d }.sortedWith(byTime), key = { it.id }) { e ->
                TimelineEvent(o, e, me, canEdit) { open(e) }
            }
        }
        if (picked == ALL_DAYS && undated.isNotEmpty()) {
            item(key = "h-none") { DayLabel(s.noDate) }
            items(undated, key = { it.id }) { e -> TimelineEvent(o, e, me, canEdit) { open(e) } }
        }
        item(key = "note") { Box(Modifier.padding(top = 16.dp)) { PlanNote(o, canEdit) } }
    }
}

private const val ALL_DAYS = "all"

@Composable
private fun DayLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(top = 14.dp, bottom = 4.dp, start = 4.dp),
    )
}

/** Every duty in one list, day by day and in time order, with filters for mine / no one yet / one event. */
@Composable
private fun DutiesTab(
    nav: NavController, o: Occasion, me: Person?, canEdit: Boolean,
    filter: Int, setFilter: (Int) -> Unit,
    eventFilter: String?, setEventFilter: (String?) -> Unit,
    onPdf: () -> Unit,
) {
    val s = S
    var eventMenu by remember { mutableStateOf(false) }
    var byStage by rememberSaveable { mutableStateOf(o.events.any { it.journey != null }) }
    // सेवा पारी turns live on their own page; only "mine" shows them here, so each person sees their turns.
    val events = sortedEvents(o).filter { it.seva == null || filter == DF_MINE }
    val filterEvent = eventFilter?.let { id -> o.events.firstOrNull { it.id == id } }
    val everything = o.allDuties().filter { (e, _) -> filterEvent == null || e.id == filterEvent.id }
    val all = everything.filter { (e, _) -> e.seva == null }
    val mineCount = if (me == null) 0 else everything.count { me.id in it.second.personIds }
    val noOneCount = all.count { it.second.personIds.isEmpty() }
    val todoCount = all.count { it.second.status != Duty.DONE }
    val checkCount = all.count { it.second.status == Duty.CHECK }

    val rows = (if (filter == DF_MINE) everything else all)
        .filter { (_, d) ->
            when (filter) {
                DF_MINE -> me != null && me.id in d.personIds
                DF_NO_ONE -> d.personIds.isEmpty()
                DF_TODO -> d.status != Duty.DONE
                DF_CHECK -> d.status == Duty.CHECK
                else -> true
            }
        }
        .map { (e, d) ->
            val start = d.startDate() ?: e.localDate()
            val (time, repeats) = dutyTiming(e, d)
            DutyRow(e, d, start, time, repeats)
        }
    val order = compareBy<DutyRow>({ it.time ?: LocalTime.MIN }, { it.e.name }, { it.d.title })
    val throughout = rows.filter { it.repeats || (it.start == null && it.e.general) }.sortedWith(compareBy<DutyRow>({ it.start ?: LocalDate.MIN }).then(order))
    val byDay = rows.filter { !it.repeats && it.start != null }.groupBy { it.start!! }.toSortedMap()
    val undated = rows.filter { !it.repeats && it.start == null && !it.e.general }.sortedWith(order)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "filters") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (me != null) CountChip(s.filterMine, mineCount, filter == DF_MINE) { setFilter(if (filter == DF_MINE) DF_ALL else DF_MINE) }
                if (canEdit) CountChip(s.filterNoOne, noOneCount, filter == DF_NO_ONE) { setFilter(if (filter == DF_NO_ONE) DF_ALL else DF_NO_ONE) }
                CountChip(s.filterAll, all.size, filter == DF_ALL) { setFilter(DF_ALL) }
                if (all.any { it.second.status.isNotBlank() }) {
                    CountChip(s.statusTodo, todoCount, filter == DF_TODO) { setFilter(if (filter == DF_TODO) DF_ALL else DF_TODO) }
                    if (checkCount > 0) CountChip(s.statusCheck, checkCount, filter == DF_CHECK) { setFilter(if (filter == DF_CHECK) DF_ALL else DF_CHECK) }
                }
                FilterChip(
                    selected = byStage,
                    onClick = { byStage = !byStage },
                    label = { Text(s.byStage) },
                    shape = RoundedCornerShape(12.dp),
                )
                Box {
                    FilterChip(
                        selected = filterEvent != null,
                        onClick = { eventMenu = true },
                        label = { Text(filterEvent?.name ?: s.allEvents, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                    )
                    DropdownMenu(expanded = eventMenu, onDismissRequest = { eventMenu = false }) {
                        DropdownMenuItem(text = { Text(s.allEvents) }, onClick = { eventMenu = false; setEventFilter(null) })
                        events.filter { it.seva == null }.forEach { e ->
                            DropdownMenuItem(text = { Text(e.name) }, onClick = { eventMenu = false; setEventFilter(e.id) })
                        }
                    }
                }
                AssistChip(
                    onClick = onPdf,
                    label = { Text("PDF") },
                    leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = s.pdfDownload, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
        if (isYatra(o) && filterEvent == null && (canEdit || o.sevas().isNotEmpty())) item(key = "seva") { SevaEntryCard(nav, o) }
        if (rows.isEmpty()) item(key = "empty") { EmptyState(if (filter == DF_MINE) s.noUpcomingDuties else s.noDuties) }

        fun section(key: String, title: String, list: List<DutyRow>) {
            if (list.isEmpty()) return
            item(key = "h-$key") { DayLabel(title) }
            items(list, key = { "${it.e.id}/${it.d.id}" }) { r ->
                DutyCard(o, r.e, r.d, me, onClick = { nav.navigate(Routes.duty(o.id, r.e.id, r.d.id)) }, showEvent = filterEvent == null)
            }
        }
        if (byStage) {
            // One section per event, in the order the yatra runs; tasks keep their order within it.
            events.forEach { e ->
                val list = rows.filter { it.e.id == e.id }.sortedWith(compareBy<DutyRow>({ it.start ?: LocalDate.MIN }).then(order))
                val done = list.count { it.d.status == Duty.DONE }
                section("ev-${e.id}", e.name + if (done > 0) " · $done/${list.size}" else "", list)
            }
        } else {
            section("all", s.throughoutOccasion, throughout)
            byDay.forEach { (day, list) -> section(day.toString(), Fmt.date(day, s), list.sortedWith(order)) }
            section("none", s.noDate, undated)
        }
        item(key = "note") { Box(Modifier.padding(top = 12.dp)) { PlanNote(o, canEdit) } }
    }
}

private class DutyRow(val e: Event, val d: Duty, val start: LocalDate?, val time: LocalTime?, val repeats: Boolean)

// ---------------- Vendors ----------------

/** व्यवस्था: where guests stay, trains and buses, and the vendors. */
@Composable
private fun ArrangeTab(nav: NavController, o: Occasion, canEdit: Boolean, makePdf: com.utkarshkabra.mangalsarthi.ui.components.PdfMaker) {
    val s = S
    // 0 ठहरना, 1 सफ़र, 2 वेंडर. Opens on the part that has something in it.
    var part by rememberSaveable {
        mutableIntStateOf(
            when {
                o.stays.isNotEmpty() || o.guests.isNotEmpty() -> 0
                o.events.any { it.journey != null } -> 1
                o.vendors.isNotEmpty() -> 2
                else -> 0
            },
        )
    }
    Column(Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            listOf(s.partStay, s.partJourney, s.partVendors).forEachIndexed { i, label ->
                SegmentedButton(
                    selected = part == i,
                    onClick = { part = i },
                    shape = SegmentedButtonDefaults.itemShape(i, 3),
                ) { Text(label, fontWeight = if (part == i) FontWeight.Bold else FontWeight.Medium, maxLines = 1) }
            }
        }
        when (part) {
            0 -> StayOverview(nav, o, canEdit, makePdf)
            1 -> JourneyPart(nav, o, canEdit)
            else -> VendorsTab(o, canEdit)
        }
    }
}

/** A yatra's काम tab: the work list, the team and the contacts, one at a time. */
@Composable
private fun YatraWorkTab(
    part: Int, setPart: (Int) -> Unit,
    work: @Composable () -> Unit, team: @Composable () -> Unit, contacts: @Composable () -> Unit,
) {
    val s = S
    Column(Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            listOf(s.tabDuties, s.yatraTeam, s.yatraContacts).forEachIndexed { i, label ->
                SegmentedButton(
                    selected = part == i,
                    onClick = { setPart(i) },
                    shape = SegmentedButtonDefaults.itemShape(i, 3),
                ) { Text(label, fontWeight = if (part == i) FontWeight.Bold else FontWeight.Medium, maxLines = 1) }
            }
        }
        Column(Modifier.weight(1f)) {
            when (part) {
                0 -> work()
                1 -> team()
                else -> contacts()
            }
        }
    }
}

@Composable
private fun VendorsTab(o: Occasion, canEdit: Boolean) {
    val s = S
    var editing by remember { mutableStateOf<Vendor?>(null) }
    var onlyMissing by rememberSaveable { mutableStateOf(false) }
    val missing = o.vendors.count { it.phone.isBlank() }
    val list = o.vendors.filter { !onlyMissing || it.phone.isBlank() }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CountChip(s.filterAll, o.vendors.size, !onlyMissing) { onlyMissing = false }
                if (missing > 0) CountChip(s.filterNeedsNumber, missing, onlyMissing) { onlyMissing = !onlyMissing }
                if (canEdit) AssistChip(
                    onClick = { editing = Vendor(Ids.new(), "") },
                    label = { Text(s.addVendor) },
                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
        if (o.vendors.isEmpty()) item { EmptyState(s.noVendors) }
        // Two tiles per row; both tiles in a row are the same height.
        items(list.chunked(2), key = { row -> row.first().id }) { row ->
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
            // "एंकर – काव्या शर्मा" already holds the name; don't say it twice.
            if (v.name.isNotBlank() && !v.category.contains(v.name.trim())) Text(v.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
