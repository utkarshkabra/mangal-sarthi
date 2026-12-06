package com.utkarshkabra.mangalsarthi.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.dontSave
import com.utkarshkabra.mangalsarthi.i18n.unsavedBody
import com.utkarshkabra.mangalsarthi.i18n.unsavedTitle

/**
 * A bar fixed to the bottom of an edit screen, so Save is always in reach without scrolling.
 * It rises above the keyboard while typing. [leading] can add a button beside Save.
 */
@Composable
fun SaveBar(label: String, enabled: Boolean, onSave: () -> Unit, leading: @Composable RowScope.() -> Unit = {}) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leading()
                Button(
                    onClick = onSave,
                    enabled = enabled,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(50.dp),
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Asks "Save changes?" when someone leaves an edit screen with unsaved changes, by the phone's
 * back button or the arrow at the top. Returns what the arrow should call.
 */
@Composable
fun rememberLeaveGuard(dirty: Boolean, canSave: Boolean, onSave: () -> Unit, onLeave: () -> Unit): () -> Unit {
    val s = S
    var asking by remember { mutableStateOf(false) }
    BackHandler(enabled = dirty) { asking = true }
    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(s.unsavedTitle) },
            text = { Text(s.unsavedBody) },
            confirmButton = {
                if (canSave) TextButton(onClick = { asking = false; onSave() }) { Text(s.save, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { asking = false; onLeave() }) { Text(s.dontSave, color = MaterialTheme.colorScheme.error) }
                    TextButton(onClick = { asking = false }) { Text(s.cancel) }
                }
            },
        )
    }
    return { if (dirty) asking = true else onLeave() }
}
