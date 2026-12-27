package com.utkarshkabra.mangalsarthi.ui

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.utkarshkabra.mangalsarthi.AppEvents
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.PlanFile
import com.utkarshkabra.mangalsarthi.data.PlanOps
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.Langs
import com.utkarshkabra.mangalsarthi.i18n.LocalStrings
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.hindiNamesAdded
import com.utkarshkabra.mangalsarthi.i18n.importCut
import com.utkarshkabra.mangalsarthi.share.LiveLink
import com.utkarshkabra.mangalsarthi.share.PlanLink
import com.utkarshkabra.mangalsarthi.share.Updates
import com.utkarshkabra.mangalsarthi.ui.components.LiveJoinDialog
import com.utkarshkabra.mangalsarthi.ui.screens.AddEventScreen
import com.utkarshkabra.mangalsarthi.ui.screens.AddGuestScreen
import com.utkarshkabra.mangalsarthi.ui.screens.GuestsScreen
import com.utkarshkabra.mangalsarthi.ui.screens.ImportScreen
import com.utkarshkabra.mangalsarthi.ui.screens.RideEditScreen
import com.utkarshkabra.mangalsarthi.ui.screens.RideScreen
import com.utkarshkabra.mangalsarthi.ui.screens.YatraPackScreen
import com.utkarshkabra.mangalsarthi.ui.screens.PlanFileChooser
import com.utkarshkabra.mangalsarthi.ui.screens.YatraScreen
import com.utkarshkabra.mangalsarthi.ui.screens.ChartImportScreen
import com.utkarshkabra.mangalsarthi.ui.screens.CoachScreen
import com.utkarshkabra.mangalsarthi.ui.screens.KurtaScreen
import com.utkarshkabra.mangalsarthi.ui.screens.YatriScreen
import com.utkarshkabra.mangalsarthi.ui.screens.PlaceScreen
import com.utkarshkabra.mangalsarthi.ui.screens.RoomScreen
import com.utkarshkabra.mangalsarthi.ui.screens.CopyOccasionScreen
import com.utkarshkabra.mangalsarthi.ui.screens.CreateFromTemplateScreen
import com.utkarshkabra.mangalsarthi.ui.screens.DutyScreen
import com.utkarshkabra.mangalsarthi.ui.screens.EventScreen
import com.utkarshkabra.mangalsarthi.ui.screens.HomeScreen
import com.utkarshkabra.mangalsarthi.ui.screens.NewOccasionScreen
import com.utkarshkabra.mangalsarthi.ui.screens.OccasionScreen
import com.utkarshkabra.mangalsarthi.ui.screens.OccasionSettingsScreen
import com.utkarshkabra.mangalsarthi.ui.screens.OnboardingScreen
import com.utkarshkabra.mangalsarthi.ui.screens.PasteListScreen
import com.utkarshkabra.mangalsarthi.ui.screens.SettingsScreen
import com.utkarshkabra.mangalsarthi.ui.screens.GroupScreen
import com.utkarshkabra.mangalsarthi.ui.screens.GroupsScreen
import com.utkarshkabra.mangalsarthi.ui.screens.SendDetailsScreen
import com.utkarshkabra.mangalsarthi.ui.screens.SevaHubScreen
import com.utkarshkabra.mangalsarthi.ui.screens.SevaScreen
import com.utkarshkabra.mangalsarthi.ui.theme.MangalTheme
import com.utkarshkabra.mangalsarthi.ui.theme.Skin
import kotlinx.coroutines.delay

