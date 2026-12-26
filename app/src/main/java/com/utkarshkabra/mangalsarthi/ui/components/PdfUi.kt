package com.utkarshkabra.mangalsarthi.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.Strings
import com.utkarshkabra.mangalsarthi.i18n.pdfByDuty
import com.utkarshkabra.mangalsarthi.i18n.pdfByDutyHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfByPerson
import com.utkarshkabra.mangalsarthi.i18n.pdfByPersonHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfChooseName
import com.utkarshkabra.mangalsarthi.i18n.pdfColDuties
import com.utkarshkabra.mangalsarthi.i18n.pdfContacts
import com.utkarshkabra.mangalsarthi.i18n.pdfContactsHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfDownload
import com.utkarshkabra.mangalsarthi.i18n.pdfFailed
import com.utkarshkabra.mangalsarthi.i18n.makeAsIs
import com.utkarshkabra.mangalsarthi.i18n.pdfMaking
import com.utkarshkabra.mangalsarthi.i18n.pdfNoViewer
import com.utkarshkabra.mangalsarthi.i18n.pdfOnePerson
import com.utkarshkabra.mangalsarthi.i18n.pdfOnePersonHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfOpen
import com.utkarshkabra.mangalsarthi.i18n.pdfPages
import com.utkarshkabra.mangalsarthi.i18n.pdfProgram
import com.utkarshkabra.mangalsarthi.i18n.pdfProgramHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfReady
import com.utkarshkabra.mangalsarthi.i18n.pdfSave
import com.utkarshkabra.mangalsarthi.i18n.pdfSaved
import com.utkarshkabra.mangalsarthi.i18n.pdfShare
import com.utkarshkabra.mangalsarthi.i18n.pdfSheetHelp
import com.utkarshkabra.mangalsarthi.i18n.slipsHelp
import com.utkarshkabra.mangalsarthi.i18n.slipsPdf
import com.utkarshkabra.mangalsarthi.i18n.coachList
import com.utkarshkabra.mangalsarthi.i18n.kurtaListTitle
import com.utkarshkabra.mangalsarthi.i18n.pdfCoachListHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfGroups
import com.utkarshkabra.mangalsarthi.i18n.pdfGroupsHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfKurtaHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfYatris
import com.utkarshkabra.mangalsarthi.i18n.pdfYatrisHelp
import com.utkarshkabra.mangalsarthi.i18n.pdfSeva
import com.utkarshkabra.mangalsarthi.i18n.pdfSevaHelp
import com.utkarshkabra.mangalsarthi.i18n.stayListHelp
import com.utkarshkabra.mangalsarthi.i18n.stayListPdf
import com.utkarshkabra.mangalsarthi.i18n.pdfSevaPeople
import com.utkarshkabra.mangalsarthi.i18n.pdfSevaPeopleHelp
import com.utkarshkabra.mangalsarthi.share.FreshPdf
import com.utkarshkabra.mangalsarthi.share.PlanPdf
import com.utkarshkabra.mangalsarthi.ui.theme.LocalSkin
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Makes a PDF of the plan as it is right now, then offers to open, send or save it. */
typealias PdfMaker = (kind: PlanPdf.Kind, personId: String?) -> Unit

@Composable
fun rememberPdfMaker(o: Occasion): PdfMaker {
    val s = S
    val context = LocalContext.current
    val skin = LocalSkin.current
    val scope = rememberCoroutineScope()
    val plan by rememberUpdatedState(o)
    var making by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf<PlanPdf.Result?>(null) }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val r = ready ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out -> r.file.inputStream().use { it.copyTo(out) } } != null
        }.getOrDefault(false)
        Toast.makeText(context, if (ok) s.pdfSaved else s.pdfFailed, Toast.LENGTH_SHORT).show()
    }

    if (making) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                    Spacer(Modifier.width(16.dp))
                    Text(s.pdfMaking, style = MaterialTheme.typography.bodyLarge)
                }
            },
        )
    }
    ready?.let { r ->
        PdfReadyDialog(
            r, s,
            onShare = { sharePdf(context, r) },
            onOpen = { openPdf(context, r, s) },
            onSave = { saver.launch(r.file.name) },
            onDismiss = { ready = null },
        )
    }

    fun start(kind: PlanPdf.Kind, personId: String?) {
        if (making) return
        making = true
        // The plan as saved right now: guests removed a moment ago are already gone from it.
        val latest = Repo.get(plan.id) ?: plan
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { PlanPdf.make(context, latest, kind, s, skin, personId) }.getOrNull()?.let { FreshPdf.move(context, it) }
            }
            making = false
            if (result == null) Toast.makeText(context, s.pdfFailed, Toast.LENGTH_LONG).show() else ready = result
        }
    }

    // Before room slips and the stay list: offer to clear guests that were added twice.
    var askTwice by remember { mutableStateOf<Pair<PlanPdf.Kind, String?>?>(null) }
    askTwice?.let { (kind, personId) ->
        TwiceDialog(
            plan,
            onRemoved = { askTwice = null; start(kind, personId) },
            onCancel = { askTwice = null },
            skipLabel = s.makeAsIs,
            onSkip = { askTwice = null; start(kind, personId) },
        )
    }

    return { kind, personId ->
        if (!making) {
            if ((kind == PlanPdf.Kind.ROOM_SLIPS || kind == PlanPdf.Kind.STAY_LIST) && Stays.duplicateGroups(plan).isNotEmpty()) askTwice = kind to personId
            else start(kind, personId)
        }
    }
}

@Composable
private fun PdfReadyDialog(r: PlanPdf.Result, s: Strings, onShare: () -> Unit, onOpen: () -> Unit, onSave: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(s.pdfReady) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(r.file.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(s.pdfPages(r.pages), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onShare,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(s.pdfShare, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpen, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.pdfOpen)
                    }
                    OutlinedButton(onClick = onSave, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.pdfSave, maxLines = 1)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(s.close) } },
    )
}

