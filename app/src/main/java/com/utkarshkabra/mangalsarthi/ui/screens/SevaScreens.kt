@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.utkarshkabra.mangalsarthi.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Sevas
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.PlanPdf
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.Avatar
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.RoundAction
import com.utkarshkabra.mangalsarthi.ui.components.SearchPill
import com.utkarshkabra.mangalsarthi.ui.components.TimeField
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.components.rememberPdfMaker
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/*
 * सेवा पारी: a seva kept going in turns (अखंड रामायण पाठ, bhajan). Only yatras have it.
 * The list of sevas, one seva turn by turn, who sits in a turn (with clashes), spreading people over the
 * turns, the आज row, the yatri page section, and the WhatsApp texts.
 */

// ---------- Text helpers ----------

/** "2 घंटे" or "90 मिनट". */
internal fun turnLength(s: Strings, minutes: Int): String = if (minutes % 60 == 0) s.sevaHours(minutes / 60) else s.sevaMinutesLabel(minutes)

/** "सुबह 6:00 – सुबह 8:00". */
internal fun turnRange(s: Strings, e: Event, d: Duty): String {
    val a = Sevas.turnStart(d) ?: return ""
    val b = Sevas.turnEnd(e, d) ?: return Fmt.time(a.toLocalTime(), s)
    return Fmt.time(a.toLocalTime(), s) + " – " + Fmt.time(b.toLocalTime(), s)
}

/** "27 Dec, सुबह 6:00 – सुबह 8:00". */
internal fun turnWhen(s: Strings, e: Event, d: Duty): String =
    listOf(Sevas.turnStart(d)?.let { Fmt.dateShort(it.toLocalDate(), s) }.orEmpty(), turnRange(s, e, d)).filter { it.isNotBlank() }.joinToString(", ")

/** "27 Dec सुबह 6:00 → 28 Dec सुबह 6:00". */
private fun sevaSpan(s: Strings, e: Event): String {
    val a = Sevas.start(e) ?: return ""
    val b = Sevas.end(e) ?: return Fmt.dateShort(a.toLocalDate(), s) + " " + Fmt.time(a.toLocalTime(), s)
    return Fmt.dateShort(a.toLocalDate(), s) + " " + Fmt.time(a.toLocalTime(), s) + " → " + Fmt.dateShort(b.toLocalDate(), s) + " " + Fmt.time(b.toLocalTime(), s)
}

private fun names(o: Occasion, d: Duty): String = d.personIds.mapNotNull { o.person(it)?.name }.joinToString(", ")

/** The whole schedule for WhatsApp, day by day. */
internal fun sevaScheduleText(s: Strings, o: Occasion, e: Event): String = buildString {
    append(s.sevaScheduleTitle(e.name)).append('\n').append(o.name)
    if (e.venue.isNotBlank()) append("\n📍 ").append(e.venue)
    val turns = Sevas.turnsOf(e)
    for ((day, list) in turns.groupBy { Sevas.turnStart(it)?.toLocalDate() }) {
        append("\n\n*").append(day?.let { Fmt.date(it, s) } ?: s.noDate).append('*')
        for (d in list) {
            append("\n🕐 ").append(turnRange(s, e, d)).append(": ")
            append(names(o, d).ifBlank { "______" })
        }
    }
}

/** One person's turns in every seva, for their own WhatsApp message. */
private fun personalText(s: Strings, o: Occasion, p: Person): String {
    val lines = o.sevas().flatMap { e -> Sevas.turnsOf(e).filter { p.id in it.personIds }.map { e to it } }
        .sortedBy { Sevas.turnStart(it.second) }
        .joinToString("\n") { (e, d) -> "• " + e.name + " — " + turnWhen(s, e, d) + if (e.venue.isNotBlank()) " (📍 ${e.venue})" else "" }
    return s.sevaPersonalMessage(p.name, o.name, lines)
}

// ---------- The list of sevas ----------

@Composable
fun SevaHubScreen(nav: NavController, occId: String, startAdding: Boolean) {
    val s = S
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    var adding by rememberSaveable { mutableStateOf(startAdding && canEdit) }
    val sevas = o.sevas()

    Scaffold(
        topBar = { MsTopBar(s.sevaPari, subtitle = o.name, onBack = { nav.popBackStack() }) },
        floatingActionButton = {
            if (canEdit) ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.sevaAdd) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Text(s.sevaBadgeHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (sevas.isEmpty()) item { EmptyState(s.sevaNone) }
            items(sevas, key = { it.id }) { e -> SevaCard(o, e) { nav.navigate(Routes.seva(o.id, e.id)) } }
        }
    }
    if (adding) SevaDialog(o, null) { id ->
        adding = false
        if (id != null) nav.navigate(Routes.seva(o.id, id))
    }
}

