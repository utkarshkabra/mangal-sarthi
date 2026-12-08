package com.utkarshkabra.mangalsarthi.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Phones
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.keepLabel
import com.utkarshkabra.mangalsarthi.i18n.removeN
import com.utkarshkabra.mangalsarthi.i18n.removedN
import com.utkarshkabra.mangalsarthi.i18n.roomLabel
import com.utkarshkabra.mangalsarthi.i18n.twiceCard
import com.utkarshkabra.mangalsarthi.i18n.twiceHelp
import com.utkarshkabra.mangalsarthi.i18n.twiceTimes
import com.utkarshkabra.mangalsarthi.i18n.twiceTitle
import com.utkarshkabra.mangalsarthi.ui.screens.Stepper

/** "N guests look added twice": opens [TwiceDialog]. */
@Composable
fun TwiceCard(extra: Int, onClick: () -> Unit) {
    Card(
        Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(10.dp))
            Text(S.twiceCard(extra), color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

/**
 * Guests with the same name, mobile and room, more than once. Each group starts at keeping half (rounded up):
 * a list saved twice comes back to how it was, and two real people listed under one name both stay.
 * The first ones in the list are kept; the later copies are removed.
 * With [skipLabel], a second button goes on without removing anyone (used before making room slips).
 */
@Composable
fun TwiceDialog(o: Occasion, onRemoved: () -> Unit, onCancel: () -> Unit, skipLabel: String? = null, onSkip: () -> Unit = onCancel) {
    val s = S
    val context = LocalContext.current
    val groups = remember { Stays.duplicateGroups(o) }
    val keep = remember { mutableStateMapOf<Int, Int>().apply { groups.forEachIndexed { i, g -> put(i, (g.size + 1) / 2) } } }
    val remove = groups.flatMapIndexed { i, g -> g.drop(keep[i] ?: g.size).map { it.id } }.toSet()
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(s.twiceTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.twiceHelp, style = MaterialTheme.typography.bodySmall)
                LazyColumn(Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(groups, key = { _, g -> g.first().id }) { i, g ->
                        val first = g.first()
                        val room = o.room(first.roomId)?.second
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(first.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOfNotNull(
                                        room?.let { s.roomLabel(it.name, Stays.isNumberLike(it.name)) },
                                        first.phone.takeIf { it.isNotBlank() }?.let { Phones.pretty(it) },
                                        s.twiceTimes(g.size),
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(s.keepLabel, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Stepper(keep[i] ?: g.size, 1, g.size) { keep[i] = it }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = remove.isNotEmpty(), onClick = {
                Stays.deleteGuests(o.id, remove)
                Toast.makeText(context, s.removedN(remove.size), Toast.LENGTH_SHORT).show()
                onRemoved()
            }) { Text(s.removeN(remove.size), fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            Row {
                if (skipLabel != null) TextButton(onClick = onSkip) { Text(skipLabel) }
                else TextButton(onClick = onCancel) { Text(s.cancel) }
            }
        },
    )
}