private fun sharePdf(context: Context, r: PlanPdf.Result) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, r.uri)
        putExtra(Intent.EXTRA_SUBJECT, r.file.nameWithoutExtension)
        clipData = ClipData.newRawUri("", r.uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, r.title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

private fun openPdf(context: Context, r: PlanPdf.Result, s: Strings) {
    val view = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(r.uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(view)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, s.pdfNoViewer, Toast.LENGTH_LONG).show()
    }
}

/** The PDF choices: whole programme, duty checklist, duties by name (all or one person), contact list. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfSheet(o: Occasion, make: PdfMaker, onDismiss: () -> Unit) {
    val s = S
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var choosingPerson by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val pick: (PlanPdf.Kind, String?) -> Unit = { kind, id -> onDismiss(); make(kind, id) }
    val scroll = rememberScrollState()
    // The stay list first asks which city and in what order.
    var stayList by remember { mutableStateOf(false) }
    if (stayList) {
        StayListDialog(o, onDismiss = onDismiss) { choice -> pick(PlanPdf.Kind.STAY_LIST, choice) }
        return
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = MaterialTheme.colorScheme.surface) {
        // The choices scroll, so the last ones can be reached on a small phone.
        Column((if (choosingPerson) Modifier else Modifier.verticalScroll(scroll)).fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)) {
            if (!choosingPerson) {
                Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(s.pdfDownload, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Text(
                    s.pdfSheetHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
                PdfChoice(Icons.Default.CalendarMonth, s.pdfProgram, s.pdfProgramHelp, Color(0xFFC77700)) { pick(PlanPdf.Kind.PROGRAM, null) }
                PdfChoice(Icons.Default.TaskAlt, s.pdfByDuty, s.pdfByDutyHelp, Color(0xFF2E7D32)) { pick(PlanPdf.Kind.BY_DUTY, null) }
                PdfChoice(Icons.Default.Group, s.pdfByPerson, s.pdfByPersonHelp, Color(0xFF6A3FA0)) { pick(PlanPdf.Kind.BY_PERSON, null) }
                if (o.people.isNotEmpty()) {
                    PdfChoice(Icons.Default.Person, s.pdfOnePerson, s.pdfOnePersonHelp, Color(0xFF1565C0)) { choosingPerson = true }
                }
                PdfChoice(Icons.Default.Contacts, s.pdfContacts, s.pdfContactsHelp, Color(0xFF00796B)) { pick(PlanPdf.Kind.CONTACTS, null) }
                if (o.stays.any { it.rooms.isNotEmpty() }) {
                    PdfChoice(Icons.Default.FormatListNumbered, s.stayListPdf, s.stayListHelp, Color(0xFF00695C)) { stayList = true }
                    PdfChoice(Icons.Default.MeetingRoom, s.slipsPdf, s.slipsHelp, Color(0xFF8D4E2A)) { pick(PlanPdf.Kind.ROOM_SLIPS, null) }
                }
                // A yatra's lists: seats coach by coach, by group head, the kurta list and everyone.
                if (o.guests.any { it.tickets.isNotEmpty() }) {
                    PdfChoice(Icons.Default.Train, s.coachList, s.pdfCoachListHelp, Color(0xFFB3261E)) { pick(PlanPdf.Kind.COACHES, null) }
                    PdfChoice(Icons.Default.Groups, s.pdfGroups, s.pdfGroupsHelp, Color(0xFF5D4037)) { pick(PlanPdf.Kind.GROUPS, null) }
                }
                if (o.guests.any { it.kurta.isNotBlank() }) {
                    PdfChoice(Icons.Default.Checkroom, s.kurtaListTitle, s.pdfKurtaHelp, Color(0xFF00838F)) { pick(PlanPdf.Kind.KURTA, null) }
                }
                if (o.guests.any { it.no > 0 || it.tickets.isNotEmpty() }) {
                    PdfChoice(Icons.Default.FormatListNumbered, s.pdfYatris, s.pdfYatrisHelp, Color(0xFF283593)) { pick(PlanPdf.Kind.YATRIS, null) }
                }
                // सेवा पारी: every seva turn by turn, and everyone's turns.
                if (o.sevas().isNotEmpty()) {
                    PdfChoice(Icons.Default.SelfImprovement, s.pdfSeva, s.pdfSevaHelp, Color(0xFFAD1457)) { pick(PlanPdf.Kind.SEVA, null) }
                    if (o.sevas().any { e -> e.duties.any { it.personIds.isNotEmpty() } })
                        PdfChoice(Icons.Default.Groups, s.pdfSevaPeople, s.pdfSevaPeopleHelp, Color(0xFF6A1B9A)) { pick(PlanPdf.Kind.SEVA_PEOPLE, null) }
                }
            } else {
                Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { choosingPerson = false }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                    Text(s.pdfChooseName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                SearchPill(query, { query = it }, s.search, Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                val count = { id: String -> o.allDuties().count { id in it.second.personIds } }
                val people = o.people.filter { HindiNames.matches(it, query) }
                    .sortedWith(compareByDescending<com.utkarshkabra.mangalsarthi.data.Person> { count(it.id) > 0 }.thenBy { it.name })
                LazyColumn(Modifier.heightIn(max = 460.dp)) {
                    items(people, key = { it.id }) { p ->
                        Row(
                            Modifier.fillMaxWidth().clickable { pick(PlanPdf.Kind.BY_PERSON, p.id) }.padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(p.name, p.id, 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(s.pdfColDuties + ": " + count(p.id), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfChoice(icon: ImageVector, title: String, help: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, color, 44.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(help, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
