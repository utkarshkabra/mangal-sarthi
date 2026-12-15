package com.utkarshkabra.mangalsarthi.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.runtime.collectAsState
import com.utkarshkabra.mangalsarthi.data.PlanFile
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Xlsx
import com.utkarshkabra.mangalsarthi.data.YatraPack
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Opened with this instead of a plan's id, the file makes a new plan. */
const val NEW_FROM_FILE = "new"

/**
 * Fill a plan from one file, a ready plan file (.msplan) or an Excel pack: read it, show what was found,
 * add the parts that are ticked. Opened from the "new plan" screen, it makes a new plan from the file.
 */
@Composable
fun YatraPackScreen(nav: NavController, occId: String) {
    val s = S
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by Prefs.profile.collectAsState()
    val isNew = occId == NEW_FROM_FILE
    val o = rememberOccasion(occId)
    if (!isNew && o == null) { EmptyState(s.none); return }
    var plan by remember { mutableStateOf<PlanFile.Plan?>(null) }
    var fileName by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var rooms by remember { mutableStateOf(true) }
    var rides by remember { mutableStateOf(true) }
    var work by remember { mutableStateOf(true) }
    var contacts by remember { mutableStateOf(true) }
    var yatris by remember { mutableStateOf(true) }

    // A plan file tapped outside the app arrives here already read; show it straight away.
    LaunchedEffect(Unit) {
        val text = PlanFile.pending.value ?: return@LaunchedEffect
        PlanFile.pending.value = null
        busy = true
        val read = withContext(Dispatchers.Default) { runCatching { PlanFile.read(text) }.getOrNull() }
        busy = false
        when {
            read == null -> error = s.planFailed
            read.isEmpty -> error = s.packNothing
            else -> plan = read
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        error = null
        scope.launch {
            val read = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
                    if (PlanFile.looksLikePlan(bytes.copyOf(minOf(bytes.size, 64)))) PlanFile.read(String(bytes, Charsets.UTF_8))
                    else PlanFile.Plan("", "", YatraPack.read(Xlsx.read(bytes.inputStream())), emptyList())
                }.getOrNull()
            }
            busy = false
            fileName = uri.lastPathSegment?.substringAfterLast('/').orEmpty()
            plan = null
            when {
                read == null -> error = s.planFailed
                read.isEmpty -> error = s.packNothing
                else -> plan = read
            }
        }
    }

    val pl = plan
    val p = pl?.pack
    val newName = pl?.name.orEmpty().ifBlank { fileName.substringBeforeLast('.').ifBlank { s.planTitle } }
    Scaffold(
        topBar = { MsTopBar(if (isNew) s.planOpen else s.planTitle, subtitle = o?.name, onBack = { nav.popBackStack() }) },
        bottomBar = {
            if (pl != null && p != null) SaveBar(s.packAdd, enabled = !saving && (rooms || rides || work || contacts || yatris), onSave = {
                if (saving) return@SaveBar
                saving = true
                scope.launch {
                    withFrameNanos { }
                    delay(60)
                    val target = o?.id ?: PlanFile.newOccasion(pl, newName, profile.name, profile.phone).also { Repo.write(it) }.id
                    if (pl.kind.isNotBlank() && Repo.get(target)?.kind.isNullOrBlank()) Repo.update(target) { it.copy(kind = pl.kind) }
                    val r = rooms && p.rooms.isNotEmpty()
                    val ri = rides && p.rides.isNotEmpty()
                    val w = work && p.work.isNotEmpty()
                    val c = contacts && p.contacts.isNotEmpty()
                    val a = if (r || ri || w || c) YatraPack.apply(target, p, r, ri, w, c) else null
                    val ny = if (yatris && pl.yatris.isNotEmpty()) PlanFile.addYatris(target, pl.yatris) else 0
                    val msg = listOfNotNull(
                        a?.let { s.packDone(it.rooms, it.rides, it.tasks, it.contacts) },
                        if (pl.yatris.isNotEmpty() && yatris) s.planYatrisAdded(ny) else null,
                    ).joinToString("\n")
                    if (msg.isNotBlank()) Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    if (nav.currentBackStackEntry?.destination?.route?.startsWith("yatraPack") == true) {
                        if (isNew) {
                            val made = Repo.get(target)
                            nav.navigate(if (made != null && isYatra(made)) Routes.yatra(target) else Routes.occ(target)) { popUpTo(Routes.HOME) }
                        } else nav.popBackStack()
                    }
                }
            })
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(s.planHelp, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { picker.launch(arrayOf("*/*")) },
                enabled = !busy && !saving,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(s.planPick, fontWeight = FontWeight.Bold)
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
            if (pl != null && p != null) {
                if (fileName.isNotBlank()) Text(fileName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (o != null) s.planWillAdd(o.name) else s.planWillCreate(newName),
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                )
                if (p.rooms.isNotEmpty()) PackPart(s.packRooms, s.packRoomsLine(p.rooms.size, p.places.size, p.rooms.sumOf { it.capacity }), p.places.joinToString(" · "), rooms) { rooms = it }
                if (p.rides.isNotEmpty()) PackPart(
                    s.packRides,
                    s.packRidesLine(p.rides.size, p.rides.sumOf { it.stops.size }, p.rides.sumOf { r -> r.stops.count { it.food.isNotBlank() } }),
                    p.rides.joinToString(" · ") { it.name }, rides,
                ) { rides = it }
                if (p.work.isNotEmpty()) PackPart(s.packWork, s.packWorkLine(p.work.size, p.stages.size), p.stages.filter { it.isNotBlank() }.joinToString(" · "), work) { work = it }
                if (p.contacts.isNotEmpty()) PackPart(s.packContacts, s.packContactsLine(p.contacts.size), "", contacts) { contacts = it }
                if (pl.yatris.isNotEmpty()) PackPart(
                    s.yatris, s.planYatrisLine(pl.yatris.size, pl.yatris.sumOf { it.count }),
                    pl.yatris.map { it.from }.filter { it.isNotBlank() }.distinct().joinToString(" · "), yatris,
                ) { yatris = it }
                if (p.skipped.isNotEmpty()) Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(s.packSkipped(p.skipped.size), fontWeight = FontWeight.SemiBold)
                        Text(p.skipped.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(s.packAgain, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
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

@Composable
private fun PackPart(title: String, line: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = onChange)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(line, style = MaterialTheme.typography.bodyMedium)
                if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
