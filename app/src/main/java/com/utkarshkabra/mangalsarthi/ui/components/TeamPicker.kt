package com.utkarshkabra.mangalsarthi.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Groups
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Links
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Sevas
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.*

/*
 * Choosing people for a duty or a सेवा पारी turn: karyakartas and yatris in one list, one at a time or a whole
 * group. A person is a "key": their id in the People list, or "g:<yatri id>" for a yatri who is not in it yet
 * (Sevas.resolve turns keys into people when the choice is saved).
 */

private class Choice(val key: String, val name: String, val sub: String, val guestId: String?, val yatri: Boolean, val matches: (String) -> Boolean)

/** Everyone who can be chosen: the People list (with number and group for those on the yatra), then the other yatris. */
private fun choices(o: Occasion, s: Strings, yatrisOnly: Boolean): List<Choice> {
    val links = Links.of(o)
    fun sub(vararg parts: String) = parts.filter { it.isNotBlank() }.joinToString(" · ")
    fun number(no: Int) = if (no > 0) "#$no" else ""
    val people = o.people.sortedBy { it.name }.map { p ->
        val g = links.guest(p)
        Choice(p.id, p.name, sub(number(g?.no ?: 0), Phones.pretty(p.phone), g?.through.orEmpty()), g?.id, false) { q ->
            HindiNames.matches(p, q) || (g != null && (Stays.matches(g, q) || (g.no > 0 && g.no.toString() == q.trim().removePrefix("#"))))
        }
    }
    val yatris = o.guests.filter { yatrisOnly || links.person(it) == null }
        .sortedWith(compareBy({ if (it.no > 0) it.no else Int.MAX_VALUE }, { it.name }))
        .map { g ->
            val mate = if (yatrisOnly) "" else links.mate(g)?.let { s.teamSameNumber(it.name) }.orEmpty()
            Choice("g:" + g.id, g.name, sub(number(g.no), Phones.pretty(g.phone), g.through, mate), g.id, true) { q ->
                Stays.matches(g, q) || (g.no > 0 && g.no.toString() == q.trim().removePrefix("#"))
            }
        }
    return if (yatrisOnly) yatris else people + yatris
}

/** The name behind a key. */
fun nameOfKey(o: Occasion, key: String): String =
    if (key.startsWith("g:")) o.guests.firstOrNull { it.id == key.drop(2) }?.name.orEmpty() else o.person(key)?.name.orEmpty()

