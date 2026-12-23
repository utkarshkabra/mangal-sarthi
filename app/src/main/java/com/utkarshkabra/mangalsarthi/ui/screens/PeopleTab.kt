package com.utkarshkabra.mangalsarthi.ui.screens

import com.utkarshkabra.mangalsarthi.BuildConfig
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.HindiNames
import com.utkarshkabra.mangalsarthi.data.Ids
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Role
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.allowContacts
import com.utkarshkabra.mangalsarthi.i18n.contactsPermissionHelp
import com.utkarshkabra.mangalsarthi.i18n.filterAll
import com.utkarshkabra.mangalsarthi.i18n.filterCollab
import com.utkarshkabra.mangalsarthi.i18n.filterNoDuty
import com.utkarshkabra.mangalsarthi.i18n.filterNoNumber
import com.utkarshkabra.mangalsarthi.i18n.noNumber
import com.utkarshkabra.mangalsarthi.i18n.numberFromContacts
import com.utkarshkabra.mangalsarthi.i18n.pdfDownload
import com.utkarshkabra.mangalsarthi.i18n.pdfPersonButton
import com.utkarshkabra.mangalsarthi.i18n.peopleAdded
import com.utkarshkabra.mangalsarthi.i18n.pickContacts
import com.utkarshkabra.mangalsarthi.i18n.pickOneInstead
import com.utkarshkabra.mangalsarthi.i18n.withoutNumber
import com.utkarshkabra.mangalsarthi.i18n.writeInHindi
import com.utkarshkabra.mangalsarthi.share.Messages
import com.utkarshkabra.mangalsarthi.share.PlanPdf
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.Routes
import com.utkarshkabra.mangalsarthi.ui.components.Avatar
import com.utkarshkabra.mangalsarthi.ui.components.ConfirmDelete
import com.utkarshkabra.mangalsarthi.ui.components.CountChip
import com.utkarshkabra.mangalsarthi.ui.components.EmptyState
import com.utkarshkabra.mangalsarthi.ui.components.PdfMaker
import com.utkarshkabra.mangalsarthi.ui.components.RoundAction
import com.utkarshkabra.mangalsarthi.ui.components.SearchPill
import com.utkarshkabra.mangalsarthi.ui.components.Tag
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen

