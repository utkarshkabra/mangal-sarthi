package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.TextButton
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.BuildConfig
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.Langs
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.privacyPolicy
import com.utkarshkabra.mangalsarthi.i18n.appColour
import com.utkarshkabra.mangalsarthi.i18n.quietNight
import com.utkarshkabra.mangalsarthi.i18n.quietNightHelp
import com.utkarshkabra.mangalsarthi.reminders.Notifications
import com.utkarshkabra.mangalsarthi.reminders.ReminderScheduler
import com.utkarshkabra.mangalsarthi.share.PlanLink
import com.utkarshkabra.mangalsarthi.share.Updates
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.CareSection
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import com.utkarshkabra.mangalsarthi.ui.components.SaveBar
import com.utkarshkabra.mangalsarthi.ui.components.SectionHeader
import com.utkarshkabra.mangalsarthi.ui.components.SkinPicker
import com.utkarshkabra.mangalsarthi.ui.components.rememberLeaveGuard
import com.utkarshkabra.mangalsarthi.ui.components.rememberOccasion
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(nav: NavController) {
    val s = S
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by Prefs.profile.collectAsState()
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var phone by rememberSaveable { mutableStateOf(profile.phone) }
    var notifOk by remember { mutableStateOf(Notifications.canPost(context)) }
    var exactOk by remember { mutableStateOf(ReminderScheduler.canExact(context)) }
    var updateText by remember { mutableStateOf<String?>(null) }

    LifecycleResumeEffect(Unit) {
        notifOk = Notifications.canPost(context)
        exactOk = ReminderScheduler.canExact(context)
        onPauseOrDispose { }
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notifOk = Notifications.canPost(context)
        if (!notifOk) openAppSettings(context)
    }

    Scaffold(topBar = { MsTopBar(s.settingsTitle, onBack = { nav.popBackStack() }) }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionHeader(s.language)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Langs.choices.forEach { (code, label) ->
                    FilterChip(selected = profile.lang == code, onClick = {
                        Prefs.save(profile.copy(lang = code))
                        Notifications.createChannel(context)
                    }, label = { Text(label) })
                }
            }

            SectionHeader(s.appColour)
            SkinPicker()

            SectionHeader(s.profile)
            OutlinedTextField(name, { name = it }, label = { Text(s.yourName) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            val norm = Phones.normalize(phone)
            OutlinedTextField(
                phone, { phone = it }, label = { Text(s.yourMobile) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = !Phones.isValid(norm),
                supportingText = { Text(if (!Phones.isValid(norm)) s.invalidMobile else s.mobileHelp) },
            )
            if (name.trim() != profile.name || norm != profile.phone) {
                Button(
                    onClick = {
                        Prefs.save(profile.copy(name = name.trim(), phone = norm))
                        ReminderScheduler.rescheduleAll(context)
                    },
                    enabled = name.isNotBlank() && Phones.isValid(norm),
                ) { Text(s.save) }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.remindAllDuties, style = MaterialTheme.typography.bodyLarge)
                    Text(s.remindAllHelp, style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = profile.remindAll, onCheckedChange = {
                    Prefs.save(profile.copy(remindAll = it))
                    ReminderScheduler.rescheduleAll(context)
                })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.quietNight, style = MaterialTheme.typography.bodyLarge)
                    Text(s.quietNightHelp, style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = profile.quietNight, onCheckedChange = {
                    Prefs.save(profile.copy(quietNight = it))
                    ReminderScheduler.rescheduleAll(context)
                })
            }

            SectionHeader(s.reminderSetup)
            Text(s.reminderSetupHelp, style = MaterialTheme.typography.bodyMedium)
            SetupStep("1", s.allowNotifications, notifOk) {
                if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else openAppSettings(context)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SetupStep("2", s.allowExactAlarms, exactOk) {
                    try {
                        context.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    } catch (_: Exception) { openAppSettings(context) }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("3. " + s.batteryTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(s.batteryHelp, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (_: Exception) { openAppSettings(context) }
                        }) { Text(s.openBatterySettings) }
                        OutlinedButton(onClick = { openAppSettings(context) }) { Text(s.openAppSettings) }
                    }
                }
            }
            Button(onClick = {
                ReminderScheduler.scheduleTest(context)
                Toast.makeText(context, s.testReminderSet, Toast.LENGTH_LONG).show()
            }, modifier = Modifier.fillMaxWidth()) { Text("4. " + s.testReminder) }

            SectionHeader(s.about)
            Text(s.appName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(s.developedBy)
            Text(s.version(BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodySmall)
            Text(s.privacyNote, style = MaterialTheme.typography.bodySmall)
            // Google Play asks that the privacy policy can be opened from inside the app too.
            TextButton(onClick = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                } catch (_: Exception) { }
            }, contentPadding = PaddingValues(0.dp)) { Text(s.privacyPolicy) }
            // The Play version gets its updates from the Play Store, so it has no update button.
            if (BuildConfig.SELF_UPDATE) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = {
                    scope.launch {
                        val rel = Updates.newerThanInstalled()
                        if (rel == null) updateText = s.upToDate
                        else {
                            updateText = s.updateAvailable(rel.versionName)
                            Updates.available.value = rel
                            Updates.prompt.value = rel
                        }
                    }
                }) { Text(s.checkUpdates) }
                updateText?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SetupStep(num: String, label: String, ok: Boolean, onFix: () -> Unit) {
    val s = S
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("$num. $label", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (ok) Text(s.allowed, color = LeafGreen, fontWeight = FontWeight.SemiBold)
            else Button(onClick = onFix) { Text(s.setupNow) }
        }
    }
}

