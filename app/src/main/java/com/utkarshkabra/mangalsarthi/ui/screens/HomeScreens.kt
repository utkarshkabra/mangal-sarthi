@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.utkarshkabra.mangalsarthi.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.AppEvents
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Profile
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Samples
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.Langs
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.appColour
import com.utkarshkabra.mangalsarthi.i18n.appColourHelp
import com.utkarshkabra.mangalsarthi.i18n.sampleTag
import com.utkarshkabra.mangalsarthi.i18n.updateNow
import com.utkarshkabra.mangalsarthi.i18n.yatraPlan
import com.utkarshkabra.mangalsarthi.i18n.yatris
import com.utkarshkabra.mangalsarthi.i18n.yatrasTitle
import com.utkarshkabra.mangalsarthi.reminders.Notifications
import com.utkarshkabra.mangalsarthi.reminders.ReminderScheduler
import com.utkarshkabra.mangalsarthi.share.PlanLink
import com.utkarshkabra.mangalsarthi.share.Updates
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.DutyCard
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.Pill
import com.utkarshkabra.mangalsarthi.ui.components.SampleCards
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.SkinPicker
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.theme.Accent
import com.utkarshkabra.mangalsarthi.ui.theme.headingStyle
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Composable
fun OnboardingScreen() {
    val s = S
    val profile by Prefs.profile.collectAsState()
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var phone by rememberSaveable { mutableStateOf(profile.phone) }
    var tried by remember { mutableStateOf(false) }
    val normalized = Phones.normalize(phone)
    val valid = Phones.isValid(normalized) && name.isNotBlank()

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        // Coloured welcome band; it follows the colour chosen below.
        Column(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Celebration, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
            }
            Text(s.appName, style = headingStyle(32), color = Color.White)
            Text(s.tagline, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.9f))
        }
        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionHeader(s.chooseLanguage)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Langs.choices.forEach { (code, label) ->
                    FilterChip(
                        selected = profile.lang == code,
                        onClick = { Prefs.save(profile.copy(lang = code)) },
                        label = { Text(label, style = MaterialTheme.typography.titleMedium) },
                    )
                }
            }

            SectionHeader(s.appColour)
            SkinPicker()
            Text(s.appColourHelp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            SectionHeader(s.welcomeTitle)
            Text(s.welcomeBody, style = MaterialTheme.typography.bodyLarge)

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text(s.yourName) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = phone, onValueChange = { phone = it },
                label = { Text(s.yourMobile) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = tried && !Phones.isValid(normalized),
                supportingText = { Text(if (tried && !Phones.isValid(normalized)) s.invalidMobile else s.mobileHelp) },
            )
            Button(
                onClick = {
                    tried = true
                    if (valid) Prefs.save(profile.copy(name = name.trim(), phone = normalized, onboarded = true))
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text(s.start, style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private data class UpcomingDuty(val occ: Occasion, val event: Event, val duty: Duty, val at: LocalDateTime, val day: LocalDate)

private fun upcomingFor(occasions: List<Occasion>, profile: Profile): List<UpcomingDuty> {
    val now = LocalDateTime.now().minusHours(2)
    val out = ArrayList<UpcomingDuty>()
    for (o in occasions) {
        if (o.sample) continue
        val me = o.personByPhone(profile.phone) ?: continue
        for ((e, d) in o.allDuties()) {
            if (me.id !in d.personIds) continue
            val t = d.localTime() ?: e.localTime() ?: LocalTime.of(8, 0)
            for (day in d.days()) {
                val at = LocalDateTime.of(day, t)
                if (at.isAfter(now)) { out += UpcomingDuty(o, e, d, at, day); break }
            }
        }
    }
    return out.sortedBy { it.at }.take(10)
}

@Composable
fun HomeScreen(nav: NavController) {
    val s = S
    val context = LocalContext.current
    val occasions by Repo.occasions.collectAsState()
    val profile by Prefs.profile.collectAsState()
    var showPaste by remember { mutableStateOf(false) }
    val update by Updates.available.collectAsState()
    var needsSetup by remember { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        needsSetup = !Notifications.canPost(context) || !ReminderScheduler.canExact(context)
    }

    LifecycleResumeEffect(Unit) {
        needsSetup = !Notifications.canPost(context) || !ReminderScheduler.canExact(context)
        onPauseOrDispose { }
    }

    LaunchedEffect(Unit) {
        // Ask once for notification permission on Android 13+.
        if (Build.VERSION.SDK_INT >= 33 && !Notifications.canPost(context) && !Prefs.setupGuideSeen) {
            Prefs.setupGuideSeen = true
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val upcoming = remember(occasions, profile) { upcomingFor(occasions, profile) }

    Scaffold(
        topBar = {
            MsTopBar(title = s.appName, subtitle = profile.name, actions = {
                IconButton(onClick = { showPaste = true }) { Icon(Icons.Default.Link, contentDescription = s.importFromLink) }
                IconButton(onClick = { nav.navigate(Routes.SETTINGS) }) { Icon(Icons.Default.Settings, contentDescription = s.settings) }
            })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate(Routes.NEW) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.newOccasion) },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            update?.let { rel ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text(s.updateAvailable(rel.versionName), Modifier.weight(1f))
                            TextButton(onClick = { Updates.prompt.value = rel }) { Text(s.updateNow) }
                        }
                    }
                }
            }
            if (needsSetup) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text(s.reminderSetupBanner, Modifier.weight(1f))
                            TextButton(onClick = { nav.navigate(Routes.SETTINGS) }) { Text(s.setupNow) }
                        }
                    }
                }
            }

            if (upcoming.isNotEmpty()) {
                item { SectionHeader(s.myUpcomingDuties) }
                items(upcoming, key = { it.occ.id + it.duty.id }) { u ->
                    DutyCard(
                        u.occ, u.event, u.duty, u.occ.personByPhone(profile.phone),
                        onClick = { nav.navigate(Routes.duty(u.occ.id, u.event.id, u.duty.id)) },
                        whenText = Fmt.date(u.day, s) + if (occasions.size > 1) " · " + u.occ.name else "",
                    )
                }
            }

            // Yatras have their own place on the home screen and open on the yatra plan.
            val yatras = occasions.filter { isYatra(it) }
            if (yatras.isNotEmpty()) {
                item { SectionHeader(s.yatrasTitle) }
                items(yatras, key = { "y-" + it.id }) { o ->
                    OccasionCard(o, profile.phone, yatra = true) { nav.navigate(Routes.yatra(o.id)) }
                }
            }
            if (occasions.isEmpty() || occasions.any { !isYatra(it) }) item { SectionHeader(s.myOccasions) }
            if (occasions.isEmpty()) {
                item {
                    Column {
                        EmptyState(s.noOccasions)
                        Text(s.noOccasionsHelp, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 8.dp))
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = { showPaste = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Link, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(s.importFromLink)
                        }
                    }
                }
            }
            items(occasions.filter { !isYatra(it) }, key = { it.id }) { o ->
                OccasionCard(o, profile.phone) { nav.navigate(Routes.occ(o.id)) }
            }
            // Until there is a plan of their own, people can look around in a sample one.
            if (occasions.none { !it.sample }) {
                val left = Samples.Kind.entries.filter { k -> occasions.none { it.id == k.id } }
                if (left.isNotEmpty()) item(key = "samples") { SampleCards(nav, left) }
            }
        }
    }

    if (showPaste) PasteLinkDialog(onDismiss = { showPaste = false })
}