const val PF_ALL = 0
const val PF_COLLAB = 1
const val PF_NO_NUMBER = 2
const val PF_NO_DUTY = 3

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeopleTab(
    nav: NavController, o: Occasion, canEdit: Boolean, filter: Int, setFilter: (Int) -> Unit,
    makePdf: PdfMaker = { _, _ -> }, openPdf: () -> Unit = {},
) {
    val s = S
    val context = LocalContext.current
    var editing by remember { mutableStateOf<Person?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var askContacts by remember { mutableStateOf(false) }
    var pickingMany by remember { mutableStateOf(false) }

    val pickOne = rememberSystemContactPicker { c ->
        editing = o.personByPhone(c.phone) ?: HindiNames.newPerson(c.name, c.phone)
    }
    // If contacts are not allowed, picking one at a time still works without the permission.
    val permissionLauncher = rememberContactsPermission { granted -> if (granted) pickingMany = true else pickOne() }

    val dutyCount: (Person) -> Int = { p -> o.allDuties().count { p.id in it.second.personIds } }
    val noNumberCount = o.people.count { it.phone.isBlank() }
    val collabCount = o.people.count { it.role >= Role.COLLABORATOR }
    val noDutyCount = o.people.count { dutyCount(it) == 0 }
    val people = o.people
        .filter {
            when (filter) {
                PF_COLLAB -> it.role >= Role.COLLABORATOR
                PF_NO_NUMBER -> it.phone.isBlank()
                PF_NO_DUTY -> dutyCount(it) == 0
                else -> true
            }
        }
        .filter { HindiNames.matches(it, query) }
        .sortedWith(compareByDescending<Person> { it.role }.thenBy { it.phone.isNotBlank() }.thenBy { it.name })

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (canEdit) item {
            // Wraps to a second line on narrow phones or with large text.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {
                        when {
                            hasContactsPermission(context) -> pickingMany = true
                            BuildConfig.BULK_CONTACTS -> askContacts = true
                            // Play version: no contacts permission, Android's own picker one at a time.
                            else -> pickOne()
                        }
                    },
                    label = { Text(s.addFromContacts) },
                    leadingIcon = { Icon(Icons.Default.Contacts, contentDescription = null) },
                )
                AssistChip(
                    onClick = { editing = Person(Ids.new(), "") },
                    label = { Text(s.addManually) },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                )
                AssistChip(
                    onClick = { nav.navigate(Routes.paste(o.id)) },
                    label = { Text(s.pasteList) },
                    leadingIcon = { Icon(Icons.Default.ContentPaste, contentDescription = null) },
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SearchPill(query, { query = it }, s.search + " · " + s.peopleCount(o.people.size), Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                RoundAction(Icons.Default.PictureAsPdf, s.pdfDownload, MaterialTheme.colorScheme.primary, size = 44.dp, onClick = openPdf)
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CountChip(s.filterAll, o.people.size, filter == PF_ALL) { setFilter(PF_ALL) }
                if (collabCount > 0) CountChip(s.filterCollab, collabCount, filter == PF_COLLAB) { setFilter(if (filter == PF_COLLAB) PF_ALL else PF_COLLAB) }
                if (noNumberCount > 0 || filter == PF_NO_NUMBER) CountChip(s.filterNoNumber, noNumberCount, filter == PF_NO_NUMBER) {
                    setFilter(if (filter == PF_NO_NUMBER) PF_ALL else PF_NO_NUMBER)
                }
                if (noDutyCount > 0) CountChip(s.filterNoDuty, noDutyCount, filter == PF_NO_DUTY) { setFilter(if (filter == PF_NO_DUTY) PF_ALL else PF_NO_DUTY) }
            }
        }
        if (people.isEmpty()) item { EmptyState(s.noPeople) }
        items(people, key = { it.id }) { p ->
            Card(
                Modifier.fillMaxWidth().clickable { editing = p },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (p.phone.isBlank()) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(p.name, p.id, 40.dp, muted = p.phone.isBlank())
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Row {
                            if (p.phone.isBlank()) Text(s.noNumber + " · ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            Text(
                                listOf(Phones.pretty(p.phone), s.dutiesOf(dutyCount(p))).filter { it.isNotBlank() }.joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    if (p.role >= Role.COLLABORATOR) {
                        Tag(if (p.role == Role.ORGANIZER) s.roleOrganizer else s.roleCollaborator)
                        Spacer(Modifier.width(8.dp))
                    }
                    if (p.phone.isNotBlank()) {
                        RoundAction(Icons.Default.Call, s.call, LeafGreen) { WhatsApp.call(context, p.phone) }
                    } else if (canEdit) {
                        RoundAction(Icons.Default.PersonSearch, s.numberFromContacts, MaterialTheme.colorScheme.error) { editing = p }
                    }
                }
            }
        }
    }

    editing?.let { p ->
        PersonDialog(o, p, canEdit, onDismiss = { editing = null }, onPdf = { editing = null; makePdf(PlanPdf.Kind.BY_PERSON, p.id) })
    }
    if (askContacts) {
        AlertDialog(
            onDismissRequest = { askContacts = false },
            icon = { Icon(Icons.Default.Contacts, contentDescription = null) },
            title = { Text(s.pickContacts) },
            text = { Text(s.contactsPermissionHelp) },
            confirmButton = {
                TextButton(onClick = { askContacts = false; permissionLauncher() }) { Text(s.allowContacts) }
            },
            dismissButton = { TextButton(onClick = { askContacts = false; pickOne() }) { Text(s.pickOneInstead) } },
        )
    }
    if (pickingMany) {
        ContactPickerDialog(o, onDismiss = { pickingMany = false }) { chosen ->
            Repo.upsertPeople(o.id, chosen.map { HindiNames.newPerson(it.name, it.phone) })
            Toast.makeText(context, s.peopleAdded(chosen.size), Toast.LENGTH_SHORT).show()
            pickingMany = false
        }
    }
}

