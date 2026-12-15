package com.utkarshkabra.mangalsarthi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utkarshkabra.mangalsarthi.data.PlanFile
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.planAddTo
import com.utkarshkabra.mangalsarthi.i18n.planMakeNew

/**
 * A plan file tapped outside the app: choose the plan it goes into (the one with the same name first, then yatras),
 * or make a new plan from it. [onPick] gets the plan's id, or [NEW_FROM_FILE].
 */
@Composable
fun PlanFileChooser(text: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val s = S
    val occasions by Repo.occasions.collectAsState()
    val fileName = remember(text) { PlanFile.nameIn(text).trim().lowercase() }
    val sorted = remember(occasions, fileName) {
        occasions.sortedWith(
            compareByDescending<com.utkarshkabra.mangalsarthi.data.Occasion> { fileName.isNotBlank() && it.name.trim().lowercase() == fileName }
                .thenByDescending { isYatra(it) },
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.planAddTo, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                sorted.forEach { o ->
                    ChoiceRow(
                        if (isYatra(o)) Icons.Default.Train else Icons.Default.Celebration,
                        o.name, Fmt.occasionRange(o, s),
                    ) { onPick(o.id) }
                }
                ChoiceRow(Icons.Default.Add, s.planMakeNew, "") { onPick(NEW_FROM_FILE) }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

@Composable
private fun ChoiceRow(icon: ImageVector, title: String, line: String, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (line.isNotBlank()) Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
