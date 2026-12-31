package com.utkarshkabra.mangalsarthi.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Role
import com.utkarshkabra.mangalsarthi.data.Samples
import com.utkarshkabra.mangalsarthi.data.Snapshots
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.Strings
import com.utkarshkabra.mangalsarthi.i18n.bannerChanged
import com.utkarshkabra.mangalsarthi.i18n.bannerSee
import com.utkarshkabra.mangalsarthi.i18n.careTitle
import com.utkarshkabra.mangalsarthi.i18n.endConfirm
import com.utkarshkabra.mangalsarthi.i18n.endHelp
import com.utkarshkabra.mangalsarthi.i18n.endNotYet
import com.utkarshkabra.mangalsarthi.i18n.endOccasion
import com.utkarshkabra.mangalsarthi.i18n.handOver
import com.utkarshkabra.mangalsarthi.i18n.handOverConfirm
import com.utkarshkabra.mangalsarthi.i18n.handOverHelp
import com.utkarshkabra.mangalsarthi.i18n.handOverNobody
import com.utkarshkabra.mangalsarthi.i18n.handOverNote
import com.utkarshkabra.mangalsarthi.i18n.handOverPick
import com.utkarshkabra.mangalsarthi.i18n.handedOver
import com.utkarshkabra.mangalsarthi.i18n.leaveConfirmTitle
import com.utkarshkabra.mangalsarthi.i18n.leaveHelp
import com.utkarshkabra.mangalsarthi.i18n.leaveOccasion
import com.utkarshkabra.mangalsarthi.i18n.leftMessage
import com.utkarshkabra.mangalsarthi.i18n.loudByOrganiser
import com.utkarshkabra.mangalsarthi.i18n.loudHelp
import com.utkarshkabra.mangalsarthi.i18n.loudTitle
import com.utkarshkabra.mangalsarthi.i18n.moreOptions
import com.utkarshkabra.mangalsarthi.i18n.notJoined
import com.utkarshkabra.mangalsarthi.i18n.notSeenYet
import com.utkarshkabra.mangalsarthi.i18n.removeBlocked
import com.utkarshkabra.mangalsarthi.i18n.removeFromPhone
import com.utkarshkabra.mangalsarthi.i18n.removeFromServer
import com.utkarshkabra.mangalsarthi.i18n.removeFromServerHelp
import com.utkarshkabra.mangalsarthi.i18n.reopenOccasion
import com.utkarshkabra.mangalsarthi.i18n.restoreConfirm
import com.utkarshkabra.mangalsarthi.i18n.restoreHelp
import com.utkarshkabra.mangalsarthi.i18n.restoreItem
import com.utkarshkabra.mangalsarthi.i18n.restoreNone
import com.utkarshkabra.mangalsarthi.i18n.restorePlan
import com.utkarshkabra.mangalsarthi.i18n.restored
import com.utkarshkabra.mangalsarthi.i18n.sampleDelete
import com.utkarshkabra.mangalsarthi.i18n.sampleDeleteHelp
import com.utkarshkabra.mangalsarthi.i18n.sampleRestart
import com.utkarshkabra.mangalsarthi.i18n.sampleRestartHelp
import com.utkarshkabra.mangalsarthi.i18n.sampleTag
import com.utkarshkabra.mangalsarthi.i18n.seenAction
import com.utkarshkabra.mangalsarthi.i18n.seenAtText
import com.utkarshkabra.mangalsarthi.i18n.stateLine
import com.utkarshkabra.mangalsarthi.i18n.tellOrganiser
import com.utkarshkabra.mangalsarthi.reminders.ReminderScheduler
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val Amber = Color(0xFFB26A00)

/** "5:42 PM" today, or "3 Dec · 5:42 PM" on another day. */
fun whenShort(ms: Long, s: Strings): String {
    val t = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDateTime()
    val time = Fmt.time(t.toLocalTime(), s)
    return if (t.toLocalDate() == LocalDate.now()) time else Fmt.dateShort(t.toLocalDate(), s) + " · " + time
}

// ---------------------------------------------------------------- "Your duty changed"

/** A bar above the tabs when a live plan changed one of your duties and you haven't tapped "seen" yet. */
@Composable
fun MyChangesBanner(o: Occasion, myPhone: String, onSee: () -> Unit) {
    val s = S
    val links by Live.links.collectAsState()
    val seenVersion by Live.seenVersion.collectAsState()
    if (o.id !in links || o.ended) return
    val me = o.personByPhone(myPhone) ?: return
    val latest = Live.lastChangeFor(o, me.id)
    val seen = remember(seenVersion, o.id) { Prefs.seenAt(o.id) }
    if (latest == 0L || seen >= latest) return
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
            Spacer(Modifier.width(10.dp))
            Text(
                s.bannerChanged, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            TextButton(onClick = onSee) { Text(s.bannerSee) }
            Button(onClick = { Live.markSeen(o.id) }, shape = RoundedCornerShape(50)) { Text(s.seenAction) }
        }
    }
}

