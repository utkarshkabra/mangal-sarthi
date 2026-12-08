@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.utkarshkabra.mangalsarthi.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.ListImport
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.data.Xlsx
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.ImportReader
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.IconBadge
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.TwiceCard
import com.utkarshkabra.mangalsarthi.ui.components.TwiceDialog
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/*
 * Adding a whole guest list at once: pick a file (Excel, PDF, CSV, photo) or paste the list, check what was
 * read, choose which place each part goes to, and add. Nothing is saved until "Add" is pressed.
 */

/** [stayId] is the place the screen was opened from ("-" when none). */
@Composable
fun ImportScreen(nav: NavController, occId: String, stayId: String) {
    val s = S
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    var text by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var read by remember { mutableStateOf<ImportReader.Read?>(null) }
    var fixingTwice by remember { mutableStateOf(false) }

    fun problem(r: ImportReader.Reason) = when (r) {
        ImportReader.Reason.OLD_EXCEL -> s.importOldExcel
        ImportReader.Reason.UNKNOWN_TYPE -> s.importUnknownType
        ImportReader.Reason.READER_NOT_READY -> s.importReaderNotReady
        ImportReader.Reason.NOTHING_FOUND -> s.importNothing
        ImportReader.Reason.FAILED -> s.importFailed
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        error = null
        busy = true
        scope.launch {
            try {
                read = ImportReader.read(context, uri)
            } catch (p: ImportReader.Problem) {
                error = problem(p.reason)
            } finally {
                busy = false
            }
        }
    }

    val current = read
    if (current != null) {
        ImportPreview(nav, o, current, presetStay = stayId.takeIf { it != "-" && o.stay(it) != null }, onBack = { read = null })
        return
    }

    Scaffold(
        topBar = { MsTopBar(s.importList, subtitle = o.name, onBack = { nav.popBackStack() }) },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // A list saved twice by mistake: clear the extra copies from here.
            val twice = Stays.duplicateGroups(o)
            if (twice.isNotEmpty()) TwiceCard(twice.sumOf { it.size - 1 }) { fixingTwice = true }
            Text(s.importListHelp, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = {
                    picker.launch(
                        arrayOf(
                            "application/pdf",
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            "application/vnd.ms-excel",
                            "text/*",
                            "image/*",
                            "application/octet-stream",
                        ),
                    )
                },
                enabled = !busy,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.pickFile, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(s.pickFileHelp, style = MaterialTheme.typography.bodySmall)
                }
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
            Text(s.pasteGuestList, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(s.pasteHint) },
                minLines = 6,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(
                onClick = {
                    val result = ListImport.fromText(text)
                    if (result.rows.isEmpty()) error = s.importNothing
                    else { error = null; read = ImportReader.Read(result, ImportReader.Kind.TEXT, "") }
                },
                enabled = text.isNotBlank() && !busy,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(s.readList) }
            Text(s.whatWorks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.sendTemplate, fontWeight = FontWeight.Bold)
                    Text(s.templateHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(onClick = { shareTemplate(context, s) }, shape = RoundedCornerShape(50)) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Excel")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.importPrivacy, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (fixingTwice) TwiceDialog(o, onRemoved = { fixingTwice = false }, onCancel = { fixingTwice = false })
}

/** The Excel template in the app's language, sent with the share sheet (WhatsApp, Drive, save to phone). */
private fun shareTemplate(context: Context, s: Strings) {
    val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
    val file = File(dir, s.templateFileName + ".xlsx")
    file.writeBytes(Xlsx.bytes(s.templateSheet, ListImport.templateRows(s.code), listOf(24, 10, 26, 14, 12, 16)))
    val uri = FileProvider.getUriForFile(context, context.packageName + ".plans", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, s.templateFileName)
        clipData = ClipData.newRawUri("", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, s.sendTemplate).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

// ---------- Checking what was read ----------

/** One row of the list while it is being checked. */
private class Draft(val id: Int, row: ListImport.Row, include: Boolean, val existingId: String?) {
    /** The id a new guest gets: fixed now, so a second tap on Save finds them and adds no one twice. */
    val newId: String = Ids.new()
    var row by mutableStateOf(row)
    var include by mutableStateOf(include)
}

/** Where one part of the list goes: an existing place, or a new place with this name. */
private data class Choice(val stayId: String?, val name: String)

private fun nameKey(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

@Composable
private fun ImportPreview(nav: NavController, o: Occasion, read: ImportReader.Read, presetStay: String?, onBack: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val drafts = remember(read) {
        // Guests already in the plan (same name) are shown but not ticked, so a list is never added twice.
        val pool = o.guests.toMutableList()
        mutableStateListOf<Draft>().apply {
            read.result.rows.forEachIndexed { i, r ->
                val k = nameKey(r.name)
                val match = pool.firstOrNull { g -> nameKey(g.nameEn) == k || nameKey(g.name) == k }
                if (match != null) pool.remove(match)
                add(Draft(i, r, match == null, match?.id))
            }
        }
    }
    val places = remember(read) { read.result.rows.map { it.place }.distinct().ifEmpty { listOf("") } }
    val choices = remember(read) {
        mutableStateMapOf<String, Choice>().apply {
            places.forEachIndexed { i, p ->
                val byName = o.stays.firstOrNull { it.name.trim().equals(p.trim(), ignoreCase = true) && p.isNotBlank() }
                val rooms = read.result.rows.filter { it.place == p && it.room.isNotBlank() }.map { ListImport.roomKey(it.room) }.toSet()
                val byRooms = o.stays.firstOrNull { st -> rooms.isNotEmpty() && rooms.all { k -> st.rooms.any { ListImport.roomKey(it.name) == k } } }
                put(
                    p,
                    when {
                        byName != null -> Choice(byName.id, "")
                        presetStay != null && i == 0 && (p.isBlank() || places.size == 1) -> Choice(presetStay, "")
                        byRooms != null -> Choice(byRooms.id, "")
                        else -> Choice(null, p)
                    },
                )
            }
        }
    }
    var editing by remember { mutableStateOf<Draft?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var showSkipped by remember { mutableStateOf(false) }
    val skipped = remember(read) { mutableStateListOf<String>().apply { addAll(read.result.skipped) } }

    val included = drafts.filter { it.include }
    val needsName = places.any { p ->
        val c = choices[p]
        c != null && c.stayId == null && c.name.isBlank() && included.any { it.row.place == p && it.row.room.isNotBlank() }
    }
    val roomCount = included.filter { it.row.room.isNotBlank() }.map { it.row.place to ListImport.roomKey(it.row.room) }.distinct().size

    Scaffold(
        topBar = { MsTopBar(s.checkList, subtitle = read.fileName.ifBlank { o.name }, onBack = onBack) },
        bottomBar = {
            Column {
                if (needsName) Surface(color = MaterialTheme.colorScheme.errorContainer) {
                    Text(s.namePlaceFirst, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
                }
                SaveBar(s.addImported(included.size), enabled = included.isNotEmpty() && !needsName && !saving, onSave = {
                    // One save only: a long list takes a moment, and a second tap used to add everyone again
                    // and close the screen behind this one too (the app went blank).
                    if (saving) return@SaveBar
                    saving = true
                    val items = included.map { d ->
                        val c = choices[d.row.place] ?: Choice(null, d.row.place)
                        Stays.ImportItem(d.row, Stays.Target(c.stayId, c.name), d.existingId, d.newId)
                    }
                    scope.launch {
                        // Let the "adding" message show before the work starts.
                        withFrameNanos { }
                        delay(60)
                        val (g, r) = Stays.applyImport(o.id, items)
                        Toast.makeText(context, s.importedDone(g, r), Toast.LENGTH_LONG).show()
                        if (nav.currentBackStackEntry?.destination?.route?.startsWith("importList") == true) nav.popBackStack()
                    }
                })
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "summary") {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.foundSummary(drafts.size, roomCount, places.size), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (read.kind == ImportReader.Kind.PHOTO || read.kind == ImportReader.Kind.SCANNED) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.photoCheck, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            if (skipped.isNotEmpty()) item(key = "skipped") {
                OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(Modifier.fillMaxWidth().clickable { showSkipped = !showSkipped }, verticalAlignment = Alignment.CenterVertically) {
                            Text(s.notUnderstood(skipped.size), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Icon(if (showSkipped) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                        }
                        if (showSkipped) skipped.toList().forEach { line ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(line, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                TextButton(onClick = {
                                    skipped.remove(line)
                                    val newId = (drafts.maxOfOrNull { it.id } ?: -1) + 1
                                    drafts += Draft(newId, ListImport.Row(name = line.trim(), place = places.first()), true, null)
                                }) { Text(s.addAsGuest) }
                            }
                        }
                    }
                }
            }
            places.forEachIndexed { pi, place ->
                val inPlace = drafts.filter { it.row.place == place }
                if (inPlace.isEmpty()) return@forEachIndexed
                item(key = "place-$pi") {
                    PlaceChoice(o, pi, place, choices[place] ?: Choice(null, place)) { choices[place] = it }
                }
                val choice = choices[place]
                val target = choice?.stayId?.let { o.stay(it) }
                val byRoom = inPlace.groupBy { ListImport.roomKey(it.row.room) }
                byRoom.entries.sortedBy { if (it.key.isEmpty()) 1 else 0 }.forEach { (key, list) ->
                    item(key = "room-$pi-$key") {
                        val people = list.filter { it.include }.sumOf { it.row.count }
                        val isNew = key.isNotEmpty() && (target == null || target.rooms.none { ListImport.roomKey(it.name) == key })
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (key.isEmpty()) s.noRoomGroup else s.roomLabel(list.first().row.room, Stays.isNumberLike(list.first().row.room)) + " · " + s.peopleN(people),
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f),
                            )
                            if (isNew) Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                                Text(s.newRoomTag, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                    }
                    items(list, key = { "d-${it.id}" }) { d -> DraftRow(o, d) { editing = d } }
                }
            }
        }
    }
    editing?.let { d ->
        DraftDialog(d.row, onDismiss = { editing = null }) { changed ->
            d.row = changed
            d.include = true
            editing = null
        }
    }
    if (saving) AlertDialog(
        onDismissRequest = {},
        confirmButton = {},
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                Spacer(Modifier.width(16.dp))
                Text(s.addingList, style = MaterialTheme.typography.bodyLarge)
            }
        },
    )
}

@Composable
private fun PlaceChoice(o: Occasion, index: Int, place: String, choice: Choice, onChange: (Choice) -> Unit) {
    val s = S
    Card(
        Modifier.fillMaxWidth().padding(top = 10.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Default.Hotel, MaterialTheme.colorScheme.primary, 32.dp)
                Spacer(Modifier.width(10.dp))
                Text(place.ifBlank { s.placeNumber(index + 1) }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(s.putInto, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                o.stays.forEach { st ->
                    FilterChip(selected = choice.stayId == st.id, onClick = { onChange(Choice(st.id, "")) }, label = { Text(st.name) })
                }
                FilterChip(
                    selected = choice.stayId == null,
                    onClick = { onChange(Choice(null, choice.name.ifBlank { place })) },
                    label = { Text(s.newPlaceNamed) },
                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }
            if (choice.stayId == null) OutlinedTextField(
                value = choice.name,
                onValueChange = { onChange(Choice(null, it)) },
                label = { Text(s.placeName) },
                isError = choice.name.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DraftRow(o: Occasion, d: Draft, onEdit: () -> Unit) {
    val s = S
    val r = d.row
    val existing = d.existingId?.let { id -> o.guests.firstOrNull { it.id == id } }
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onEdit).padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = d.include, onCheckedChange = { d.include = it })
        Column(Modifier.weight(1f)) {
            Text(r.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = listOf(
                Phones.pretty(r.phone),
                if (r.count > 1) s.peopleN(r.count) else "",
                r.from,
            ).filter { it.isNotBlank() }.joinToString(" · ")
            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (existing != null) {
                val where = o.room(existing.roomId)?.let { (_, room) -> s.alreadyRoom(s.roomLabel(room.name, Stays.isNumberLike(room.name))) } ?: s.alreadyThere
                Text(where, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
            }
        }
        TextButton(onClick = onEdit) { Text(s.editRow) }
    }
}

@Composable
private fun DraftDialog(initial: ListImport.Row, onDismiss: () -> Unit, onSave: (ListImport.Row) -> Unit) {
    val s = S
    var name by remember { mutableStateOf(initial.name) }
    var phone by remember { mutableStateOf(initial.phone) }
    var room by remember { mutableStateOf(initial.room) }
    var count by remember { mutableIntStateOf(initial.count) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.editRow) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.guestName) }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(s.mobile) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(room, { room = it }, label = { Text(s.roomField) }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.howMany, modifier = Modifier.weight(1f))
                    Stepper(count, 1, 50) { count = it }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                val digits = phone.filter { it.isDigit() }
                val p = ListImport.normalizePhone(phone).ifEmpty { digits }
                onSave(initial.copy(name = name.trim(), phone = p, room = ListImport.roomName(room), count = count))
            }) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}