private const val PRIVACY_URL = "https://utkarshkabra.github.io/mangal-sarthi/privacy.html"

private fun openAppSettings(context: android.content.Context) {
    try {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    } catch (_: Exception) { }
}

@Composable
fun OccasionSettingsScreen(nav: NavController, occId: String) {
    val s = S
    val o = rememberOccasion(occId) ?: return
    var name by rememberSaveable { mutableStateOf(o.name) }
    var host by rememberSaveable { mutableStateOf(o.host) }
    var families by rememberSaveable { mutableStateOf(o.families.joinToString("\n")) }
    var first by rememberSaveable { mutableStateOf(o.remindFirstMin.toString()) }
    var second by rememberSaveable { mutableStateOf(o.remindSecondMin.toString()) }
    val changed = name != o.name || host != o.host || families != o.families.joinToString("\n") ||
        first != o.remindFirstMin.toString() || second != o.remindSecondMin.toString()

    fun save() {
        val oldFamilies = o.families
        val newFamilies = families.lines().map { it.trim() }.filter { it.isNotBlank() }
        Repo.update(o.id) { cur ->
            // Renaming a family side updates the duties tagged with it.
            val rename = oldFamilies.zip(newFamilies).filter { (a, b) -> a != b }.toMap()
            cur.copy(
                name = name.trim(),
                host = host.trim(),
                families = newFamilies,
                remindFirstMin = first.toIntOrNull() ?: 120,
                remindSecondMin = second.toIntOrNull() ?: 60,
                events = if (rename.isEmpty()) cur.events else cur.events.map { e ->
                    e.copy(duties = e.duties.map { d -> rename[d.family]?.let { d.copy(family = it, updatedAt = System.currentTimeMillis()) } ?: d })
                },
            )
        }
        nav.popBackStack()
    }
    val back = rememberLeaveGuard(changed, name.isNotBlank(), onSave = { save() }) { nav.popBackStack() }

    Scaffold(
        topBar = { MsTopBar(s.settings, subtitle = o.name, onBack = back) },
        bottomBar = { SaveBar(s.save, enabled = changed && name.isNotBlank(), onSave = { save() }) },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(name, { name = it }, label = { Text(s.occasionName) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(host, { host = it }, label = { Text(s.hostFamily + " " + s.optional) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            SectionHeader(s.familySides)
            OutlinedTextField(
                families, { families = it }, label = { Text(s.familySides) },
                supportingText = { Text(s.familySidesHelp) }, minLines = 2, modifier = Modifier.fillMaxWidth(),
            )
            SectionHeader(s.reminderTimes)
            OutlinedTextField(
                first, { first = it.filter { c -> c.isDigit() }.take(4) }, label = { Text(s.firstReminder) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                second, { second = it.filter { c -> c.isDigit() }.take(4) }, label = { Text(s.secondReminder) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            // Restore an earlier plan, hand over, end, or leave. Nobody can wipe the plan off other phones.
            CareSection(nav, o)
            Spacer(Modifier.height(16.dp))
        }
    }
}
