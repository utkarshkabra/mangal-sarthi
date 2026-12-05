package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Dates
import com.utkarshkabra.mangalsarthi.data.PlanOps
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Templates
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.DateField
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.theme.Maroon
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun NewOccasionScreen(nav: NavController) {
    val s = S
    val occasions by Repo.occasions.collectAsState()
    Scaffold(topBar = { MsTopBar(s.newOccasionTitle, onBack = { nav.popBackStack() }) }) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (occasions.isNotEmpty()) {
                item {
                    Card(
                        Modifier.fillMaxWidth().clickable { nav.navigate(Routes.COPY) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(s.copyFromPrevious, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(s.copyFromPreviousHelp, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            item { SectionHeader(s.chooseTemplate) }
            items(Templates.all, key = { it.id }) { t ->
                ElevatedCard(Modifier.fillMaxWidth().clickable { nav.navigate(Routes.create(t.id)) }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(Templates.name(t, s.code), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Maroon)
                        Text(Templates.desc(t, s.code), style = MaterialTheme.typography.bodyMedium)
                        if (t.events.isNotEmpty()) {
                            Text(
                                s.eventsCount(t.events.count { !it.general }) + " · " + s.dutiesCount(t.events.sumOf { it.duties.size }),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateFromTemplateScreen(nav: NavController, templateId: String) {
    val s = S
    val template = Templates.all.firstOrNull { it.id == templateId } ?: Templates.blank
    val profile by Prefs.profile.collectAsState()
    var name by rememberSaveable { mutableStateOf("") }
    var mainDate by rememberSaveable { mutableStateOf(Dates.fmt(LocalDate.now().plusDays(30))) }

    Scaffold(topBar = { MsTopBar(Templates.name(template, s.code), onBack = { nav.popBackStack() }) }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text(s.occasionName) }, placeholder = { Text(s.occasionNameHint) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            DateField(s.mainDate, mainDate) { mainDate = it }
            Text(s.mainDateHelp, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    val d = Dates.parseDate(mainDate) ?: LocalDate.now()
                    val occ = PlanOps.withOrganizer(
                        Templates.apply(template, name.trim(), d, s.code, now),
                        profile.name, profile.phone, now,
                    )
                    Repo.write(occ)
                    nav.navigate(Routes.occ(occ.id)) { popUpTo(Routes.HOME) }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text(s.create, style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
fun CopyOccasionScreen(nav: NavController) {
    val s = S
    val occasions by Repo.occasions.collectAsState()
    val profile by Prefs.profile.collectAsState()
    var sourceId by rememberSaveable { mutableStateOf(occasions.firstOrNull()?.id ?: "") }
    val source = occasions.firstOrNull { it.id == sourceId }
    var name by rememberSaveable { mutableStateOf("") }
    var oldMain by rememberSaveable(sourceId) { mutableStateOf(source?.let { PlanOps.guessMainDate(it) } ?: "") }
    var newMain by rememberSaveable { mutableStateOf(Dates.fmt(LocalDate.now().plusDays(30))) }
    var people by rememberSaveable { mutableStateOf(true) }
    var vendors by rememberSaveable { mutableStateOf(true) }
    var events by rememberSaveable { mutableStateOf(true) }
    var assignments by rememberSaveable { mutableStateOf(true) }

    Scaffold(topBar = { MsTopBar(s.copyTitle, onBack = { nav.popBackStack() }) }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionHeader(s.copySource)
            occasions.forEach { o ->
                Row(
                    Modifier.fillMaxWidth().clickable { sourceId = o.id },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = o.id == sourceId, onClick = { sourceId = o.id })
                    Column {
                        Text(o.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(Fmt.occasionRange(o, s), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            SectionHeader(s.whatToCopy)
            CheckRow(s.copyPeople, people) { people = it }
            CheckRow(s.copyVendors, vendors) { vendors = it }
            CheckRow(s.copyEvents, events) { events = it }
            if (events && people) CheckRow(s.copyAssignments, assignments) { assignments = it }

            SectionHeader(s.occasionName)
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text(s.occasionName) }, placeholder = { Text(s.occasionNameHint) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            if (events) {
                DateField(s.oldMainDate, oldMain) { oldMain = it }
                DateField(s.newMainDate, newMain) { newMain = it }
                val a = Dates.parseDate(oldMain)
                val b = Dates.parseDate(newMain)
                if (a != null && b != null) {
                    Text(s.datesShift(ChronoUnit.DAYS.between(a, b)), color = MaterialTheme.colorScheme.secondary)
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val src = source ?: return@Button
                    val occ = PlanOps.copyFrom(
                        src, name.trim(), oldMain, newMain,
                        PlanOps.CopyOptions(people, vendors, events, assignments),
                        profile.name, profile.phone, System.currentTimeMillis(),
                    )
                    Repo.write(occ)
                    nav.navigate(Routes.occ(occ.id)) { popUpTo(Routes.HOME) }
                },
                enabled = source != null && name.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text(s.create, style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