object Routes {
    const val HOME = "home"
    const val NEW = "new"
    const val COPY = "copy"
    const val SETTINGS = "settings"
    fun create(tpl: String) = "create/$tpl"
    fun occ(id: String) = "occ/$id"
    fun occSettings(id: String) = "occSettings/$id"
    fun event(occ: String, ev: String) = "event/$occ/$ev"
    fun addEvent(occ: String) = "addEvent/$occ"
    fun duty(occ: String, ev: String, duty: String) = "duty/$occ/$ev/$duty"
    fun paste(occ: String) = "paste/$occ"
    fun stay(occ: String, stay: String) = "stay/$occ/$stay"
    fun room(occ: String, stay: String, room: String) = "room/$occ/$stay/$room"
    /** [room] is "-" for guests who get a room later. */
    fun addGuest(occ: String, room: String) = "addGuest/$occ/$room"
    /** [mode] is "all" (search everyone) or "wait" (no room yet). */
    fun guests(occ: String, mode: String) = "guests/$occ/$mode"
    /** Add guests from a list; [stay] is the place it was opened from, or "-". */
    fun importList(occ: String, stay: String) = "importList/$occ/$stay"
    /** A train or bus ride (an event with stations). */
    fun ride(occ: String, ev: String) = "ride/$occ/$ev"
    /** Add ([ev] "-") or change a ride. */
    fun rideEdit(occ: String, ev: String) = "rideEdit/$occ/$ev"
    fun yatraPack(occ: String) = "yatraPack/$occ"
    /** The yatra's home: route, places, yatris, work by stage. */
    fun yatra(occ: String) = "yatra/$occ"
    /** Upload train charts (PDF, Excel) and the kurta list. */
    fun charts(occ: String) = "charts/$occ"
    /** One yatri: seats, room, kurta. */
    fun yatri(occ: String, guest: String) = "yatri/$occ/$guest"
    /** A ride's coach list. */
    fun coaches(occ: String, ev: String) = "coaches/$occ/$ev"
    fun kurta(occ: String) = "kurta/$occ"
    /** A yatra's सेवा पारी; [add] opens "new seva" straight away. */
    fun sevas(occ: String, add: Boolean = false) = "sevas/$occ/${if (add) 1 else 0}"
    /** One सेवा पारी, turn by turn. */
    fun seva(occ: String, ev: String) = "seva/$occ/$ev"
    /** Groups of yatris; one of them (or everyone one person referred, or some yatris) by its key. */
    fun groups(occ: String) = "groups/$occ"
    fun group(occ: String, key: String) = "group/$occ/" + android.net.Uri.encode(key)
    fun sendDetails(occ: String, key: String) = "details/$occ/" + android.net.Uri.encode(key)
}

@Composable
fun AppRoot() {
    val profile by Prefs.profile.collectAsState()
    val strings = Langs.of(profile.lang)
    MangalTheme(Skin.of(profile.skin)) {
        CompositionLocalProvider(LocalStrings provides strings) {
            if (!profile.onboarded) {
                OnboardingScreen()
            } else {
                MainNav()
            }
        }
    }
}