/**
 * The full-screen people picker. [busy] says what else a person has at that time ("" when free). [top] and
 * [bottom] get the keys chosen so far. [onSave] gets the people's ids. With [yatrisOnly] the list is the yatris
 * alone, and [onSave] gets their own ids; nobody is added to the People list. [head] stays above the search.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamPicker(
    o: Occasion,
    title: String,
    selected: List<String>,
    onDismiss: () -> Unit,
    subtitle: (Int) -> String = { "" },
    busy: (String) -> String = { "" },
    top: @Composable (List<String>) -> Unit = {},
    bottom: @Composable (List<String>) -> Unit = {},
    yatrisOnly: Boolean = false,
    canSave: Boolean = true,
    head: @Composable () -> Unit = {},
    onSave: (List<String>) -> Unit,
) {
    val s = S
    val all = remember(o, s) { choices(o, s, yatrisOnly) }
    // Groups made in the app, and apart from them the yatris each person referred.
    val own = remember(o) { Groups.own(o).filter { it.guests.isNotEmpty() } }
    val referred = remember(o) { Groups.referred(o) }
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var showAll by remember { mutableStateOf(false) }
    val picked = remember { mutableStateListOf<String>().apply { addAll(selected.filter { nameOfKey(o, it).isNotBlank() }) } }
    val members = (own + referred).firstOrNull { it.key == group }?.ids
    val inGroup = all.filter { members == null || it.guestId in members }
    val shown = inGroup.filter { query.isBlank() || it.matches(query) }
    fun toggle(key: String) { if (key in picked) picked.remove(key) else picked.add(key) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().imePadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = s.cancel) }
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val line = subtitle(picked.size)
                        if (line.isNotBlank()) Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(enabled = canSave, onClick = { onSave(if (yatrisOnly) picked.map { it.drop(2) } else Sevas.resolve(o.id, picked.toList())) }) { Text(s.save, fontWeight = FontWeight.Bold) }
                }
                head()
                SearchPill(query, { query = it }, s.search, Modifier.padding(horizontal = 12.dp))
                SetChips(s.groupsTitle, own, group) { group = it }
                SetChips(s.throughLabel, referred, group) { group = it }
                HorizontalDivider()
                LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp)) {
                    item(key = "top") { top(picked.toList()) }
                    if (picked.isNotEmpty()) item(key = "chosen") {
                        Column(Modifier.padding(bottom = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(s.teamChosen(picked.size), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(s.teamChosenHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { picked.clear() }) { Text(s.teamClear, color = MaterialTheme.colorScheme.error) }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (if (showAll) picked.toList() else picked.take(CHIPS)).forEach { key ->
                                    InputChip(
                                        selected = true, onClick = { picked.remove(key) },
                                        label = { Text(nameOfKey(o, key), maxLines = 1) },
                                        trailingIcon = { Icon(Icons.Default.Close, contentDescription = s.delete, modifier = Modifier.size(16.dp)) },
                                    )
                                }
                                if (!showAll && picked.size > CHIPS) TextButton(onClick = { showAll = true }) { Text(s.teamShowAll + " (+${picked.size - CHIPS})") }
                            }
                        }
                    }
                    if (members != null) item(key = "whole") {
                        val keys = inGroup.map { it.key }
                        val missing = keys.filter { it !in picked }
                        if (missing.isNotEmpty()) FilledTonalButton(onClick = { picked.addAll(missing) }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                            Text(s.teamAddGroup(missing.size), fontWeight = FontWeight.Bold)
                        } else TextButton(onClick = { picked.removeAll(keys.toSet()) }, modifier = Modifier.fillMaxWidth()) {
                            Text(s.teamRemoveGroup(keys.size), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (shown.isEmpty()) item(key = "none") { Text(if (all.isEmpty()) s.noPeople else s.notFound, Modifier.padding(16.dp)) }
                    for (yatri in listOf(false, true)) {
                        val part = shown.filter { it.yatri == yatri }
                        if (part.isEmpty()) continue
                        if (all.any { it.yatri }) item(key = "h$yatri") {
                            Text(if (yatri) s.yatrisHeading else s.karyakartaHeading, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
                        }
                        items(part, key = { it.key }) { c ->
                            val clash = if (yatri) "" else busy(c.key)
                            Row(Modifier.fillMaxWidth().clickable { toggle(c.key) }, verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = c.key in picked, onCheckedChange = { toggle(c.key) })
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (c.sub.isNotBlank()) Text(c.sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (clash.isNotBlank()) Text("⚠ $clash", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                bottom(picked.toList())
            }
        }
    }
}

/** One line of groups to choose from, with its name in front. Tapping the chosen one again shows everybody. */
@Composable
fun SetChips(title: String, sets: List<Groups.Set>, chosen: String, onPick: (String) -> Unit) {
    if (sets.isEmpty()) return
    LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        item(key = "title") { Text("$title:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary) }
        items(sets, key = { it.key }) { g ->
            FilterChip(selected = chosen == g.key, onClick = { onPick(if (chosen == g.key) "" else g.key) }, label = { Text(g.name + " · " + g.guests.size, maxLines = 1) })
        }
    }
}

/** Names shown under "chosen" before "show all". */
private const val CHIPS = 12

/** "31 Dec, सुबह 9:30 – सुबह 11:30" for a turn; day and time (when it has them) for a duty. */
private fun whenText(s: Strings, e: Event, d: Duty): String {
    val (a, b) = Sevas.times(e, d).firstOrNull() ?: return (d.startDate() ?: e.localDate())?.let { Fmt.dateShort(it, s) }.orEmpty()
    val day = Fmt.dateShort(a.toLocalDate(), s) + ", " + Fmt.time(a.toLocalTime(), s)
    return if (e.seva != null) day + " – " + Fmt.time(b.toLocalTime(), s) else day
}

/**
 * Gives several people a turn or a duty at once. From a turn ([from]), its people go to other turns, either as
 * well as this one or instead of it. Shows who is busy at the times chosen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GiveDutyDialog(o: Occasion, keys: List<String>, from: Duty? = null, onDismiss: () -> Unit, onDone: () -> Unit) {
    val s = S
    val chosen = remember { mutableStateListOf<String>() }
    var keep by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    val turns = remember(o) { o.sevas().flatMap { e -> Sevas.turnsOf(e).map { e to it } }.filter { it.second.id != from?.id } }
    val duties = remember(o) {
        if (from != null) emptyList()
        else o.workDuties().sortedWith(compareBy({ Sevas.times(it.first, it.second).firstOrNull()?.first ?: (it.second.startDate() ?: it.first.localDate())?.atTime(23, 59) ?: java.time.LocalDateTime.MAX }, { it.second.title }))
    }
    val q = query.trim()
    fun fits(e: Event, d: Duty) = q.isBlank() || e.name.contains(q, true) || d.title.contains(q, true)
    val people = keys.filter { !it.startsWith("g:") }

    @Composable
    fun Line(e: Event, d: Duty, title: String) {
        val on = d.id in chosen
        val busy = if (!on) emptyList() else people.filter { p ->
            Sevas.times(e, d).any { (a, b) -> Sevas.clashes(o, p, a, b, d.id).any { keep || it.duty.id != from?.id } }
        }
        Row(Modifier.fillMaxWidth().clickable { if (on) chosen.remove(d.id) else chosen.add(d.id) }, verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = on, onCheckedChange = { if (on) chosen.remove(d.id) else chosen.add(d.id) })
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(listOf(if (e.seva == null) whenText(s, e, d) else "", s.peopleThere(d.personIds.size)).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (busy.isNotEmpty()) Text("⚠ " + s.busyThen(busy.size, busy.take(4).joinToString(", ") { nameOfKey(o, it) } + if (busy.size > 4) "…" else ""),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (from != null) s.toOtherTurn + " (${keys.size})" else s.givePeopleDuty(keys.size)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.givePeopleHelp, style = MaterialTheme.typography.bodySmall)
                if (from != null) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = keep, onClick = { keep = true }, label = { Text(s.keepHereToo) })
                    FilterChip(selected = !keep, onClick = { keep = false }, label = { Text(s.moveFromHere) })
                } else SearchPill(query, { query = it }, s.search)
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    turns.filter { (e, d) -> fits(e, d) }.groupBy { it.first }.forEach { (e, list) ->
                        item(key = "s" + e.id) { Text(e.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
                        items(list, key = { it.second.id }) { (ev, d) -> Line(ev, d, whenText(s, ev, d)) }
                    }
                    val rest = duties.filter { (e, d) -> fits(e, d) }
                    if (rest.isNotEmpty()) item(key = "duties") { Text(s.dutiesHeading, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp)) }
                    items(rest, key = { it.second.id }) { (e, d) -> Line(e, d, d.title) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = chosen.isNotEmpty() && keys.isNotEmpty(), onClick = {
                Sevas.addTo(o.id, Sevas.resolve(o.id, keys), chosen.toSet(), from?.id, keep)
                onDone()
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

/** Adds the chosen yatris to a group: one that exists, or a new one by name. Their other groups stay. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PutInGroupDialog(o: Occasion, guestIds: List<String>, onDismiss: () -> Unit, onDone: () -> Unit) {
    val s = S
    var name by remember { mutableStateOf("") }
    val groups = remember(o) { Groups.own(o) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.putInGroup + if (guestIds.size > 1) " (${guestIds.size})" else "") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.groupKeepsPeople, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(name, { name = it }, label = { Text(s.groupNew) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (groups.isNotEmpty()) LazyColumn(Modifier.weight(1f, fill = false)) {
                    item(key = "groups") {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            groups.forEach { g -> FilterChip(selected = name.trim() == g.name, onClick = { name = g.name }, label = { Text(g.name + " · " + g.guests.size) }) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                val old = groups.firstOrNull { it.name.trim() == name.trim() }?.group
                if (old != null) Groups.add(o.id, old.id, guestIds) else Groups.save(o.id, null, name, guestIds)
                onDone()
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}