/** One seva on the list and the आज tab: name, when, who sits now and next, and turns still short. */
@Composable
private fun SevaCard(o: Occasion, e: Event, onClick: () -> Unit) {
    val s = S
    val (nowTurn, next) = Sevas.nowAndNext(e, LocalDateTime.now())
    val short = Sevas.short(e).size
    val clashes = remember(o) { Sevas.clashesIn(o, e).size }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(e.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(listOf(sevaSpan(s, e), e.venue).filter { it.isNotBlank() }.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (nowTurn != null) Text(s.sevaNow + " " + turnRange(s, e, nowTurn) + ": " + names(o, nowTurn).ifBlank { s.sevaEmptyTurn },
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = if (nowTurn.personIds.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
                if (next != null) Text(s.sevaNext + " " + turnWhen(s, e, next) + ": " + names(o, next).ifBlank { s.sevaEmptyTurn },
                    style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (nowTurn == null && next == null && e.duties.isNotEmpty()) Text(s.sevaOver, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val warn = listOfNotNull(if (short > 0) s.sevaShort(short) else null, if (clashes > 0) s.sevaClashCount(clashes) else null)
                if (warn.isNotEmpty()) Text("⚠ " + warn.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = FullFg, fontWeight = FontWeight.SemiBold)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ---------- The आज tab, the काम tab and the yatri page ----------

/** सेवा पारी on a yatra's आज tab: each seva's now and next, or a small badge to add one. */
@Composable
fun SevaTodayPart(nav: NavController, o: Occasion, canEdit: Boolean) {
    val s = S
    val sevas = o.sevas()
    if (sevas.isEmpty()) {
        if (!canEdit || o.noSeva) return
        OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.sevaPari, fontWeight = FontWeight.Bold)
                    Text(s.sevaBadgeHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Row {
                        TextButton(onClick = { nav.navigate(Routes.sevas(o.id, add = true)) }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.sevaAdd, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { Sevas.setNotNeeded(o.id, true) }) { Text(s.sevaNotNeeded, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
        return
    }
    Row(Modifier.fillMaxWidth().padding(top = 10.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(s.sevaPari, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
        if (canEdit) TextButton(onClick = { nav.navigate(Routes.sevas(o.id, add = true)) }) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(s.sevaAdd, style = MaterialTheme.typography.labelLarge)
        }
    }
    sevas.forEach { e -> SevaCard(o, e) { nav.navigate(Routes.seva(o.id, e.id)) } }
}

/** On a yatra's काम tab: the way to the सेवा पारी, which are kept out of the work list. */
@Composable
internal fun SevaEntryCard(nav: NavController, o: Occasion) {
    val s = S
    val sevas = o.sevas()
    val short = sevas.sumOf { Sevas.short(it).size }
    Card(
        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.sevas(o.id)) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SelfImprovement, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(s.sevaPari + if (sevas.isNotEmpty()) " · ${sevas.size}" else "", fontWeight = FontWeight.Bold)
                Text(
                    if (sevas.isEmpty()) s.sevaNone else sevas.joinToString(" · ") { it.name } + if (short > 0) "  ⚠ " + s.sevaShort(short) else "",
                    style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** On the yatri page: every turn this yatri has, in time order. */
@Composable
internal fun YatriSevaSection(nav: NavController, o: Occasion, g: Guest) {
    val s = S
    if (o.sevas().isEmpty()) return
    val p = Sevas.personFor(o, g)
    val turns = if (p == null) emptyList() else o.sevas().flatMap { e -> e.duties.filter { p.id in it.personIds }.map { e to it } }.sortedBy { Sevas.turnStart(it.second) }
    Text(s.sevaMine, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
    if (turns.isEmpty()) Text(s.sevaNoTurns, color = MaterialTheme.colorScheme.onSurfaceVariant)
    turns.forEach { (e, d) ->
        Card(
            Modifier.fillMaxWidth().clickable { nav.navigate(Routes.seva(o.id, e.id)) },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(e.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(turnWhen(s, e, d), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ---------- One seva, turn by turn ----------

@Composable
fun SevaScreen(nav: NavController, occId: String, eventId: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val e = o.events.firstOrNull { it.id == eventId && it.seva != null } ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    val makePdf = rememberPdfMaker(o)
    var editing by remember { mutableStateOf(false) }
    var turnFor by remember { mutableStateOf<String?>(null) }
    var spreading by remember { mutableStateOf(false) }
    var sendingEach by remember { mutableStateOf(false) }
    val seva = e.seva!!
    val turns = Sevas.turnsOf(e)
    val clashes = remember(o) { Sevas.clashesIn(o, e) }
    val short = Sevas.short(e)
    val now = LocalDateTime.now()

    Scaffold(
        topBar = {
            MsTopBar(e.name, subtitle = listOf(e.venue, o.name).filter { it.isNotBlank() }.joinToString(" · "), onBack = { nav.popBackStack() }) {
                IconButton(onClick = { makePdf(PlanPdf.Kind.SEVA, e.id) }) { Icon(Icons.Default.PictureAsPdf, contentDescription = s.pdfDownload) }
                if (canEdit) IconButton(onClick = { editing = true }) { Icon(Icons.Default.Edit, contentDescription = s.sevaEdit) }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(sevaSpan(s, e), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(s.sevaEvery(turnLength(s, seva.turnMin), seva.need), style = MaterialTheme.typography.bodyMedium)
                        Text(s.sevaFilled(turns.size - short.size, turns.size), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        if (short.isNotEmpty()) Text("⚠ " + s.sevaShort(short.size), color = FullFg, fontWeight = FontWeight.SemiBold)
                        if (clashes.isNotEmpty()) Text("⚠ " + s.sevaClashCount(clashes.size), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        if (e.notes.isNotBlank()) Text(e.notes, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (canEdit && short.isNotEmpty()) FilledTonalButton(onClick = { spreading = true }, shape = RoundedCornerShape(50)) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.sevaSpread, fontWeight = FontWeight.Bold)
                    }
                    AssistChip(
                        onClick = { WhatsApp.share(context, sevaScheduleText(s, o, e)) },
                        label = { Text(s.sevaShare) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp), tint = WhatsAppGreen) },
                        shape = RoundedCornerShape(12.dp),
                    )
                    if (canEdit && e.duties.any { it.personIds.isNotEmpty() }) AssistChip(
                        onClick = { sendingEach = true },
                        label = { Text(s.sevaSendEach) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp), tint = WhatsAppGreen) },
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            }
            turns.groupBy { Sevas.turnStart(it)?.toLocalDate() }.forEach { (day, list) ->
                item(key = "day-$day") {
                    Text(day?.let { Fmt.date(it, s) } ?: s.noDate, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 8.dp, start = 4.dp))
                }
                items(list, key = { it.id }) { d ->
                    val st = Sevas.turnStart(d)
                    val en = Sevas.turnEnd(e, d)
                    val isNow = st != null && en != null && !now.isBefore(st) && now.isBefore(en)
                    TurnRow(o, e, d, isNow, clashes[d.id].orEmpty()) { turnFor = d.id }
                }
            }
            if (canEdit) item {
                OutlinedButton(onClick = { Sevas.addTurn(o.id, e.id) }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(s.sevaAddTurn)
                }
            }
        }
    }
    if (editing) SevaDialog(o, e) { id ->
        editing = false
        if (id == "-") nav.popBackStack()
    }
    turnFor?.let { id -> if (canEdit) TurnDialog(o, e.id, id) { turnFor = null } else TurnView(o, e, id) { turnFor = null } }
    if (spreading) SpreadDialog(o, e) { spreading = false }
    if (sendingEach) SendTurnsDialog(o, e) { sendingEach = false }
}

@Composable
private fun TurnRow(o: Occasion, e: Event, d: Duty, isNow: Boolean, clashing: List<String>, onClick: () -> Unit) {
    val s = S
    val need = e.seva?.need ?: 1
    val missing = (need - d.personIds.size).coerceAtLeast(0)
    val bg = when {
        isNow -> MaterialTheme.colorScheme.primaryContainer
        d.personIds.isEmpty() -> FullBg
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = if (clashing.isNotEmpty()) BorderStroke(1.5.dp, MaterialTheme.colorScheme.error) else null,
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(118.dp)) {
                if (isNow) Text(s.sevaNow, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(turnRange(s, e, d), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                if (d.personIds.isEmpty()) Text(s.sevaEmptyTurn, color = FullFg, fontWeight = FontWeight.SemiBold)
                else d.personIds.forEach { pid ->
                    val p = o.person(pid) ?: return@forEach
                    Text((if (pid in clashing) "⚠ " else "") + p.name, fontWeight = FontWeight.SemiBold,
                        color = if (pid in clashing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (missing > 0 && d.personIds.isNotEmpty()) Text(s.sevaNeedMore(missing), style = MaterialTheme.typography.labelMedium, color = FullFg)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** For someone who cannot edit: who sits in a turn, with their numbers. */
@Composable
private fun TurnView(o: Occasion, e: Event, dutyId: String, onDone: () -> Unit) {
    val s = S
    val d = e.duties.firstOrNull { it.id == dutyId } ?: run { onDone(); return }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(turnWhen(s, e, d)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (d.personIds.isEmpty()) Text(s.sevaEmptyTurn)
                d.personIds.mapNotNull { o.person(it) }.forEach { p ->
                    Text(p.name + if (p.phone.isNotBlank()) "  " + Phones.pretty(p.phone) else "")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDone) { Text(s.done) } },
    )
}

/**
 * Who sits in a turn: karyakartas and yatris with search. Anyone busy at this time elsewhere (another turn,
 * another seva, a timed duty) shows what clashes, and can be taken out of the other one from here.
 */
@Composable
private fun TurnDialog(o: Occasion, eventId: String, dutyId: String, onDone: () -> Unit) {
    val s = S
    val e = o.events.firstOrNull { it.id == eventId } ?: run { onDone(); return }
    val d = e.duties.firstOrNull { it.id == dutyId } ?: run { onDone(); return }
    val start = Sevas.turnStart(d) ?: run { onDone(); return }
    val end = Sevas.turnEnd(e, d) ?: run { onDone(); return }
    val need = e.seva?.need ?: 1
    var query by remember { mutableStateOf("") }
    val picked = remember { mutableStateListOf<String>().apply { addAll(d.personIds) } }
    var editingTime by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val yatris = remember(o) { o.guests.filter { Sevas.personFor(o, it) == null }.distinctBy { it.phone.ifBlank { it.name.trim() } } }
    val q = query.trim()
    val people = o.people.filter { HindiNames.matches(it, query) }
        .sortedWith(compareByDescending<Person> { it.id in d.personIds }.thenBy { it.name })
    val guests = yatris.filter { Stays.matches(it, query) || (q.isNotBlank() && (it.through.contains(q, true) || (it.no > 0 && it.no.toString() == q.removePrefix("#")))) }
        .sortedWith(compareBy({ if (it.no > 0) it.no else Int.MAX_VALUE }, { it.name }))
    fun clashText(pid: String): String = Sevas.clashes(o, pid, start, end, d.id).joinToString(" · ") { b ->
        s.sevaBusyWith(b.event.name.ifBlank { b.duty.title }, Fmt.time(b.start.toLocalTime(), s) + "–" + Fmt.time(b.end.toLocalTime(), s))
    }
    val clashing = picked.filter { !it.startsWith("g:") }.associateWith { Sevas.clashes(o, it, start, end, d.id) }.filterValues { it.isNotEmpty() }

    AlertDialog(
        onDismissRequest = onDone,
        title = {
            Column {
                Text(turnWhen(s, e, d), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(s.sevaWhoSits + " · " + s.sevaPicked(picked.size, need), style = MaterialTheme.typography.bodySmall,
                    color = if (picked.size < need) FullFg else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (clashing.isNotEmpty()) Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.sevaClashTitle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        Text(s.sevaClashHelp, style = MaterialTheme.typography.bodySmall)
                        clashing.forEach { (pid, list) ->
                            val name = o.person(pid)?.name.orEmpty()
                            list.forEach { b ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(name + ": " + b.event.name.ifBlank { b.duty.title } + ", " + Fmt.dateShort(b.start.toLocalDate(), s) + " " +
                                        Fmt.time(b.start.toLocalTime(), s), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { Sevas.removeFrom(o.id, b.event.id, b.duty.id, pid) }) { Text(s.sevaRemoveThere, style = MaterialTheme.typography.labelMedium) }
                                }
                            }
                        }
                    }
                }
                SearchPill(query, { query = it }, s.search)
                LazyColumn(Modifier.heightIn(max = 340.dp)) {
                    if (people.isNotEmpty()) item(key = "hp") { PickHead(s.sevaKaryakartas) }
                    items(people, key = { it.id }) { p ->
                        val busy = if (p.id in picked || q.isNotBlank() || people.size < 60) clashText(p.id) else ""
                        PickPerson(p.name, busy.ifBlank { Phones.pretty(p.phone) }, busy.isNotBlank(), p.id in picked) {
                            if (p.id in picked) picked.remove(p.id) else picked.add(p.id)
                        }
                    }
                    if (guests.isNotEmpty()) item(key = "hg") { PickHead(s.sevaYatris) }
                    items(guests, key = { "g:" + it.id }) { g ->
                        val key = "g:" + g.id
                        val sub = listOf(if (g.no > 0) "#${g.no}" else "", Phones.pretty(g.phone), g.through).filter { it.isNotBlank() }.joinToString(" · ")
                        PickPerson(g.name, sub, false, key in picked) { if (key in picked) picked.remove(key) else picked.add(key) }
                    }
                }
                Row {
                    TextButton(onClick = { editingTime = true }) { Text(s.sevaTurnTime) }
                    TextButton(onClick = { confirmDelete = true }) { Text(s.sevaDeleteTurn, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // Yatris picked here join the People list first, so the turn can hold them.
                val newGuests = picked.filter { it.startsWith("g:") }.mapNotNull { k -> o.guests.firstOrNull { it.id == k.drop(2) } }
                val ids = if (newGuests.isEmpty()) emptyMap() else Sevas.peopleFor(o.id, o, newGuests)
                Sevas.setPeople(o.id, e.id, d.id, picked.map { k -> if (k.startsWith("g:")) ids[k.drop(2)] ?: "" else k }.filter { it.isNotBlank() })
                onDone()
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
    if (editingTime) TurnTimeDialog(start, end, onDismiss = { editingTime = false }) { a, b ->
        Sevas.setTurnTime(o.id, e.id, d.id, a, b)
        editingTime = false
    }
    if (confirmDelete) ConfirmDelete(turnWhen(s, e, d), onConfirm = { confirmDelete = false; Sevas.deleteTurn(o.id, e.id, d.id); onDone() }, onDismiss = { confirmDelete = false })
}

@Composable
private fun PickHead(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
}

@Composable
private fun PickPerson(name: String, sub: String, warn: Boolean, checked: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onToggle), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (sub.isNotBlank()) Text((if (warn) "⚠ " else "") + sub, style = MaterialTheme.typography.bodySmall,
                color = if (warn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TurnTimeDialog(start: LocalDateTime, end: LocalDateTime, onDismiss: () -> Unit, onSave: (LocalDateTime, LocalDateTime) -> Unit) {
    val s = S
    var day by remember { mutableStateOf(Dates.fmt(start.toLocalDate())) }
    var from by remember { mutableStateOf(Dates.fmt(start.toLocalTime())) }
    var to by remember { mutableStateOf(Dates.fmt(end.toLocalTime())) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.sevaTurnTime) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DateField(s.sevaStarts, day) { day = it }
                TimeField(s.sevaStarts, from) { from = it }
                TimeField(s.sevaEnds, to) { to = it }
            }
        },
        confirmButton = {
            val d = Dates.parseDate(day)
            val a = Dates.parseTime(from)
            val b = Dates.parseTime(to)
            TextButton(enabled = d != null && a != null && b != null && a != b, onClick = {
                val st = LocalDateTime.of(d!!, a!!)
                val en = LocalDateTime.of(d, b!!).let { if (it.isAfter(st)) it else it.plusDays(1) }
                onSave(st, en)
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

// ---------- Adding or changing a seva ----------

/** Name, place, from when to when, turn length and people per turn. [onDone] gets the id, "-" when deleted, or null. */
@Composable
internal fun SevaDialog(o: Occasion, initial: Event?, onDone: (String?) -> Unit) {
    val s = S
    val firstDay = yatraStart(o)?.first ?: LocalDate.now()
    val st0 = initial?.let { Sevas.start(it) } ?: LocalDateTime.of(firstDay, LocalTime.of(6, 0))
    val en0 = initial?.let { Sevas.end(it) } ?: st0.plusDays(1)
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var place by remember { mutableStateOf(initial?.venue.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var startDay by remember { mutableStateOf(Dates.fmt(st0.toLocalDate())) }
    var startTime by remember { mutableStateOf(Dates.fmt(st0.toLocalTime())) }
    var endDay by remember { mutableStateOf(Dates.fmt(en0.toLocalDate())) }
    var endTime by remember { mutableStateOf(Dates.fmt(en0.toLocalTime())) }
    var turnMin by remember { mutableIntStateOf(initial?.seva?.turnMin ?: 120) }
    var need by remember { mutableIntStateOf(initial?.seva?.need ?: 2) }
    var confirmDelete by remember { mutableStateOf(false) }
    val start = Dates.parseDate(startDay)?.let { LocalDateTime.of(it, Dates.parseTime(startTime) ?: LocalTime.MIDNIGHT) }
    val end = Dates.parseDate(endDay)?.let { LocalDateTime.of(it, Dates.parseTime(endTime) ?: LocalTime.MIDNIGHT) }
    val count = if (start != null && end != null) Sevas.turns(start, end, turnMin).size else 0
    val badRange = start != null && end != null && !end.isAfter(start)
    val tooMany = count >= Sevas.MAX_TURNS

    AlertDialog(
        onDismissRequest = { onDone(null) },
        title = { Text(if (initial == null) s.sevaNew else s.sevaEdit) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.sevaName) }, singleLine = true)
                OutlinedTextField(place, { place = it }, label = { Text(s.sevaPlace + " " + s.ifYouLike) }, singleLine = true)
                Text(s.sevaStarts, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                DateField(s.sevaStarts, startDay) { startDay = it }
                TimeField(s.sevaStarts, startTime) { startTime = it }
                Text(s.sevaEnds, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                DateField(s.sevaEnds, endDay) { endDay = it }
                TimeField(s.sevaEnds, endTime) { endTime = it }
                Text(s.sevaTurnLength, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60, 120, 180, 240).forEach { m ->
                        FilterChip(selected = turnMin == m, onClick = { turnMin = m }, label = { Text(turnLength(s, m)) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(turnLength(s, turnMin), modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Stepper(turnMin / 30, 1, 48) { turnMin = it * 30 }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.sevaNeed, modifier = Modifier.weight(1f))
                    Stepper(need, 1, 30) { need = it }
                }
                OutlinedTextField(notes, { notes = it }, label = { Text(s.notes + " " + s.ifYouLike) })
                when {
                    badRange -> Text(s.sevaEndBeforeStart, color = MaterialTheme.colorScheme.error)
                    tooMany -> Text(s.sevaTooMany, color = MaterialTheme.colorScheme.error)
                    count > 0 -> Text(s.sevaWillMake(count), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                if (initial != null) {
                    Text(s.sevaRemakeNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { confirmDelete = true }) { Text(s.sevaDeleteAll, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank() && start != null && end != null && !badRange && !tooMany && count > 0, onClick = {
                val id = Sevas.save(o.id, initial?.id, name.trim(), place.trim(), start!!, end!!, turnMin, need, notes.trim())
                onDone(id)
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = { onDone(null) }) { Text(s.cancel) } },
    )
    if (confirmDelete && initial != null) ConfirmDelete(initial.name, onConfirm = {
        confirmDelete = false
        Repo.deleteEvent(o.id, initial.id)
        onDone("-")
    }, onDismiss = { confirmDelete = false })
}

// ---------- Spreading people over the turns ----------

@Composable
private fun SpreadDialog(o: Occasion, e: Event, onDone: () -> Unit) {
    val s = S
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    // People already in this seva start chosen.
    val picked = remember { mutableStateListOf<String>().apply { addAll(e.duties.flatMap { it.personIds }.distinct()) } }
    val yatris = remember(o) { o.guests.filter { Sevas.personFor(o, it) == null }.distinctBy { it.phone.ifBlank { it.name.trim() } } }
    val groups = remember(o) { o.guests.map { it.through.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val people = o.people.filter { HindiNames.matches(it, query) && (group.isBlank() || Sevas.guestFor(o, it)?.through?.trim() == group) }.sortedBy { it.name }
    val guests = yatris.filter { Stays.matches(it, query) && (group.isBlank() || it.through.trim() == group) }
        .sortedWith(compareBy({ if (it.no > 0) it.no else Int.MAX_VALUE }, { it.name }))
    val plan = remember(o, picked.toList()) { Sevas.spread(o, e, picked.toList()) }
    val places = plan.entries.sumOf { (id, list) -> list.size - (e.duties.firstOrNull { it.id == id }?.personIds?.size ?: 0) }
    fun label(k: String): String = if (k.startsWith("g:")) o.guests.firstOrNull { it.id == k.drop(2) }?.name.orEmpty() else o.person(k)?.name.orEmpty()

    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.sevaSpread + " · " + s.sevaPeopleChosen(picked.size)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.sevaSpreadHelp, style = MaterialTheme.typography.bodySmall)
                SearchPill(query, { query = it }, s.search)
                if (groups.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = group.isBlank(), onClick = { group = "" }, label = { Text(s.allGroups) })
                    groups.take(12).forEach { g -> FilterChip(selected = group == g, onClick = { group = g }, label = { Text(g, maxLines = 1) }) }
                }
                Row {
                    TextButton(onClick = {
                        (people.map { it.id } + guests.map { "g:" + it.id }).forEach { if (it !in picked) picked.add(it) }
                    }) { Text(s.sevaSelectAll) }
                    TextButton(onClick = { picked.clear() }) { Text(s.sevaSelectNone) }
                }
                LazyColumn(Modifier.heightIn(max = 240.dp)) {
                    if (people.isNotEmpty()) item(key = "hp") { PickHead(s.sevaKaryakartas) }
                    items(people, key = { it.id }) { p ->
                        PickPerson(p.name, Phones.pretty(p.phone), false, p.id in picked) { if (p.id in picked) picked.remove(p.id) else picked.add(p.id) }
                    }
                    if (guests.isNotEmpty()) item(key = "hg") { PickHead(s.sevaYatris) }
                    items(guests, key = { "g:" + it.id }) { g ->
                        val k = "g:" + g.id
                        PickPerson(g.name, listOf(if (g.no > 0) "#${g.no}" else "", g.through).filter { it.isNotBlank() }.joinToString(" · "), false, k in picked) {
                            if (k in picked) picked.remove(k) else picked.add(k)
                        }
                    }
                }
                HorizontalDivider()
                if (places == 0) Text(s.sevaSpreadNothing, color = MaterialTheme.colorScheme.onSurfaceVariant)
                else {
                    Text(s.sevaSpreadWill(places, plan.size), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    plan.entries.take(4).forEach { (id, list) ->
                        val d = e.duties.firstOrNull { it.id == id } ?: return@forEach
                        Text(turnWhen(s, e, d) + ": " + list.joinToString(", ") { label(it) }, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (plan.size > 4) Text("…", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = places > 0, onClick = {
                val newGuests = plan.values.flatten().filter { it.startsWith("g:") }.distinct().mapNotNull { k -> o.guests.firstOrNull { it.id == k.drop(2) } }
                val ids = if (newGuests.isEmpty()) emptyMap() else Sevas.peopleFor(o.id, o, newGuests)
                val real = plan.mapValues { (_, list) -> list.map { k -> if (k.startsWith("g:")) ids[k.drop(2)] ?: "" else k }.filter { it.isNotBlank() } }
                Sevas.applySpread(o.id, e.id, real)
                onDone()
            }) { Text(s.sevaSpreadGo, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(s.cancel) } },
    )
}

// ---------- WhatsApp to each person ----------

/** WhatsApp opens one chat at a time: a button per person in this seva, ticked once sent. */
@Composable
private fun SendTurnsDialog(o: Occasion, e: Event, onDone: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val sent = remember { mutableStateListOf<String>() }
    val people = e.duties.flatMap { it.personIds }.distinct().mapNotNull { o.person(it) }.sortedBy { it.name }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.sevaSendEach) },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(people, key = { it.id }) { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p.name, p.id, 32.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val n = e.duties.count { p.id in it.personIds }
                            Text(if (Phones.isValid(p.phone)) "$n × " + s.colTurn else s.sevaNoPhoneShort, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (p.id in sent) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SpaceFg)
                        else if (Phones.isValid(p.phone)) RoundAction(Icons.AutoMirrored.Filled.Chat, s.whatsApp, WhatsAppGreen, 36.dp) {
                            sent += p.id
                            WhatsApp.chat(context, p.phone, personalText(s, o, p))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDone) { Text(s.done) } },
    )
}
