@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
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
import com.utkarshkabra.mangalsarthi.data.Groups
import com.utkarshkabra.mangalsarthi.data.Guest
import com.utkarshkabra.mangalsarthi.data.Links
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.YatriGroup
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.share.YatriDetails
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.GiveDutyDialog
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.TeamPicker
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen

/*
 * Groups of yatris: the ones organisers make (name, then tick people), and apart from them the yatris each
 * person referred. Either kind can be given a duty or sent its details on WhatsApp.
 */

/** Makes a group, or changes one: its name on top, then everyone to tick. */
@Composable
fun GroupEditor(o: Occasion, group: YatriGroup?, startWith: List<String> = emptyList(), onDone: () -> Unit) {
    val s = S
    var name by rememberSaveable { mutableStateOf(group?.name.orEmpty()) }
    TeamPicker(
        o, group?.name ?: s.newGroup, (group?.members ?: startWith).map { "g:$it" },
        onDismiss = onDone,
        subtitle = { n -> s.groupPeople(n) },
        yatrisOnly = true,
        canSave = name.isNotBlank(),
        head = {
            OutlinedTextField(name, { name = it }, label = { Text(s.groupName) }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp))
        },
    ) { ids -> Groups.save(o.id, group?.id, name, ids); onDone() }
}

@Composable
fun GroupsScreen(nav: NavController, occId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    var adding by remember { mutableStateOf(false) }
    val own = Groups.own(o)
    val referred = Groups.referred(o)
    Scaffold(
        topBar = { MsTopBar(s.groupsTitle, subtitle = o.name, onBack = { nav.popBackStack() }) },
        floatingActionButton = {
            if (canEdit) ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.newGroup) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "h1") { Head(s.groupsMine) }
            if (own.isEmpty()) item(key = "none") { Text(s.groupsNone, Modifier.padding(4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(own, key = { it.key }) { g -> SetRow(g) { nav.navigate(Routes.group(o.id, g.key)) } }
            if (referred.isNotEmpty()) item(key = "h2") { Head(s.throughLabel) }
            items(referred, key = { it.key }) { g -> SetRow(g) { nav.navigate(Routes.group(o.id, g.key)) } }
        }
    }
    if (adding) GroupEditor(o, null) { adding = false }
}

@Composable
private fun Head(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 8.dp, start = 4.dp))
}

