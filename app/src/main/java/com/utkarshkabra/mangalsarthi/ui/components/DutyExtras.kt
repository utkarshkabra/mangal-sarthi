package com.utkarshkabra.mangalsarthi.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utkarshkabra.mangalsarthi.data.Duty
import com.utkarshkabra.mangalsarthi.data.Event
import com.utkarshkabra.mangalsarthi.data.Journey
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.Strings
import com.utkarshkabra.mangalsarthi.i18n.arrives
import com.utkarshkabra.mangalsarthi.i18n.departs
import com.utkarshkabra.mangalsarthi.i18n.haltMin
import com.utkarshkabra.mangalsarthi.i18n.statusCheck
import com.utkarshkabra.mangalsarthi.i18n.statusLabel
import com.utkarshkabra.mangalsarthi.i18n.statusOk
import com.utkarshkabra.mangalsarthi.i18n.statusTodo

private val DoneBg = Color(0xFFE2F2E3)
private val DoneFg = Color(0xFF1B5E20)
private val CheckBg = Color(0xFFE4ECFB)
private val CheckFg = Color(0xFF1D4F9C)

fun statusText(s: Strings, status: String): String = when (status) {
    Duty.DONE -> s.statusOk
    Duty.CHECK -> s.statusCheck
    else -> s.statusTodo
}

/** A small "हो गया" or "देखना है" tag; nothing for a duty still to do. */
@Composable
fun StatusPill(d: Duty) {
    when (d.status) {
        Duty.DONE -> Tag(S.statusOk, DoneBg, DoneFg)
        Duty.CHECK -> Tag(S.statusCheck, CheckBg, CheckFg)
    }
}

/**
 * On a duty's page: its status (organisers can change it), and for a food stop on a train or bus,
 * the station's times with a way to open the whole ride.
 */
@Composable
fun DutyTripBlock(o: Occasion, e: Event, d: Duty, canEdit: Boolean, openRide: (String) -> Unit) {
    val s = S
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val j = e.journey
        val st = j?.stops?.firstOrNull { it.id == d.stopId }
        if (j != null && st != null) {
            Card(
                Modifier.fillMaxWidth().clickable { openRide(e.id) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (j.mode == Journey.BUS) Icons.Default.DirectionsBus else Icons.Default.Train, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.name, fontWeight = FontWeight.SemiBold)
                        val times = listOfNotNull(
                            com.utkarshkabra.mangalsarthi.data.Dates.parseTime(st.arrive)?.let { s.arrives + " " + Fmt.time(it, s) },
                            com.utkarshkabra.mangalsarthi.data.Dates.parseTime(st.depart)?.let { s.departs + " " + Fmt.time(it, s) },
                            st.halt()?.let { s.haltMin(it) },
                        ).joinToString(" · ")
                        if (times.isNotBlank()) Text(times, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
        if (canEdit || d.status.isNotBlank()) {
            Text(s.statusLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("" to s.statusTodo, Duty.DONE to s.statusOk, Duty.CHECK to s.statusCheck).forEach { (code, label) ->
                    val (bg, fg) = when (code) {
                        Duty.DONE -> DoneBg to DoneFg
                        Duty.CHECK -> CheckBg to CheckFg
                        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                    }
                    FilterChip(
                        selected = d.status == code,
                        enabled = canEdit,
                        onClick = { if (d.status != code) Repo.upsertDuty(o.id, e.id, d.copy(status = code)) },
                        label = { Text(label, fontWeight = if (d.status == code) FontWeight.Bold else FontWeight.Normal) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = bg, selectedLabelColor = fg),
                    )
                }
            }
        }
    }
}