// ---------------------------------------------------------------- What the organiser sees about a person

/** Under a team member on a duty (editors, live plans): seen or not, and the status they set for this duty. */
@Composable
fun MemberLine(o: Occasion, d: Duty, p: Person) {
    val s = S
    val links by Live.links.collectAsState()
    val all by Live.statuses.collectAsState()
    if (o.id !in links) return
    val st = all[o.id]?.get(p.id)
    if (st == null) {
        Text(s.notJoined, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val latest = Live.lastChangeFor(o, p.id)
    if (latest > 0 && st.seenAt < latest) {
        Text(s.notSeenYet, style = MaterialTheme.typography.labelMedium, color = Amber, fontWeight = FontWeight.SemiBold)
    } else if (st.seenAt > 0) {
        Text(s.seenAtText(whenShort(st.seenAt, s)), style = MaterialTheme.typography.labelMedium, color = LeafGreen, fontWeight = FontWeight.SemiBold)
    }
    val state = st.states[d.id]
    if (state != null) {
        Text(
            s.stateLine(state, whenShort(st.stateAt[d.id] ?: 0L, s)),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Samagri items of this duty ticked by team members on their own phones: item to the names who ticked it. */
@Composable
fun rememberMemberTicks(o: Occasion, d: Duty): Map<String, List<String>> {
    val all by Live.statuses.collectAsState()
    val forOcc = all[o.id] ?: return emptyMap()
    val out = LinkedHashMap<String, MutableList<String>>()
    for ((personId, st) in forOcc) {
        val name = o.person(personId)?.name ?: continue
        st.ticks[d.id]?.forEach { item -> if (item in d.items) out.getOrPut(item) { mutableListOf() } += name }
    }
    return out
}

// ---------------------------------------------------------------- Loud alarm

/** "Ring loudly": set for everyone by an editor, or by a team member for themselves. */
@Composable
fun LoudRow(o: Occasion, eventId: String, d: Duty, canEdit: Boolean, mine: Boolean) {
    if (!canEdit && !mine) return
    val s = S
    val context = LocalContext.current
    var local by remember(d.id) { mutableStateOf(d.id in Prefs.loudDuties) }
    val checked = if (canEdit) d.loud else d.loud || local
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🔊", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.loudTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    if (!canEdit && d.loud) s.loudByOrganiser else s.loudHelp,
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                enabled = canEdit || !d.loud,
                onCheckedChange = { on ->
                    if (canEdit) {
                        Repo.upsertDuty(o.id, eventId, d.copy(loud = on))
                    } else {
                        local = on
                        Prefs.loudDuties = if (on) Prefs.loudDuties + d.id else Prefs.loudDuties - d.id
                        ReminderScheduler.rescheduleAll(context)
                    }
                },
            )
        }
    }
}

// ---------------------------------------------------------------- Leave, hand over, end, restore

private class Care(o: Occasion, myPhone: String) {
    val organiser = o.isOrganiser(myPhone)
    val candidates = o.people.filter { it.phone.isNotBlank() && it.phone != myPhone }
    val lastDay: LocalDate? = o.dateRange()?.second
    val over = lastDay == null || LocalDate.now().isAfter(lastDay)
    /** An organiser can't remove the aayojan while others depend on them, unless it has ended. */
    val mayRemove = !organiser || o.ended || candidates.isEmpty() || o.sample
}

private enum class CareDialog { LEAVE, HAND_OVER, END, REOPEN, RESTORE }

/** In the occasion's settings (organisers and collaborators). */
@Composable
fun CareSection(nav: NavController, o: Occasion) {
    val s = S
    if (o.sample) { SampleCare(nav, o); return }
    val profile by Prefs.profile.collectAsState()
    val care = Care(o, profile.phone)
    var dialog by remember { mutableStateOf<CareDialog?>(null) }

    SectionHeader(s.careTitle)
    CareButton(Icons.Default.History, s.restorePlan, s.restoreHelp) { dialog = CareDialog.RESTORE }
    if (care.organiser && profile.phone.isNotBlank()) {
        CareButton(Icons.Default.SwapHoriz, s.handOver, if (care.candidates.isEmpty()) s.handOverNobody else s.handOverHelp, enabled = care.candidates.isNotEmpty()) {
            dialog = CareDialog.HAND_OVER
        }
        CareButton(
            Icons.Default.TaskAlt, s.endOccasion,
            if (care.over) s.endHelp else s.endNotYet(Fmt.dateShort(care.lastDay, s)),
            enabled = care.over,
        ) { dialog = CareDialog.END }
    }
    CareButton(
        Icons.AutoMirrored.Filled.ExitToApp,
        if (care.organiser) s.removeFromPhone else s.leaveOccasion,
        if (care.mayRemove) s.leaveHelp else s.removeBlocked,
        enabled = care.mayRemove,
        danger = true,
    ) { dialog = CareDialog.LEAVE }

    CareDialogs(nav, o, dialog) { dialog = null }
}

/** A sample plan is only started again or deleted; there is nobody to hand it over to. */
@Composable
private fun SampleCare(nav: NavController, o: Occasion) {
    val s = S
    val context = LocalContext.current
    var restart by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }
    fun home() = nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } }

    SectionHeader(s.sampleTag)
    CareButton(Icons.Default.History, s.sampleRestart, s.sampleRestartHelp) { restart = true }
    CareButton(Icons.AutoMirrored.Filled.ExitToApp, s.sampleDelete, s.sampleDeleteHelp, danger = true) { delete = true }

    if (restart) AlertDialog(
        onDismissRequest = { restart = false },
        title = { Text(s.sampleRestart) },
        text = { Text(s.sampleRestartHelp) },
        confirmButton = {
            TextButton(onClick = {
                restart = false
                val kind = Samples.kindOf(o)
                home()
                if (kind != null) Samples.add(context, kind)
            }) { Text(s.sampleRestart) }
        },
        dismissButton = { TextButton(onClick = { restart = false }) { Text(s.cancel) } },
    )
    if (delete) ConfirmDelete(o.name, onConfirm = { home(); Repo.delete(o.id) }, onDismiss = { delete = false })
}

