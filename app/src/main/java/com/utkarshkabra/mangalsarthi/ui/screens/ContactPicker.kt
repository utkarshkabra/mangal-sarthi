package com.utkarshkabra.mangalsarthi.ui.screens

import android.Manifest
import com.utkarshkabra.mangalsarthi.BuildConfig
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.addSelected
import com.utkarshkabra.mangalsarthi.i18n.loadingContacts
import com.utkarshkabra.mangalsarthi.i18n.noContactsFound
import com.utkarshkabra.mangalsarthi.i18n.pickContacts
import com.utkarshkabra.mangalsarthi.ui.components.MsTopBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One mobile number from the phone's contacts. A contact with two mobiles shows twice. */
data class PhoneContact(val name: String, val phone: String)

object PhoneContacts {
    /** Reads every contact with a valid Indian mobile number. Needs READ_CONTACTS. Stays on the phone. */
    fun load(context: Context): List<PhoneContact> {
        val out = LinkedHashMap<String, PhoneContact>()
        try {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                ),
                null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " COLLATE NOCASE ASC",
            )?.use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(0)?.trim().orEmpty()
                    val phone = Phones.normalize(c.getString(1).orEmpty())
                    if (name.isNotBlank() && Phones.isValid(phone) && phone !in out) out[phone] = PhoneContact(name, phone)
                }
            }
        } catch (_: Exception) {
            // Permission removed meanwhile, or a contacts app problem: show what we have.
        }
        return out.values.toList()
    }
}

/**
 * Android's own contact picker: needs no permission, picks one number.
 * Returns the function that opens it.
 */
@Composable
fun rememberSystemContactPicker(onPicked: (PhoneContact) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val uri = res.data?.data
        if (res.resultCode != Activity.RESULT_OK || uri == null) return@rememberLauncherForActivityResult
        try {
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                null, null, null,
            )?.use { c ->
                if (c.moveToFirst()) {
                    onPicked(PhoneContact(c.getString(0)?.trim().orEmpty(), Phones.normalize(c.getString(1).orEmpty())))
                }
            }
        } catch (_: Exception) {
        }
    }
    return { launcher.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) }
}

/**
 * Asks for READ_CONTACTS. Returns the function that shows Android's permission prompt.
 * The Play version has no contacts permission: it answers "no" straight away, so callers fall back
 * to Android's own picker (one contact at a time).
 */
@Composable
fun rememberContactsPermission(onResult: (Boolean) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), onResult)
    return { if (BuildConfig.BULK_CONTACTS) launcher.launch(Manifest.permission.READ_CONTACTS) else onResult(false) }
}

/**
 * Full-screen list of the phone's contacts with search.
 * Many mode: tick boxes and an "Add" button; people already in the plan show ticked and greyed out.
 * Single mode: tapping a contact picks it straight away (to fill in one person's number).
 */
@Composable
fun ContactPickerDialog(
    o: Occasion,
    single: Boolean = false,
    initialQuery: String = "",
    /** In single mode, this person's own current number is not shown as "already in the list". */
    ignorePhone: String = "",
    /** Numbers to show as already added (default: the People list). */
    already: Set<String>? = null,
    onDismiss: () -> Unit,
    onAdd: (List<PhoneContact>) -> Unit,
) {
    val s = S
    val context = LocalContext.current
    val contacts by produceState<List<PhoneContact>?>(null) {
        value = withContext(Dispatchers.IO) { PhoneContacts.load(context) }
    }
    val inPlan = remember(o.people, already) { already ?: o.people.map { it.phone }.filter { it.isNotBlank() && it != ignorePhone }.toSet() }
    val chosen = remember { mutableStateListOf<String>() }
    var query by remember { mutableStateOf(initialQuery) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(Modifier.fillMaxSize()) {
            Scaffold(
                topBar = { MsTopBar(s.pickContacts, subtitle = o.name, onBack = onDismiss) },
                bottomBar = {
                    if (!single) Surface(tonalElevation = 3.dp) {
                        Button(
                            onClick = {
                                val all = contacts.orEmpty().associateBy { it.phone }
                                onAdd(chosen.mapNotNull { all[it] })
                            },
                            enabled = chosen.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().padding(12.dp).height(50.dp),
                        ) {
                            Text(s.addSelected(chosen.size), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                },
            ) { pad ->
                Column(Modifier.fillMaxSize().padding(pad).imePadding()) {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        placeholder = { Text(s.search) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                    val list = contacts
                    when {
                        list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Text(s.loadingContacts, Modifier.padding(top = 12.dp))
                            }
                        }
                        list.isEmpty() -> Text(s.noContactsFound, Modifier.padding(24.dp))
                        else -> {
                            val q = query.trim()
                            val digits = q.filter { it.isDigit() }
                            val shown = if (q.isBlank()) list else list.filter {
                                it.name.contains(q, ignoreCase = true) || (digits.length >= 3 && it.phone.contains(digits))
                            }
                            LazyColumn(
                                Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 16.dp),
                            ) {
                                items(shown, key = { it.phone }) { c ->
                                    val already = c.phone in inPlan
                                    val ticked = already || c.phone in chosen
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .clickable(enabled = !already) {
                                                when {
                                                    single -> onAdd(listOf(c))
                                                    c.phone in chosen -> chosen.remove(c.phone)
                                                    else -> chosen.add(c.phone)
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        if (!single) Checkbox(checked = ticked, onCheckedChange = null, enabled = !already)
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                c.name,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (ticked && !already) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (already) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                Phones.pretty(c.phone) + if (already) " · " + s.alreadyAdded else "",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
