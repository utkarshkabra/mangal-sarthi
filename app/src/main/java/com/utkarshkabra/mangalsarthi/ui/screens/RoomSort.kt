package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Room
import com.utkarshkabra.mangalsarthi.data.Stays
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.sortBiggest
import com.utkarshkabra.mangalsarthi.i18n.sortFloor
import com.utkarshkabra.mangalsarthi.i18n.sortFullest
import com.utkarshkabra.mangalsarthi.i18n.sortNumber
import com.utkarshkabra.mangalsarthi.i18n.sortSpace

/** Ways to order rooms on the ठहरना screens. The saved room order itself is always by number. */
enum class RoomSort { NUMBER, SPACE, FULLEST, BIGGEST, FLOOR }

object RoomSorting {
    /** The order picked on this phone. Shared by the overview and every place, kept while the app is open. */
    var mode by mutableStateOf(RoomSort.NUMBER)

    /** True when rooms should still be shown under their floor headings. */
    fun groupByFloor(mode: RoomSort): Boolean = mode == RoomSort.NUMBER || mode == RoomSort.FLOOR

    fun sorted(o: Occasion, rooms: List<Room>, mode: RoomSort = this.mode): List<Room> {
        val byNumber = Stays.roomOrder
        fun people(r: Room) = o.headcount(r.id)
        return when (mode) {
            RoomSort.NUMBER -> rooms.sortedWith(byNumber)
            // Most empty beds first: the rooms to fill next.
            RoomSort.SPACE -> rooms.sortedWith(compareByDescending<Room> { it.capacity - people(it) }.then(byNumber))
            // Fullest first (over-full at the very top), then by how many are staying.
            RoomSort.FULLEST -> rooms.sortedWith(
                compareByDescending<Room> { if (it.capacity > 0) people(it).toDouble() / it.capacity else 0.0 }
                    .thenByDescending { people(it) }
                    .then(byNumber),
            )
            RoomSort.BIGGEST -> rooms.sortedWith(compareByDescending<Room> { it.capacity }.then(byNumber))
            // Floors in number order; rooms with no floor go last.
            RoomSort.FLOOR -> rooms.sortedWith(
                Comparator<Room> { a, b ->
                    val fa = a.floor.trim()
                    val fb = b.floor.trim()
                    when {
                        fa.isEmpty() && fb.isEmpty() -> 0
                        fa.isEmpty() -> 1
                        fb.isEmpty() -> -1
                        else -> Stays.naturalCompare(fa, fb)
                    }
                }.then(byNumber),
            )
        }
    }
}

/** "क्रम: नंबर से · ज़्यादा जगह · भरे पहले · बड़े पहले · मंज़िल से" as one sideways-scrolling row of chips. */
@Composable
fun RoomSortRow(rooms: List<Room>, modifier: Modifier = Modifier) {
    val s = S
    val hasFloors = rooms.any { it.floor.isNotBlank() }
    val options = buildList {
        add(RoomSort.NUMBER to s.sortNumber)
        add(RoomSort.SPACE to s.sortSpace)
        add(RoomSort.FULLEST to s.sortFullest)
        if (rooms.map { it.capacity }.distinct().size > 1) add(RoomSort.BIGGEST to s.sortBiggest)
        if (hasFloors) add(RoomSort.FLOOR to s.sortFloor)
    }
    if (RoomSorting.mode == RoomSort.FLOOR && !hasFloors) RoomSorting.mode = RoomSort.NUMBER
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.AutoMirrored.Filled.Sort,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        options.forEach { (mode, label) ->
            FilterChip(
                selected = RoomSorting.mode == mode,
                onClick = { RoomSorting.mode = mode },
                label = { Text(label, fontWeight = FontWeight.Medium) },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}