@Composable
private fun MainNav() {
    val nav = rememberNavController()
    val incoming by AppEvents.incomingText.collectAsState()
    val openDuty by AppEvents.openDuty.collectAsState()
    val openOccasion by AppEvents.openOccasion.collectAsState()
    val context = LocalContext.current
    var resumes by remember { mutableIntStateOf(0) }

    // A plan copied from WhatsApp: offer to open it as soon as the app comes to the front.
    LifecycleResumeEffect(Unit) {
        resumes++
        onPauseOrDispose { }
    }
    LaunchedEffect(resumes) {
        delay(600) // Android only lets the app read the clipboard once its window has focus
        if (AppEvents.incomingText.value != null) return@LaunchedEffect
        val text = Clip.newPlanText(context) ?: return@LaunchedEffect
        // A live invite link: offer to join unless this phone already follows that plan with the same or more rights.
        LiveLink.find(text)?.let { link ->
            val mine = Live.role(link.occId)
            if (mine == null || (mine == Live.VIEW && link.role == Live.EDIT)) AppEvents.incomingText.value = text
            return@LaunchedEffect
        }
        val plan = PlanLink.findIn(text) ?: return@LaunchedEffect
        val local = Repo.get(plan.id)
        if (local == null || PlanOps.merge(local, plan) != local) AppEvents.incomingText.value = text
    }

    // Live plans: reconnect whenever the app comes back (after a phone restart or a lost connection).
    LaunchedEffect(resumes) { Live.ensureStarted() }

    // Every time the app comes to the front, see whether a newer version is out (at most every 30 minutes).
    val updatePrompt by Updates.prompt.collectAsState()
    LaunchedEffect(resumes) { Updates.checkOnOpen() }

    // Names saved only in English get a Hindi one, once for each occasion this phone can edit.
    val strings = S
    LaunchedEffect(resumes) {
        val n = runCatching { Repo.addHindiNames(Prefs.profile.value.phone) }.getOrDefault(0)
        if (n > 0) Toast.makeText(context, strings.hindiNamesAdded(n), Toast.LENGTH_LONG).show()
    }

    LaunchedEffect(openOccasion) {
        openOccasion?.let {
            nav.navigate(Routes.occ(it)) { launchSingleTop = true }
            AppEvents.openOccasion.value = null
        }
    }

    LaunchedEffect(openDuty) {
        openDuty?.let {
            nav.navigate(Routes.duty(it.occ, it.event, it.duty))
            AppEvents.openDuty.value = null
        }
    }

    val liveInvite = remember(incoming) { LiveLink.find(incoming) }
    val planFileText = remember(incoming) { incoming?.takeIf { PlanFile.isPlanText(it) } }
    if (planFileText != null) {
        // A ready plan file (.msplan): ask which plan it goes into, then show what it will add.
        PlanFileChooser(
            planFileText,
            onPick = { target ->
                PlanFile.pending.value = planFileText
                AppEvents.incomingText.value = null
                nav.navigate(Routes.yatraPack(target))
            },
            onDismiss = { AppEvents.incomingText.value = null },
        )
    } else if (incoming != null && liveInvite != null) {
        LiveJoinDialog(
            liveInvite,
            onOpen = { occId ->
                AppEvents.incomingText.value = null
                nav.navigate(Routes.occ(occId)) { launchSingleTop = true }
            },
            onDismiss = { AppEvents.incomingText.value = null },
        )
    } else if (incoming != null) {
        ImportDialog(
            text = incoming,
            onOpen = { occId ->
                AppEvents.incomingText.value = null
                nav.navigate(Routes.occ(occId)) { launchSingleTop = true }
            },
            onDismiss = { AppEvents.incomingText.value = null },
        )
    }

    updatePrompt?.let { rel -> UpdateDialog(rel) { Updates.snooze(rel) } }

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) { HomeScreen(nav) }
        composable(Routes.NEW) { NewOccasionScreen(nav) }
        composable(Routes.COPY) { CopyOccasionScreen(nav) }
        composable(Routes.SETTINGS) { SettingsScreen(nav) }
        composable("create/{tpl}") { CreateFromTemplateScreen(nav, it.arguments?.getString("tpl") ?: "blank") }
        composable("occ/{id}") { OccasionScreen(nav, it.arguments?.getString("id") ?: "") }
        composable("occSettings/{id}") { OccasionSettingsScreen(nav, it.arguments?.getString("id") ?: "") }
        composable("event/{occ}/{ev}") {
            EventScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("ev") ?: "")
        }
        composable("addEvent/{occ}") { AddEventScreen(nav, it.arguments?.getString("occ") ?: "") }
        composable("duty/{occ}/{ev}/{duty}") {
            DutyScreen(
                nav,
                it.arguments?.getString("occ") ?: "",
                it.arguments?.getString("ev") ?: "",
                it.arguments?.getString("duty") ?: "",
            )
        }
        composable("paste/{occ}") { PasteListScreen(nav, it.arguments?.getString("occ") ?: "") }
        composable("stay/{occ}/{stay}") { PlaceScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("stay") ?: "") }
        composable("room/{occ}/{stay}/{room}") {
            RoomScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("stay") ?: "", it.arguments?.getString("room") ?: "")
        }
        composable("addGuest/{occ}/{room}") { AddGuestScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("room") ?: "-") }
        composable("guests/{occ}/{mode}") { GuestsScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("mode") ?: "all") }
        composable("importList/{occ}/{stay}") { ImportScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("stay") ?: "-") }
        composable("ride/{occ}/{ev}") { RideScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("ev") ?: "") }
        composable("rideEdit/{occ}/{ev}") { RideEditScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("ev") ?: "-") }
        composable("yatraPack/{occ}") { YatraPackScreen(nav, it.arguments?.getString("occ") ?: "") }
        composable("yatra/{occ}") { YatraScreen(nav, it.arguments?.getString("occ") ?: "") }
        composable("charts/{occ}") { ChartImportScreen(nav, it.arguments?.getString("occ") ?: "") }
        composable("yatri/{occ}/{guest}") { YatriScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("guest") ?: "") }
        composable("coaches/{occ}/{ev}") { CoachScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("ev") ?: "") }
        composable("kurta/{occ}") { KurtaScreen(nav, it.arguments?.getString("occ") ?: "") }
        composable("groups/{occ}") { GroupsScreen(nav, it.arguments?.getString("occ") ?: "") }
        composable("group/{occ}/{key}") { GroupScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("key") ?: "") }
        composable("details/{occ}/{key}") { SendDetailsScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("key") ?: "") }
        composable("sevas/{occ}/{add}") { SevaHubScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("add") == "1") }
        composable("seva/{occ}/{ev}") { SevaScreen(nav, it.arguments?.getString("occ") ?: "", it.arguments?.getString("ev") ?: "") }
    }
}