/** The ⋮ menu for people who can't open the settings (karyakartas, or anyone once the aayojan has ended). */
@Composable
fun CareMenu(nav: NavController, o: Occasion) {
    val s = S
    val profile by Prefs.profile.collectAsState()
    val care = Care(o, profile.phone)
    var open by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf<CareDialog?>(null) }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.Default.MoreVert, contentDescription = s.moreOptions) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (o.ended && care.organiser) {
                DropdownMenuItem(
                    text = { Text(s.reopenOccasion) },
                    leadingIcon = { Icon(Icons.Default.LockOpen, contentDescription = null) },
                    onClick = { open = false; dialog = CareDialog.REOPEN },
                )
            }
            DropdownMenuItem(
                text = { Text(if (care.organiser) s.removeFromPhone else s.leaveOccasion, color = MaterialTheme.colorScheme.error) },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                enabled = care.mayRemove,
                onClick = { open = false; dialog = CareDialog.LEAVE },
            )
        }
    }
    CareDialogs(nav, o, dialog) { dialog = null }
}

@Composable
private fun CareButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, help: String,
    enabled: Boolean = true, danger: Boolean = false, onClick: () -> Unit,
) {
    val tint = when {
        !enabled -> MaterialTheme.colorScheme.outline
        danger -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    OutlinedButton(onClick = onClick, enabled = enabled, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = tint)
                Text(help, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CareDialogs(nav: NavController, o: Occasion, dialog: CareDialog?, close: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val profile by Prefs.profile.collectAsState()
    when (dialog) {
        null -> {}
        CareDialog.LEAVE -> {
            val canTell = !o.isOrganiser(profile.phone) && Phones.isValid(o.organizerPhone)
            var tell by remember { mutableStateOf(canTell) }
            // The phone that made the plan live may also take it off the server for everyone.
            val owner = Live.isOwner(o.id)
            var offServer by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = close,
                title = { Text(s.leaveConfirmTitle(o.name)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(s.leaveHelp)
                        if (canTell) Row(Modifier.fillMaxWidth().clickable { tell = !tell }, verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(tell, { tell = it })
                            Text(s.tellOrganiser)
                        }
                        if (owner) Row(Modifier.fillMaxWidth().clickable { offServer = !offServer }, verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(offServer, { offServer = it })
                            Column {
                                Text(s.removeFromServer)
                                Text(s.removeFromServerHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        close()
                        val id = o.id
                        val organiserPhone = o.organizerPhone
                        val message = s.leftMessage(profile.name, o.name)
                        nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } }
                        if (owner && offServer) Live.removeFromServer(id)
                        Repo.delete(id)
                        if (tell) WhatsApp.chat(context, organiserPhone, message)
                    }) { Text(if (o.isOrganiser(profile.phone)) s.removeFromPhone else s.leaveOccasion, color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = close) { Text(s.cancel) } },
            )
        }
        CareDialog.HAND_OVER -> {
            var picked by remember { mutableStateOf<Person?>(null) }
            val people = o.people.filter { it.phone.isNotBlank() && it.phone != profile.phone }
                .sortedWith(compareByDescending<Person> { it.role }.thenBy { it.name })
            val p = picked
            if (p == null) {
                AlertDialog(
                    onDismissRequest = close,
                    title = { Text(s.handOverPick) },
                    text = {
                        LazyColumn(Modifier.heightIn(max = 380.dp)) {
                            items(people, key = { it.id }) { person ->
                                Row(
                                    Modifier.fillMaxWidth().clickable { picked = person }.padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Avatar(person.name, person.id, 34.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(person.name, style = MaterialTheme.typography.bodyLarge)
                                        Text(Phones.pretty(person.phone), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = close) { Text(s.cancel) } },
                )
            } else {
                AlertDialog(
                    onDismissRequest = close,
                    title = { Text(s.handOverConfirm(p.name)) },
                    text = { Text(s.handOverNote) },
                    confirmButton = {
                        TextButton(onClick = {
                            handOver(o.id, p, profile.phone, profile.name)
                            Toast.makeText(context, s.handedOver, Toast.LENGTH_SHORT).show()
                            close()
                        }) { Text(s.handOver) }
                    },
                    dismissButton = { TextButton(onClick = close) { Text(s.cancel) } },
                )
            }
        }
        CareDialog.END -> AlertDialog(
            onDismissRequest = close,
            title = { Text(s.endOccasion) },
            text = { Text(s.endConfirm) },
            confirmButton = {
                TextButton(onClick = {
                    Repo.update(o.id) { it.copy(ended = true) }
                    close()
                    nav.popBackStack()
                }) { Text(s.endOccasion) }
            },
            dismissButton = { TextButton(onClick = close) { Text(s.cancel) } },
        )
        CareDialog.REOPEN -> AlertDialog(
            onDismissRequest = close,
            title = { Text(s.reopenOccasion) },
            text = { Text(o.name) },
            confirmButton = {
                TextButton(onClick = { Repo.update(o.id) { it.copy(ended = false) }; close() }) { Text(s.reopenOccasion) }
            },
            dismissButton = { TextButton(onClick = close) { Text(s.cancel) } },
        )
        CareDialog.RESTORE -> {
            val copies = remember(o.id) { Snapshots.list(o.id) }
            var chosen by remember { mutableStateOf<Pair<LocalDate, Occasion>?>(null) }
            val c = chosen
            if (c == null) {
                AlertDialog(
                    onDismissRequest = close,
                    title = { Text(s.restorePlan) },
                    text = {
                        if (copies.isEmpty()) Text(s.restoreNone)
                        else LazyColumn(Modifier.heightIn(max = 380.dp)) {
                            items(copies, key = { it.first.toString() }) { (day, plan) ->
                                Text(
                                    s.restoreItem(Fmt.date(day, s), plan.events.size, plan.allDuties().size),
                                    Modifier.fillMaxWidth().clickable { chosen = day to plan }.padding(vertical = 12.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                HorizontalDivider()
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = close) { Text(s.close) } },
                )
            } else {
                AlertDialog(
                    onDismissRequest = close,
                    title = { Text(s.restorePlan) },
                    text = { Text(s.restoreConfirm(Fmt.date(c.first, s))) },
                    confirmButton = {
                        TextButton(onClick = {
                            Snapshots.restore(c.second)
                            Toast.makeText(context, s.restored, Toast.LENGTH_SHORT).show()
                            close()
                        }) { Text(s.restorePlan) }
                    },
                    dismissButton = { TextButton(onClick = close) { Text(s.cancel) } },
                )
            }
        }
    }
}

/** Makes [p] the organiser. The old organiser stays on as a collaborator, so they can still edit or leave. */
private fun handOver(occId: String, p: Person, myPhone: String, myName: String) {
    val now = System.currentTimeMillis()
    Repo.update(occId) { cur ->
        val me = cur.personByPhone(myPhone)
        var people = cur.people.map {
            when (it.id) {
                p.id -> it.copy(role = Role.COLLABORATOR, updatedAt = now)
                me?.id -> it.copy(role = Role.COLLABORATOR, updatedAt = now)
                else -> it
            }
        }
        if (me == null && myPhone.isNotBlank()) {
            people = people + Person(Ids.new(), myName.ifBlank { cur.organizerName }, phone = myPhone, role = Role.COLLABORATOR, updatedAt = now)
        }
        cur.copy(organizerPhone = p.phone, organizerName = p.name, people = people)
    }
}
