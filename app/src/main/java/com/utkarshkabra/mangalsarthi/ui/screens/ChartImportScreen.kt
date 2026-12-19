package com.utkarshkabra.mangalsarthi.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.ChartImport
import com.utkarshkabra.mangalsarthi.data.Charts
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Ticket
import com.utkarshkabra.mangalsarthi.data.Yatris
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.ChartReader
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Upload train charts (PDF or the Excel) and the kurta list: see what was found and what will change,
 * then add it to the yatra. Nothing changes before "जोड़ें".
 */
@Composable
fun ChartImportScreen(nav: NavController, occId: String) {
    val s = S
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    var tables by remember { mutableStateOf<List<Charts.Table>?>(null) }
    var files by remember { mutableStateOf<List<String>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val off = remember { mutableStateListOf<String>() }
    var latest by remember { mutableStateOf(true) }
    var removeOld by remember { mutableStateOf(false) }

    fun readFiles(uris: List<android.net.Uri>) {
        busy = true
        error = null
        scope.launch {
            val read = runCatching { ChartReader.read(context, uris) }.getOrNull()
            busy = false
            val picked = read?.let { ChartImport.pick(it.tables) }.orEmpty()
            files = read?.files.orEmpty()
            off.clear()
            if (picked.isEmpty()) { tables = null; error = s.chartsNothing } else tables = picked
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) readFiles(uris)
    }
    // A chart picked on the "फ़ाइल से भरें" screen comes here to be read.
    LaunchedEffect(Unit) {
        val waiting = ChartReader.pending.value
        if (waiting.isNotEmpty()) { ChartReader.pending.value = emptyList(); readFiles(waiting) }
    }

    fun keyOf(t: Charts.Table) = if (t.kurta) "kurta" else t.train
    val chosen = tables.orEmpty().filter { keyOf(it) !in off }
    val built = remember(chosen, o) { if (chosen.isEmpty()) null else ChartImport.build(o, chosen) }
    val complete = chosen.any { !it.kurta }

    Scaffold(
        topBar = { MsTopBar(s.chartsTitle, subtitle = o.name, onBack = { nav.popBackStack() }) },
        bottomBar = {
            val b = built
            if (b != null) SaveBar(s.packAdd, enabled = !saving, onSave = {
                if (saving) return@SaveBar
                saving = true
                scope.launch {
                    withFrameNanos { }
                    delay(60)
                    val incoming = ChartImport.withRides(o.id, b.incoming)
                    val remove = if (complete && removeOld) Yatris.notOnList(o, b.matches).map { it.id }.toSet() else emptySet()
                    val r = Yatris.merge(o.id, incoming, b.matches.map { it.guestId }, latest, remove)
                    Toast.makeText(context, s.chartsDone(r.added, r.updated, r.seats + r.seatsChanged), Toast.LENGTH_LONG).show()
                    if (nav.currentBackStackEntry?.destination?.route?.startsWith("charts") == true) nav.popBackStack()
                }
            })
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(s.chartsHelp, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { picker.launch(arrayOf("application/pdf", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/octet-stream")) },
                enabled = !busy && !saving,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(s.chartsPick, fontWeight = FontWeight.Bold)
            }
            if (busy) Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                Spacer(Modifier.width(12.dp))
                Text(s.readingList)
            }
            error?.let { e ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(10.dp))
                        Text(e, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
            if (files.isNotEmpty()) Text(files.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            tables.orEmpty().forEach { t ->
                val k = keyOf(t)
                TableCard(t, built?.rides?.get(t.train), checked = k !in off) { on -> if (on) off.remove(k) else off.add(k) }
            }
            val b = built
            if (b != null) YatriChangesCard(o, b.incoming, b.matches, latest, { latest = it }, complete, removeOld, { removeOld = it })
        }
    }
    if (saving) AlertDialog(
        onDismissRequest = {},
        confirmButton = {},
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                Spacer(Modifier.width(16.dp))
                Text(s.packAdding, style = MaterialTheme.typography.bodyLarge)
            }
        },
    )
}

/** One chart found in the files: its train, where it goes, and how many of each seat status. */
@Composable
private fun TableCard(t: Charts.Table, ride: com.utkarshkabra.mangalsarthi.data.Event?, checked: Boolean, onCheck: (Boolean) -> Unit) {
    val s = S
    var open by remember { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked, onCheckedChange = onCheck)
                Column(Modifier.weight(1f)) {
                    if (t.kurta) {
                        Text(s.kurtaTable(t.rows.size, t.rows.count { it.size.isNotBlank() }), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    } else {
                        Text(s.trainTable(t.train, t.rows.size), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (ride != null) s.rideGoesTo(ride.name) else s.rideWillBeMade(t.train),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (ride != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                        )
                        val counts = t.rows.groupingBy { if (it.coach.isNotBlank()) "c" else it.status }.eachCount()
                        val parts = buildList {
                            counts["c"]?.let { add(s.statusName(Ticket.SEAT) + " $it") }
                            listOf(Ticket.RAC, Ticket.CNF, Ticket.WL, Ticket.NA, Ticket.OWN, Ticket.BUS, Ticket.NO).forEach { st ->
                                counts[st]?.let { add(s.statusName(st) + " $it") }
                            }
                        }
                        Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                    }
                    if (t.sheet.isNotBlank()) Text(s.fromSheet(t.sheet), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { open = !open }) { Text(s.showAll) }
            }
            if (open) Column(Modifier.padding(start = 12.dp, end = 8.dp, bottom = 6.dp)) {
                t.rows.forEach { r ->
                    val seat = if (t.kurta) r.size.ifBlank { "—" }
                    else s.ticketText(Ticket("", r.coach, r.berth, r.type, r.status, r.note, r.self))
                    Row(Modifier.padding(vertical = 2.dp)) {
                        Text((if (r.no > 0) "#${r.no} " else "") + r.name, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Text(seat, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/**
 * What adding yatris would do: who was found, who is new, names that will be spelled as on the list, seats new and
 * changed, and (for a complete list) the yatris on the plan who are not on it, with a box to remove them.
 */
@Composable
fun YatriChangesCard(
    o: Occasion,
    incoming: List<Guest>,
    matches: List<Yatris.Match>,
    latest: Boolean, setLatest: (Boolean) -> Unit,
    complete: Boolean,
    remove: Boolean, setRemove: (Boolean) -> Unit,
) {
    val s = S
    val preview = remember(o, incoming, matches, latest) { Yatris.preview(o, incoming, matches, latest) }
    val fresh = incoming.indices.filter { matches[it].guestId == null }
    val similar = incoming.indices.filter { matches[it].how == Yatris.How.SIMILAR }
    val missing = remember(o, matches) { Yatris.notOnList(o, matches) }
    var openNew by remember { mutableStateOf(false) }
    var openSimilar by remember { mutableStateOf(false) }
    var openRenamed by remember { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(s.yatris, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(s.matchedLine(incoming.size - fresh.size, fresh.size), style = MaterialTheme.typography.bodyMedium)
            if (preview.newSeats + preview.changedSeats > 0) Text(s.seatsLine(preview.newSeats, preview.changedSeats), style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth().clickable { setLatest(!latest) }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = latest, onCheckedChange = setLatest)
                Text(s.latestToggle, style = MaterialTheme.typography.bodySmall)
            }
            if (similar.isNotEmpty()) {
                Expander(s.similarTitle + " · ${similar.size}", openSimilar) { openSimilar = !openSimilar }
                if (openSimilar) similar.forEach { i ->
                    val old = o.guests.firstOrNull { it.id == matches[i].guestId }
                    Text("${old?.let { it.nameEn.ifBlank { it.name } }.orEmpty()}  →  ${incoming[i].nameEn}", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (preview.renamed.isNotEmpty()) {
                Expander(s.renamedLine(preview.renamed.size), openRenamed) { openRenamed = !openRenamed }
                if (openRenamed) preview.renamed.forEach { (old, new) ->
                    Text("${old.nameEn.ifBlank { old.name }}  →  ${new.nameEn}", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (fresh.isNotEmpty()) {
                Expander(s.newYatrisTitle + " · ${fresh.size}", openNew) { openNew = !openNew }
                if (openNew) fresh.forEach { i ->
                    val g = incoming[i]
                    Text((if (g.no > 0) "#${g.no} " else "") + g.nameEn.ifBlank { g.name }, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (complete && missing.isNotEmpty()) {
                Text(s.notOnListTitle(missing.size), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                Text(missing.joinToString(", ") { it.nameEn.ifBlank { it.name } }, style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth().clickable { setRemove(!remove) }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = remove, onCheckedChange = setRemove)
                    Text(s.removeThem, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Expander(text: String, open: Boolean, onClick: () -> Unit) {
    Text(
        (if (open) "▾ " else "▸ ") + text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp),
    )
}