/** Shown when a plan link arrives from WhatsApp, the browser or a share. */
@Composable
fun ImportDialog(text: String?, onOpen: (String) -> Unit, onDismiss: () -> Unit) {
    val s = S
    val profile by Prefs.profile.collectAsState()
    val plan: Occasion? = remember(text) { PlanLink.findIn(text) }
    var result by remember(text) { mutableStateOf<PlanLink.ImportResult?>(null) }

    LaunchedEffect(plan) {
        if (plan != null && result == null) result = PlanLink.save(plan)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (plan == null) s.importTitle else plan.name, fontWeight = FontWeight.SemiBold) },
        text = {
            if (plan == null) {
                Text(if (PlanLink.looksLikePlan(text)) s.importCut else s.importInvalid)
            } else {
                val me = plan.personByPhone(profile.phone)
                val myCount = if (me == null) 0 else plan.allDuties().count { me.id in it.second.personIds }
                Column {
                    Text(
                        when (result) {
                            PlanLink.ImportResult.NEW -> s.importNew
                            PlanLink.ImportResult.UPDATED -> s.importUpdated
                            PlanLink.ImportResult.SAME_OR_OLDER -> s.importSame
                            null -> ""
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(s.importSummary(plan.events.size, plan.allDuties().size))
                    if (plan.organizerName.isNotBlank()) Text(s.organiser(plan.organizerName))
                    Text(s.planVersion(plan.version))
                    Spacer(Modifier.height(8.dp))
                    if (me == null && plan.organizerPhone.isNotBlank() && plan.organizerPhone != profile.phone) {
                        Text(s.notInPlan, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text(s.yourDutiesInPlan(myCount), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            if (plan != null) TextButton(onClick = { onOpen(plan.id) }) { Text(s.open) }
            else TextButton(onClick = onDismiss) { Text(s.ok) }
        },
        dismissButton = { if (plan != null) TextButton(onClick = onDismiss) { Text(s.close) } },
    )
}

/** Reads the clipboard only when it changed since the last look, so Android's "pasted" notice shows rarely. */
private object Clip {
    private var lastStamp = -1L

    fun newPlanText(context: Context): String? = try {
        val cm = context.getSystemService(ClipboardManager::class.java)
        val desc = cm?.primaryClipDescription
        if (cm == null || desc == null || !desc.hasMimeType("text/*") || desc.timestamp == lastStamp) {
            null
        } else {
            lastStamp = desc.timestamp
            val text = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
            text?.takeIf { PlanLink.looksLikePlan(it) || LiveLink.looksLikeLink(it) }
        }
    } catch (_: Exception) {
        null
    }
}
