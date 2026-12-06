package com.utkarshkabra.mangalsarthi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.goLiveBody
import com.utkarshkabra.mangalsarthi.i18n.goLiveButton
import com.utkarshkabra.mangalsarthi.i18n.goLiveTitle
import com.utkarshkabra.mangalsarthi.i18n.goingLive
import com.utkarshkabra.mangalsarthi.i18n.joinTitle
import com.utkarshkabra.mangalsarthi.i18n.joinedEdit
import com.utkarshkabra.mangalsarthi.i18n.joinedView
import com.utkarshkabra.mangalsarthi.i18n.joining
import com.utkarshkabra.mangalsarthi.i18n.liveEditMessage
import com.utkarshkabra.mangalsarthi.i18n.liveLinksBody
import com.utkarshkabra.mangalsarthi.i18n.liveLinksTitle
import com.utkarshkabra.mangalsarthi.i18n.liveProblem
import com.utkarshkabra.mangalsarthi.i18n.liveViewMessage
import com.utkarshkabra.mangalsarthi.i18n.sendEditLink
import com.utkarshkabra.mangalsarthi.i18n.sendEditLinkHelp
import com.utkarshkabra.mangalsarthi.i18n.sendViewLink
import com.utkarshkabra.mangalsarthi.i18n.sendViewLinkHelp
import com.utkarshkabra.mangalsarthi.i18n.tryAgain
import com.utkarshkabra.mangalsarthi.i18n.waitingForPlan
import com.utkarshkabra.mangalsarthi.share.LiveLink
import com.utkarshkabra.mangalsarthi.share.PlanLink
import com.utkarshkabra.mangalsarthi.share.WhatsApp
import com.utkarshkabra.mangalsarthi.ui.theme.LeafGreen
import com.utkarshkabra.mangalsarthi.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** A small green dot shown on the share button of a live plan. */
@Composable
fun LiveDot(modifier: Modifier = Modifier) {
    Box(modifier.size(9.dp).background(LeafGreen, CircleShape))
}

/** Asks, then makes the plan live, then shows the two links to send. */
@Composable
fun GoLiveDialog(o: Occasion, onDismiss: () -> Unit) {
    val s = S
    val scope = rememberCoroutineScope()
    val links by Live.links.collectAsState()
    var working by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }

    val info = links[o.id]
    if (info != null) {
        LiveLinksDialog(o, info, onDismiss)
        return
    }
    AlertDialog(
        onDismissRequest = { if (!working) onDismiss() },
        icon = { Icon(Icons.Default.CloudDone, contentDescription = null, tint = LeafGreen) },
        title = { Text(s.goLiveTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.goLiveBody, style = MaterialTheme.typography.bodyMedium)
                if (working) Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 3.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(s.goingLive)
                }
                problem?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = {
            Button(enabled = !working, onClick = {
                working = true
                problem = null
                scope.launch {
                    val r = Live.goLive(o)
                    working = false
                    r.exceptionOrNull()?.let { problem = s.liveProblem((it as? Live.LiveException)?.problem) }
                }
            }) { Text(if (problem != null) s.tryAgain else s.goLiveButton) }
        },
        dismissButton = { if (!working) TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

/** The two invite links: editing (collaborators) and view (karyakartas, or the whole group). */
@Composable
fun LiveLinksDialog(o: Occasion, info: Live.Info, onDismiss: () -> Unit) {
    val s = S
    val context = LocalContext.current
    val editLink = LiveLink.editLink(o.id, info)
    val viewLink = LiveLink.viewLink(o.id, info)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.CloudDone, contentDescription = null, tint = LeafGreen) },
        title = { Text(s.liveLinksTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.liveLinksBody, style = MaterialTheme.typography.bodyMedium)
                if (editLink != null) LinkButton(Icons.Default.Edit, s.sendEditLink, s.sendEditLinkHelp, primary = false) {
                    WhatsApp.share(context, s.liveEditMessage(o.name, editLink, PlanLink.APK))
                }
                if (viewLink != null) LinkButton(Icons.Default.Visibility, s.sendViewLink, s.sendViewLinkHelp, primary = true) {
                    WhatsApp.share(context, s.liveViewMessage(o.name, viewLink, PlanLink.APK))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(s.close) } },
    )
}

@Composable
private fun LinkButton(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, help: String, primary: Boolean, onClick: () -> Unit) {
    Column {
        if (primary) {
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null); Spacer(Modifier.width(8.dp)); Text(title, fontWeight = FontWeight.Bold) }
        } else {
            OutlinedButton(onClick = onClick, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                Icon(icon, contentDescription = null); Spacer(Modifier.width(8.dp)); Text(title, fontWeight = FontWeight.Bold)
            }
        }
        Text(help, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, top = 2.dp))
    }
}

/** Opened from an invite link: joins, waits for the plan to arrive, then offers to open it. */
@Composable
fun LiveJoinDialog(link: LiveLink.Parsed, onOpen: (String) -> Unit, onDismiss: () -> Unit) {
    val s = S
    val occasions by Repo.occasions.collectAsState()
    var attempt by remember { mutableIntStateOf(0) }
    var joined by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }
    val plan = occasions.firstOrNull { it.id == link.occId }

    LaunchedEffect(attempt) {
        problem = null
        val r = Live.join(link.occId, link.role, link.key, link.edit, link.view)
        r.exceptionOrNull()?.let { problem = s.liveProblem((it as? Live.LiveException)?.problem); return@LaunchedEffect }
        joined = true
    }
    // Once the plan has arrived, open it straight away.
    LaunchedEffect(joined, plan != null) {
        if (joined && plan != null) {
            delay(600)
            onOpen(link.occId)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.CloudDone, contentDescription = null, tint = LeafGreen) },
        title = { Text(plan?.name ?: s.joinTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when {
                    problem != null -> Text(problem!!, color = MaterialTheme.colorScheme.error)
                    !joined || plan == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 3.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(if (!joined) s.joining else s.waitingForPlan)
                    }
                    else -> Text(if (link.role == Live.EDIT) s.joinedEdit else s.joinedView, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            when {
                problem != null -> TextButton(onClick = { attempt++ }) { Text(s.tryAgain) }
                joined && plan != null -> TextButton(onClick = { onOpen(link.occId) }) { Text(s.open) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.close) } },
    )
}
