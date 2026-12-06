package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion

/** Reads "name number" pairs from pasted text; handles two people on one line (two-column lists). */
object ListParser {
    private val number = Regex("""(?<!\d)(?:\+?91[\s-]?)?[6-9](?:[\s-]?\d){9}(?!\d)""")
    private val trimChars = " \t.,:;|-–—•*()[]/\\\"'".toSet()

    data class Found(val name: String, val phone: String)

    fun parse(text: String): List<Found> {
        val out = ArrayList<Found>()
        for (line in text.lines()) {
            var cursor = 0
            for (m in number.findAll(line)) {
                val name = line.substring(cursor, m.range.first).trim { it in trimChars || it.isDigit() }
                val phone = Phones.normalize(m.value)
                if (Phones.isValid(phone)) out += Found(name, phone)
                cursor = m.range.last + 1
            }
        }
        return out.distinctBy { it.phone }
    }
}

@Composable
fun PasteListScreen(nav: NavController, occId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: return
    var text by rememberSaveable { mutableStateOf("") }
    val found = remember(text) { ListParser.parse(text) }
    val existingPhones = o.people.map { it.phone }.toSet()
    val unchecked = remember { mutableStateListOf<String>() }
    val toAdd = found.filter { it.phone !in existingPhones && it.phone !in unchecked }

    Scaffold(topBar = { MsTopBar(s.pasteList, subtitle = o.name, onBack = { nav.popBackStack() }) }) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item { Text(s.pasteListHelp, style = MaterialTheme.typography.bodyMedium) }
            item {
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    placeholder = { Text(s.pasteListHint) },
                    minLines = 5, maxLines = 10, modifier = Modifier.fillMaxWidth(),
                )
            }
            if (found.isNotEmpty()) {
                item {
                    Text(s.foundPeople(found.size), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                item {
                    Button(
                        onClick = {
                            Repo.upsertPeople(o.id, toAdd.map { if (it.name.isBlank()) Person(Ids.new(), it.phone, phone = it.phone) else HindiNames.newPerson(it.name, it.phone) })
                            nav.popBackStack()
                        },
                        enabled = toAdd.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) { Text(s.addAll + " (${toAdd.size})") }
                }
            }
            itemsIndexed(found, key = { _, f -> f.phone }) { _, f ->
                val already = f.phone in existingPhones
                Row(
                    Modifier.fillMaxWidth().clickable(enabled = !already) {
                        if (f.phone in unchecked) unchecked.remove(f.phone) else unchecked.add(f.phone)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = !already && f.phone !in unchecked,
                        onCheckedChange = { if (it) unchecked.remove(f.phone) else unchecked.add(f.phone) },
                        enabled = !already,
                    )
                    Column {
                        Text(f.name.ifBlank { "?" }, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            Phones.pretty(f.phone) + if (already) " · " + s.alreadyAdded else "",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}