@Composable
fun PersonDialog(o: Occasion, initial: Person, canEdit: Boolean, onDismiss: () -> Unit, onPdf: (() -> Unit)? = null) {
    val s = S
    val context = LocalContext.current
    val isNew = o.people.none { it.id == initial.id }
    var name by remember { mutableStateOf(initial.name) }
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var phone by remember { mutableStateOf(initial.phone) }
    var role by remember { mutableIntStateOf(initial.role) }
    var confirmDelete by remember { mutableStateOf(false) }
    var pickingNumber by remember { mutableStateOf(false) }
    val norm = Phones.normalize(phone)
    val duplicate = o.people.any { it.id != initial.id && norm.isNotBlank() && it.phone == norm }

    // Fill the number from a contact; the name typed in the plan stays as it is.
    val onContact: (PhoneContact) -> Unit = { c ->
        phone = c.phone
        if (name.isBlank()) name = HindiNames.fromEnglish(c.name) ?: c.name
        if (nameEn.isBlank() && HindiNames.hasLatin(c.name)) nameEn = c.name
    }
    val systemPicker = rememberSystemContactPicker(onContact)
    val openContacts: () -> Unit = { if (hasContactsPermission(context)) pickingNumber = true else systemPicker() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) s.add else initial.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.name) }, singleLine = true, enabled = canEdit)
                // A name typed in English: one tap writes it in Hindi and keeps the English beside it.
                val english = if (HindiNames.fromEnglish(name) != null) name else if (name.isBlank() && HindiNames.fromEnglish(nameEn) != null) nameEn else ""
                if (canEdit && english.isNotBlank()) {
                    TextButton(onClick = {
                        HindiNames.fromEnglish(english)?.let { hindi ->
                            if (nameEn.isBlank()) nameEn = english.trim()
                            name = hindi
                        }
                    }) {
                        Icon(Icons.Default.Translate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(s.writeInHindi)
                    }
                }
                OutlinedTextField(nameEn, { nameEn = it }, label = { Text(s.englishName + " " + s.optional) }, singleLine = true, enabled = canEdit)
                OutlinedTextField(
                    phone, { phone = it }, label = { Text(s.mobile) }, singleLine = true, enabled = canEdit,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = duplicate || (phone.isNotBlank() && !Phones.isValid(norm)),
                    supportingText = {
                        when {
                            duplicate -> Text(s.alreadyAdded)
                            phone.isNotBlank() && !Phones.isValid(norm) -> Text(s.invalidMobile)
                            canEdit && phone.isBlank() -> Text(s.numberFromContacts)
                        }
                    },
                    trailingIcon = {
                        if (canEdit) IconButton(onClick = openContacts) {
                            Icon(Icons.Default.Contacts, contentDescription = s.numberFromContacts, tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                )
                if (canEdit && role != Role.ORGANIZER) {
                    TextButton(onClick = { role = if (role == Role.COLLABORATOR) Role.KARYAKARTA else Role.COLLABORATOR }) {
                        Text(if (role == Role.COLLABORATOR) s.makeKaryakarta else s.makeCollaborator)
                    }
                }
                if (!isNew && initial.phone.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { WhatsApp.call(context, initial.phone) }, label = { Text(s.call) },
                            leadingIcon = { Icon(Icons.Default.Call, contentDescription = null) })
                        AssistChip(onClick = { WhatsApp.chat(context, initial.phone, Messages.personInvite(o, initial.name, s)) },
                            label = { Text(s.sendPlan) },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) })
                    }
                }
                // Their own duties as a PDF, ready to send to them.
                if (!isNew && onPdf != null && o.allDuties().any { initial.id in it.second.personIds }) {
                    AssistChip(onClick = onPdf, label = { Text(s.pdfPersonButton) },
                        leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) })
                }
                if (canEdit && !isNew && initial.role != Role.ORGANIZER) {
                    TextButton(onClick = { confirmDelete = true }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            if (canEdit) TextButton(
                enabled = name.isNotBlank() && !duplicate,
                onClick = {
                    // A name saved only in Hindi gets its English too, so it can be found by typing in English.
                    val en = nameEn.trim().ifBlank { HindiNames.toEnglish(name.trim()) }
                    Repo.upsertPeople(o.id, listOf(initial.copy(name = name.trim(), nameEn = en, phone = norm, role = role)))
                    onDismiss()
                },
            ) { Text(s.save) } else TextButton(onClick = onDismiss) { Text(s.ok) }
        },
        dismissButton = { if (canEdit) TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
    if (pickingNumber) {
        ContactPickerDialog(
            o,
            single = true,
            initialQuery = nameEn,
            ignorePhone = initial.phone,
            onDismiss = { pickingNumber = false },
        ) { chosen ->
            chosen.firstOrNull()?.let(onContact)
            pickingNumber = false
        }
    }
    if (confirmDelete) ConfirmDelete(initial.name, onConfirm = { Repo.deletePerson(o.id, initial.id); onDismiss() }, onDismiss = { confirmDelete = false })
}

/** Whether the whole contacts list can be read (GitHub version, after the user allowed it). */
fun hasContactsPermission(context: android.content.Context): Boolean =
    BuildConfig.BULK_CONTACTS &&
        context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
