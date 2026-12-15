@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Journey
import com.utkarshkabra.mangalsarthi.data.Journeys
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import java.time.LocalDateTime

/*
 * The yatra's own home: the next food stop, the route (every train and bus), the places to stay,
 * the yatris and the work list stage by stage. Everything opens the screen that already handles it.
 */

/** A plan is a yatra when it was made as one, has a train or bus, or is called a yatra. */
fun isYatra(o: Occasion): Boolean =
    o.kind == Occasion.YATRA || o.events.any { it.journey != null } ||
        Regex("""(?i)yatra|yaatra|jatra|यात्रा|जात्रा""").containsMatchIn(o.name)

/** On the आज tab of a yatra: one big card into the yatra plan. */
@Composable
fun YatraCard(nav: NavController, o: Occasion) {
    if (!isYatra(o)) return
    val s = S
    val all = o.allDuties()
    Card(
        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.yatra(o.id)) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Default.Train, MaterialTheme.colorScheme.primary, 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.yatraPlan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    s.yatraSummary(Journeys.of(o).size, o.stays.size, all.size, all.count { it.second.status == Duty.DONE }),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = s.openYatra)
        }
    }
}

@Composable
fun YatraScreen(nav: NavController, occId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val rides = Journeys.of(o)
    val now = LocalDateTime.now()
    // The next tea or meal on a train or bus that is still ahead.
    val nextFood = o.allDuties()
        .filter { (_, d) -> d.stopId.isNotBlank() && d.status != Duty.DONE }
        .mapNotNull { (e, d) ->
            val day = d.startDate() ?: return@mapNotNull null
            val at = LocalDateTime.of(day, d.localTime() ?: java.time.LocalTime.NOON)
            if (at.isBefore(now)) null else Triple(e, d, at)
        }
        .minByOrNull { it.third }
    val stages = sortedEvents(o).filter { it.duties.isNotEmpty() }

    Scaffold(
        topBar = {
            MsTopBar(o.name, subtitle = s.yatraPlan, onBack = { nav.popBackStack() }, actions = {
                // Team, sharing, all duties and settings live in the full plan.
                TextButton(onClick = { nav.navigate(Routes.occ(o.id)) }) {
                    Text(s.fullPlan, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            })
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            nextFood?.let { (e, d, at) ->
                item(key = "next") {
                    Card(
                        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.duty(o.id, e.id, d.id)) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Restaurant, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.nextFood, style = MaterialTheme.typography.labelLarge)
                                Text(d.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val team = d.personIds.mapNotNull { o.person(it)?.name }
                                Text(
                                    listOf(Fmt.dateShort(at.toLocalDate(), s) + " " + Fmt.time(at.toLocalTime(), s), team.joinToString(", ").ifBlank { s.noOneFood })
                                        .joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }

            // ---- Route ----
            item(key = "h-route") { Heading(s.yatraRoute) }
            if (rides.isEmpty()) item(key = "no-rides") { Text(s.noRidesShort, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(rides, key = { "r-" + it.id }) { e -> RideRow(o, e) { nav.navigate(Routes.ride(o.id, e.id)) } }
            if (canEdit) item(key = "add-ride") {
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

            // ---- Places to stay ----
            item(key = "h-stay") { Heading(s.yatraStays) }
            if (o.stays.isEmpty()) item(key = "no-stay") { Text(s.noPlacesYet, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(o.stays, key = { "s-" + it.id }) { st ->
                val placed = st.rooms.sumOf { o.headcount(it.id) }
                Tile(Icons.Default.Hotel, st.name, s.stayLine(st.rooms.size, st.rooms.sumOf { it.capacity }, placed)) {
                    nav.navigate(Routes.stay(o.id, st.id))
                }
            }

            // ---- Yatris ----
            item(key = "yatris") {
                Tile(Icons.Default.Group, s.yatris, s.yatrisLine(o.guests.sumOf { it.count }, o.waitingGuests().sumOf { it.count })) {
                    nav.navigate(Routes.guests(o.id, "all"))
                }
            }

            // ---- Work, stage by stage ----
            if (stages.isNotEmpty()) item(key = "h-work") { Heading(s.yatraWork) }
            items(stages, key = { "w-" + it.id }) { e -> StageRow(e) { nav.navigate(Routes.event(o.id, e.id)) } }
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(top = 10.dp, start = 4.dp),
    )
}

@Composable
private fun Tile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, line: String, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, MaterialTheme.colorScheme.primary, 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RideRow(o: Occasion, e: Event, onClick: () -> Unit) {
    val s = S
    val j = e.journey ?: return
    val food = e.duties.count { it.stopId.isNotBlank() }
    val line = listOfNotNull(
        e.localDate()?.let { Fmt.dateShort(it, s) },
        Dates.parseTime(e.time)?.let { Fmt.time(it, s) },
        if (food > 0) s.foodStops(food) else null,
    ).joinToString(" · ")
    Tile(if (j.mode == Journey.BUS) Icons.Default.DirectionsBus else Icons.Default.Train, e.name, line, onClick)
}

@Composable
private fun StageRow(e: Event, onClick: () -> Unit) {
    val done = e.duties.count { it.status == Duty.DONE }
    val total = e.duties.size
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(e.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$done / $total", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.outlineVariant)) {
                Box(
                    Modifier.fillMaxWidth(if (total == 0) 0f else done.toFloat() / total).fillMaxHeight().clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}