@Composable
private fun SetRow(g: Groups.Set, onClick: () -> Unit) {
    val s = S
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Group, contentDescription = null, tint = if (g.group != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(g.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(s.groupPeople(g.guests.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** One group (or everyone one person referred): its people, a duty for all, and their details on WhatsApp. */
@Composable
fun GroupScreen(nav: NavController, occId: String, key: String) {
    val s = S
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val set = Groups.find(o, key) ?: run { EmptyState(s.none); return }
    val own = set.group
    val profile by Prefs.profile.collectAsState()
    val canEdit = o.canEdit(profile.phone)
    var editing by remember { mutableStateOf(false) }
    var giving by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            MsTopBar(set.name, subtitle = (if (own == null) s.throughLabel + " · " else "") + s.groupPeople(set.guests.size), onBack = { nav.popBackStack() }) {
                if (canEdit && own != null) {
                    IconButton(onClick = { editing = true }) { Icon(Icons.Default.Edit, contentDescription = s.groupChangePeople) }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, contentDescription = s.delete) }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (canEdit) item(key = "actions") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (own != null) FilledTonalButton(onClick = { editing = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Checklist, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.groupChangePeople, fontWeight = FontWeight.Bold)
                    }
                    if (set.guests.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { giving = true }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text(s.giveDuty, maxLines = 1) }
                        Button(onClick = { nav.navigate(Routes.sendDetails(o.id, set.key)) }, shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen), modifier = Modifier.weight(1f)) { Text(s.sendDetails, maxLines = 1) }
                    }
                }
            }
            if (set.guests.isEmpty()) item(key = "none") { EmptyState(s.groupEmpty) }
            items(set.guests, key = { it.id }) { g ->
                Card(Modifier.fillMaxWidth().clickable { nav.navigate(Routes.yatri(o.id, g.id)) }, shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Row(Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text((if (g.no > 0) s.memberNo(g.no) + "  " else "") + g.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val line = listOf(Phones.pretty(g.phone), if (own != null) g.through else "").filter { it.isNotBlank() }.joinToString(" · ")
                            if (line.isNotBlank()) Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (canEdit && own != null) IconButton(onClick = { Groups.remove(o.id, own.id, g.id) }) { Icon(Icons.Default.Close, contentDescription = s.groupTakeOut) }
                        else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    if (editing && own != null) GroupEditor(o, own) { editing = false }
    if (giving) GiveDutyDialog(o, set.guests.map { Links.of(o).key(it) }, onDismiss = { giving = false }) { giving = false }
    if (confirmDelete && own != null) ConfirmDelete(own.name, onConfirm = { confirmDelete = false; nav.popBackStack(); Groups.delete(o.id, own.id) }, onDismiss = { confirmDelete = false })
}

/**
 * Sending yatris their details: what to include, one message for everybody or each their own, the message as it
 * will go, and the buttons that open WhatsApp. Nothing is sent until Send is pressed in WhatsApp.
 */
@Composable
fun SendDetailsScreen(nav: NavController, occId: String, key: String) {
    val s = S
    val context = LocalContext.current
    val o = rememberOccasion(occId) ?: run { EmptyState(s.none); return }
    val set = Groups.find(o, key) ?: run { EmptyState(s.none); return }
    val single = set.guests.singleOrNull()
    // Others on the same mobile as a single yatri: one message can cover all of them.
    val family = remember(o, key) { if (single == null || single.phone.isBlank()) emptyList() else o.guests.filter { it.phone == single.phone && it.id != single.id } }
    var off by rememberSaveable { mutableStateOf("") }
    var each by rememberSaveable { mutableStateOf(false) }
    var mobiles by rememberSaveable { mutableStateOf(false) }
    var withFamily by rememberSaveable { mutableStateOf(true) }
    var opened by rememberSaveable { mutableStateOf("") }
    val people: List<Guest> = if (single != null && withFamily) listOf(single) + family else set.guests
    val available = remember(o, people) { YatriDetails.available(o, people) }
    val parts = available.filter { it.name !in off.split(",") }.toSet()
    val missing = if (YatriDetails.Part.STAY in parts) YatriDetails.roomMissing(o, people) else emptyList()
    val noTurn = remember(o, people) { YatriDetails.turnMissing(o, people) }
    fun names(list: List<Guest>) = list.take(5).joinToString(", ") { it.name } + if (list.size > 5) "…" else ""

    Scaffold(topBar = { MsTopBar(s.sendDetails, subtitle = set.name.ifBlank { s.groupPeople(set.guests.size) }, onBack = { nav.popBackStack() }) }) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "what") {
                Column {
                    Head(s.sendWhat)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        available.forEach { p ->
                            FilterChip(selected = p in parts, label = { Text(s.detailPart(p)) }, onClick = {
                                val list = off.split(",").filter { it.isNotBlank() }
                                off = (if (p.name in list) list - p.name else list + p.name).joinToString(",")
                            })
                        }
                    }
                    if (single == null) {
                        Head(s.sendHow)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = !each, onClick = { each = false }, label = { Text(s.sendOneMessage) })
                            FilterChip(selected = each, onClick = { each = true }, label = { Text(s.sendEachOwn) })
                        }
                        if (!each) Tick(mobiles, s.sendWithMobiles) { mobiles = it }
                    } else if (family.isNotEmpty()) Tick(withFamily, s.sendFamily(names(family))) { withFamily = it }
                    if (noTurn.isNotEmpty()) Text("⚠ " + s.sendTurnMissing(noTurn.size, names(noTurn)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
                    if (missing.isNotEmpty()) Text("⚠ " + s.sendRoomMissing(missing.size, names(missing)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
                }
            }
            if (parts.isEmpty()) item(key = "nothing") { Text(s.sendNothing, Modifier.padding(12.dp)) }
            else if (single == null && each) {
                val chats = YatriDetails.chats(people)
                val done = opened.split(",").toSet()
                val noMobile = people.filter { !Phones.isValid(it.phone) }
                item(key = "each") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.sendEachHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(s.sendOpened(chats.count { it[0].id in done }, chats.size), fontWeight = FontWeight.Bold)
                        if (noMobile.isNotEmpty()) Text("⚠ " + s.sendNoMobile(noMobile.joinToString(", ") { it.name }), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
                items(chats, key = { it[0].id }) { chat ->
                    Card(Modifier.fillMaxWidth().clickable {
                        opened = (opened.split(",").filter { it.isNotBlank() } + chat[0].id).distinct().joinToString(",")
                        WhatsApp.chat(context, chat[0].phone, YatriDetails.family(s, o, chat, parts))
                    }, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(chat.joinToString(", ") { it.name }, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Text(Phones.pretty(chat[0].phone), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (chat[0].id in done) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = WhatsAppGreen)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = s.whatsApp, tint = WhatsAppGreen)
                        }
                    }
                }
                chats.firstOrNull()?.let { first -> item(key = "sample") { Preview(YatriDetails.family(s, o, first, parts)) } }
            } else {
                val texts = if (single != null) listOf(YatriDetails.family(s, o, people, parts)) else YatriDetails.group(s, o, set.name, people, parts, mobiles)
                texts.forEachIndexed { i, text ->
                    item(key = "send$i") {
                        Button(
                            onClick = {
                                if (single != null && Phones.isValid(single.phone)) WhatsApp.chat(context, single.phone, text) else WhatsApp.share(context, text)
                            },
                            shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen), modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (texts.size > 1) s.sendPart(i + 1, texts.size) else s.sendOnWhatsApp, fontWeight = FontWeight.Bold)
                        }
                    }
                    item(key = "text$i") { Preview(text) }
                }
            }
        }
    }
}

@Composable
private fun Tick(on: Boolean, text: String, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!on) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = on, onCheckedChange = onChange)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** The message as WhatsApp will get it. */
@Composable
private fun Preview(text: String) {
    val s = S
    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(s.sendPreview, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            SelectionContainer { Text(text, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
