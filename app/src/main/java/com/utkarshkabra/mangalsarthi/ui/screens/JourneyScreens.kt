@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.utkarshkabra.mangalsarthi.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Journey
import com.utkarshkabra.mangalsarthi.data.Journeys
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Stop
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.StatusPill
import com.utkarshkabra.mangalsarthi.ui.components.TimeField
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion

/*
 * Trains and buses of a yatra. Each ride is an event; its stations are kept with it, and every station
 * with tea or food is one of the event's duties, so it gets people, samagri and alarms like any duty.
 */

private val FoodBg = Color(0xFFFFF0CC)
private val FoodFg = Color(0xFF7A4B00)
private val FoodDot = Color(0xFFE89B00)

/** The सफ़र part of व्यवस्था: every ride in travel order. */
@Composable
fun JourneyPart(nav: NavController, o: Occasion, canEdit: Boolean) {
    val s = S
    val rides = Journeys.of(o)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (canEdit) item(key = "add") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { nav.navigate(Routes.rideEdit(o.id, "-")) },
                    label = { Text(s.addRide) },
                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                )
                AssistChip(
                    onClick = { nav.navigate(Routes.yatraPack(o.id)) },
                    label = { Text(s.fillFromPack) },
                    leadingIcon = { Icon(Icons.Default.TableView, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
        if (rides.isEmpty()) item(key = "empty") {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Train, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(8.dp))
                Text(s.noRides, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(s.noRidesHelp, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(rides, key = { it.id }) { e -> RideCard(o, e) { nav.navigate(Routes.ride(o.id, e.id)) } }
    }
}

@Composable
private fun RideCard(o: Occasion, e: Event, onClick: () -> Unit) {
    val s = S
    val j = e.journey ?: return
    val food = e.duties.filter { it.stopId.isNotBlank() }
    val noOne = food.count { it.personIds.isEmpty() }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(if (j.mode == Journey.BUS) Icons.Default.DirectionsBus else Icons.Default.Train, MaterialTheme.colorScheme.primary, 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(e.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(rideWhen(e, j, s), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (food.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FoodTag(s.foodStops(food.size))
                    if (noOne > 0) Text("$noOne " + s.noOneFood, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** "शनि 20 दिस · 10:45 रात → 2:52 दोपहर (दिन 2)". */
private fun rideWhen(e: Event, j: Journey, s: Strings): String {
    val first = j.stops.firstOrNull()
    val last = j.stops.lastOrNull()
    val start = Dates.parseTime(first?.let { it.depart.ifBlank { it.arrive } }.orEmpty())?.let { Fmt.time(it, s) }
    val end = Dates.parseTime(last?.let { it.arrive.ifBlank { it.depart } }.orEmpty())?.let { Fmt.time(it, s) }
    val day = e.localDate()?.let { Fmt.dateShort(it, s) }
    val span = listOfNotNull(start, end).joinToString(" → ") + if (last != null && last.day > 0 && end != null) " (${s.dayN(last.day + 1)})" else ""
    return listOfNotNull(day, span.ifBlank { null }).joinToString(" · ")
}

@Composable
private fun FoodTag(text: String) {
    Surface(color = FoodBg, shape = RoundedCornerShape(50)) {
        Text(text, color = FoodFg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp))
    }
}

// ---------- One ride ----------

@Composable
fun RideScreen(nav: NavController, occId: String, eventId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val e = o.events.firstOrNull { it.id == eventId }
    val j = e?.journey
    var onlyFood by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        topBar = {
            MsTopBar(e?.name ?: s.partJourney, subtitle = o.name, onBack = { nav.popBackStack() }, actions = {
                if (canEdit && e != null) IconButton(onClick = { nav.navigate(Routes.rideEdit(o.id, e.id)) }) {
                    Icon(Icons.Default.Edit, contentDescription = s.edit)
                }
            })
        },
    ) { pad ->
        if (e == null || j == null) { Box(Modifier.padding(pad)) { EmptyState(s.rideGone) }; return@Scaffold }
        val foodByStop = e.duties.filter { it.stopId.isNotBlank() }.associateBy { it.stopId }
        val stops = if (onlyFood) j.stops.filter { it.food.isNotBlank() || it == j.stops.first() || it == j.stops.last() } else j.stops
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
        ) {
            item(key = "head") {
                Card(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (j.mode == Journey.BUS) Icons.Default.DirectionsBus else Icons.Default.Train, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(Journeys.title(j), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(rideWhen(e, j, s), style = MaterialTheme.typography.bodyMedium)
                        val food = j.stops.count { it.food.isNotBlank() }
                        if (food > 0) FilterChip(
                            selected = onlyFood,
                            onClick = { onlyFood = !onlyFood },
                            label = { Text(s.onlyFood + " · " + food) },
                            leadingIcon = { Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }
            // Who sits where on this train or bus.
            item(key = "coaches") {
                val tickets = o.guests.mapNotNull { it.ticket(e.id) }
                Card(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { nav.navigate(Routes.coaches(o.id, e.id)) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.coachList, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (tickets.isEmpty()) s.noTicketsYet else s.onRideLine(tickets.count { it.onRide }, tickets.count { it.seated }),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
            var lastDay = -1
            stops.forEachIndexed { i, st ->
                if (st.day != lastDay) {
                    lastDay = st.day
                    item(key = "day-${st.day}") {
                        val date = e.localDate()?.plusDays(st.day.toLong())
                        Text(
                            listOfNotNull(s.dayN(st.day + 1), date?.let { Fmt.date(it, s) }).joinToString(" · "),
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp),
                        )
                    }
                }
                item(key = st.id) {
                    StopRow(o, st, last = i == stops.lastIndex, duty = foodByStop[st.id]) { dutyId ->
                        nav.navigate(Routes.duty(o.id, e.id, dutyId))
                    }
                }
            }
        }
    }
}

@Composable
private fun StopRow(o: Occasion, st: Stop, last: Boolean, duty: com.utkarshkabra.mangalsarthi.data.Duty?, openDuty: (String) -> Unit) {
    val s = S
    val food = st.food.isNotBlank()
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(Modifier.width(22.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            if (!last) Box(Modifier.padding(top = 14.dp).width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
            Box(
                Modifier.padding(top = if (food) 12.dp else 10.dp).size(if (food) 14.dp else 10.dp).clip(CircleShape)
                    .background(if (food) FoodDot else MaterialTheme.colorScheme.outline),
            )
        }
        Spacer(Modifier.width(8.dp))
        val body: @Composable ColumnScope.() -> Unit = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(st.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = if (food) FontWeight.Bold else FontWeight.Medium)
                val a = Dates.parseTime(st.arrive)?.let { Fmt.time(it, s) }
                val d = Dates.parseTime(st.depart)?.let { Fmt.time(it, s) }
                Text(listOfNotNull(a, d).distinct().joinToString(" – "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (food) Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FoodTag(st.food)
                val team = duty?.personIds?.mapNotNull { o.person(it)?.name }.orEmpty()
                Text(
                    listOfNotNull(team.joinToString(", ").ifBlank { s.noOneFood }, st.halt()?.let { s.haltMin(it) }).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (team.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (duty != null) StatusPill(duty)
            }
        }
        if (food && duty != null) {
            Card(
                Modifier.weight(1f).padding(vertical = 4.dp).clickable { openDuty(duty.id) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) { Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), content = body) }
        } else {
            Column(Modifier.weight(1f).padding(vertical = 6.dp), content = body)
        }
    }
}

// ---------- Adding or changing a ride ----------

/** [eventId] is "-" for a new ride. */
@Composable
fun RideEditScreen(nav: NavController, occId: String, eventId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val old = o.events.firstOrNull { it.id == eventId }
    val oldJ = old?.journey
    var mode by rememberSaveable { mutableStateOf(oldJ?.mode ?: Journey.TRAIN) }
    var number by rememberSaveable { mutableStateOf(oldJ?.number.orEmpty()) }
    var name by rememberSaveable { mutableStateOf(if (old != null && oldJ != null && old.name != Journeys.title(oldJ)) old.name else "") }
    var date by rememberSaveable { mutableStateOf(old?.date.orEmpty()) }
    val stops = remember { mutableStateListOf<Stop>().apply { addAll(oldJ?.stops.orEmpty()) } }
    var paste by remember { mutableStateOf("") }
    var showPaste by remember { mutableStateOf(oldJ == null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val canSave = stops.size >= 2 && stops.all { it.name.isNotBlank() }

    Scaffold(
        topBar = { MsTopBar(old?.name ?: s.addRide, subtitle = o.name, onBack = { nav.popBackStack() }) },
        bottomBar = {
            SaveBar(s.saveRide, enabled = canSave, onSave = {
                Journeys.save(o.id, old?.id, date, Journey(mode, number.trim(), stops.toList()), name.trim())
                nav.popBackStack()
            })
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(Journey.TRAIN to s.train, Journey.BUS to s.bus).forEachIndexed { i, (code, label) ->
                    SegmentedButton(
                        selected = mode == code,
                        onClick = { mode = code },
                        shape = SegmentedButtonDefaults.itemShape(i, 2),
                        icon = { Icon(if (code == Journey.BUS) Icons.Default.DirectionsBus else Icons.Default.Train, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    ) { Text(label) }
                }
            }
            OutlinedTextField(number, { number = it }, label = { Text(s.trainNumber) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            DateField(s.firstDay, date) { date = it }
            OutlinedTextField(
                name, { name = it }, label = { Text(s.rideName) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(Journeys.title(Journey(mode, number.trim(), stops.toList()))) },
            )

            // ---- Paste a chart ----
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().clickable { showPaste = !showPaste }, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(s.pasteChart, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    }
                    if (showPaste) {
                        Text(s.pasteChartHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(paste, { paste = it }, minLines = 4, modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Miraj Junction  10:40 PM  10:45 PM  Milk") })
                        OutlinedButton(
                            onClick = {
                                val read = Journeys.parse(paste)
                                if (read.isEmpty()) Toast.makeText(context, s.nothingRead, Toast.LENGTH_SHORT).show()
                                else {
                                    stops.clear(); stops.addAll(read); paste = ""; showPaste = false
                                    Toast.makeText(context, s.readStations(read.size), Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = paste.isNotBlank(),
                            shape = RoundedCornerShape(50),
                        ) { Text(s.readChart) }
                    }
                }
            }

            // ---- Stations ----
            Text(s.stations + " · " + stops.size, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            stops.forEachIndexed { i, st ->
                StopEditor(i + 1, st, onChange = { stops[i] = it }, onDelete = { stops.removeAt(i) })
            }
            OutlinedButton(onClick = { stops.add(Stop(Ids.new(), "")) }, shape = RoundedCornerShape(50)) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" " + s.addStation)
            }
            if (old != null) TextButton(onClick = { confirmDelete = true }) { Text(s.deleteRide, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (confirmDelete && old != null) {
        ConfirmDelete(old.name, onConfirm = {
            confirmDelete = false
            Repo.deleteEvent(o.id, old.id)
            nav.popBackStack()
        }, onDismiss = { confirmDelete = false })
    }
}

@Composable
private fun StopEditor(n: Int, st: Stop, onChange: (Stop) -> Unit, onDelete: () -> Unit) {
    val s = S
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$n", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(26.dp))
                OutlinedTextField(st.name, { onChange(st.copy(name = it)) }, label = { Text(s.station) }, singleLine = true, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error) }
            }
            TimeField(s.arrives, st.arrive) { onChange(st.copy(arrive = it)) }
            TimeField(s.departs, st.depart) { onChange(st.copy(depart = it)) }
            OutlinedTextField(st.food, { onChange(st.copy(food = it)) }, label = { Text(s.foodHere) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                s.foodWords.forEach { f ->
                    FilterChip(selected = st.food == f, onClick = { onChange(st.copy(food = if (st.food == f) "" else f)) }, label = { Text(f) })
                }
            }
        }
    }
}
