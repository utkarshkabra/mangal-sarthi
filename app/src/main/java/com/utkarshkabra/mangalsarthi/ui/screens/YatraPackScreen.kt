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
import com.utkarshkabra.mangalsarthi.data.Xlsx
import com.utkarshkabra.mangalsarthi.data.YatraPack
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Fill a yatra from one Excel file: read it, show what was found, add the parts that are ticked. */
@Composable
fun YatraPackScreen(nav: NavController, occId: String) {
    val s = S
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    var pack by remember { mutableStateOf<YatraPack.Pack?>(null) }
    var fileName by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var rooms by remember { mutableStateOf(true) }
    var rides by remember { mutableStateOf(true) }
    var work by remember { mutableStateOf(true) }
    var contacts by remember { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        error = null
        scope.launch {
            val read = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri)!!.use { YatraPack.read(Xlsx.read(it)) } }.getOrNull()
            }
            busy = false
            fileName = uri.lastPathSegment?.substringAfterLast('/').orEmpty()
            when {
                read == null -> error = s.packFailed
                read.isEmpty -> error = s.packNothing
                else -> pack = read
            }
        }
    }

    val p = pack
    Scaffold(
        topBar = { MsTopBar(s.packTitle, subtitle = o.name, onBack = { nav.popBackStack() }) },
        bottomBar = {
            if (p != null) SaveBar(s.packAdd, enabled = !saving && (rooms || rides || work || contacts), onSave = {
                if (saving) return@SaveBar
                saving = true
                scope.launch {
                    withFrameNanos { }
                    delay(60)
                    val a = YatraPack.apply(o.id, p, rooms && p.rooms.isNotEmpty(), rides && p.rides.isNotEmpty(), work && p.work.isNotEmpty(), contacts && p.contacts.isNotEmpty())
                    Toast.makeText(context, s.packDone(a.rooms, a.rides, a.tasks, a.contacts), Toast.LENGTH_LONG).show()
                    if (nav.currentBackStackEntry?.destination?.route?.startsWith("yatraPack") == true) nav.popBackStack()
                }
            })
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(s.packHelp, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { picker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/octet-stream")) },
                enabled = !busy && !saving,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(s.packPick, fontWeight = FontWeight.Bold)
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
            if (p != null) {
                if (fileName.isNotBlank()) Text(fileName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (p.rooms.isNotEmpty()) PackPart(s.packRooms, s.packRoomsLine(p.rooms.size, p.places.size, p.rooms.sumOf { it.capacity }), p.places.joinToString(" · "), rooms) { rooms = it }
                if (p.rides.isNotEmpty()) PackPart(
                    s.packRides,
                    s.packRidesLine(p.rides.size, p.rides.sumOf { it.stops.size }, p.rides.sumOf { r -> r.stops.count { it.food.isNotBlank() } }),
                    p.rides.joinToString(" · ") { it.name }, rides,
                ) { rides = it }
                if (p.work.isNotEmpty()) PackPart(s.packWork, s.packWorkLine(p.work.size, p.stages.size), p.stages.filter { it.isNotBlank() }.joinToString(" · "), work) { work = it }
                if (p.contacts.isNotEmpty()) PackPart(s.packContacts, s.packContactsLine(p.contacts.size), "", contacts) { contacts = it }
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
