package com.utkarshkabra.mangalsarthi.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Stay
import com.utkarshkabra.mangalsarthi.i18n.*
import com.utkarshkabra.mangalsarthi.share.StayList

/**
 * Before making ठहरने की सूची: which city, in what order, hotel by hotel or one list, and tick boxes.
 * With [hotel], the list is for that place only. [onMake] gets the choice as the PDF maker takes it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StayListDialog(o: Occasion, hotel: Stay? = null, onDismiss: () -> Unit, onMake: (String) -> Unit) {
    val s = S
    val cities = remember(o) { StayList.cities(o) }
    val sorts = remember(o) { StayList.sortsFor(o) }
    var choice by remember { mutableStateOf(StayList.Choice(hotel = hotel?.id.orEmpty(), abc = s.code == "en")) }
    // One list for the city means something only where a city has more than one hotel.
    val manyHotels = hotel == null && cities.any { c -> c.size > 1 && (choice.stopOf.isBlank() || c.any { it.id == choice.stopOf }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.stayListPdf + (hotel?.let { " · " + it.name } ?: "")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (hotel == null && cities.size > 1) {
                    Head(s.stayListWhich)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(choice.stopOf.isBlank(), { choice = choice.copy(stopOf = "") }, { Text(s.stayListAllCities) })
                        cities.forEach { c ->
                            FilterChip(c.any { it.id == choice.stopOf }, { choice = choice.copy(stopOf = c.first().id) }, { Text(StayList.cityTitle(s, c)) })
                        }
                    }
                }
                Head(s.stayListOrder)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    sorts.forEach { sort -> FilterChip(choice.sort == sort, { choice = choice.copy(sort = sort) }, { Text(s.stayListSort(sort)) }) }
                }
                if (choice.sort in StayList.nameSorts) {
                    Head(s.stayListLetters)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (abc in listOf(false, true)) FilterChip(choice.abc == abc, { choice = choice.copy(abc = abc) }, { Text(s.stayListAlphabet(abc)) })
                    }
                }
                if (manyHotels) {
                    Head(s.stayListLayout)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(!choice.flat, { choice = choice.copy(flat = false) }, { Text(s.stayListByHotel) })
                        FilterChip(choice.flat, { choice = choice.copy(flat = true) }, { Text(s.stayListFlat) })
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clickable { choice = choice.copy(tick = !choice.tick) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(choice.tick, { choice = choice.copy(tick = it) })
                    Text(s.stayListTick, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onMake(choice.copy(flat = choice.flat && manyHotels).encode()) }) { Text(s.stayListMake, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

@Composable
private fun Head(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
}