@Composable
private fun OccasionCard(o: Occasion, myPhone: String, yatra: Boolean = false, onClick: () -> Unit) {
    val s = S
    val role = o.roleOf(myPhone)
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(o.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            val range = Fmt.occasionRange(o, s)
            if (range.isNotBlank()) Text(range, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.9f))
        }
        FlowRow(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (o.sample) Pill(s.sampleTag, color = MaterialTheme.colorScheme.tertiaryContainer, textColor = MaterialTheme.colorScheme.onTertiaryContainer)
            if (yatra) {
                Pill(s.yatraPlan, icon = Icons.Default.Train)
                if (o.guests.isNotEmpty()) Pill(s.yatris + " " + o.guests.sumOf { it.count })
            } else Pill(s.eventsCount(o.events.count { !it.general }))
            Pill(s.dutiesCount(o.workDuties().size))
            Pill(
                when (role) {
                    2 -> s.roleOrganizer
                    1 -> s.roleCollaborator
                    0 -> s.roleKaryakarta
                    else -> if (o.organizerPhone.isBlank()) s.roleOrganizer else s.peopleCount(o.people.size)
                },
                color = Accent.copy(alpha = 0.18f),
                textColor = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun PasteLinkDialog(onDismiss: () -> Unit) {
    val s = S
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.importFromLink) },
        text = {
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                placeholder = { Text(s.pasteLinkHint) },
                minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { AppEvents.incomingText.value = text; onDismiss() }, enabled = text.isNotBlank()) {
                Text(s.importButton)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}
