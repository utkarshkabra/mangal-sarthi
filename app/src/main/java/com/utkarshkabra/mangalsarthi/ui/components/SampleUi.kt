package com.utkarshkabra.mangalsarthi.ui.components

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Samples
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.sampleFailed
import com.utkarshkabra.mangalsarthi.i18n.sampleNote
import com.utkarshkabra.mangalsarthi.i18n.sampleWedding
import com.utkarshkabra.mangalsarthi.i18n.sampleYatra
import com.utkarshkabra.mangalsarthi.i18n.samplesHelp
import com.utkarshkabra.mangalsarthi.i18n.samplesTitle
import com.utkarshkabra.mangalsarthi.ui.Routes

/** "See a sample wedding / yatra": adds the sample plan the first time and opens it. */
@Composable
fun SampleCards(nav: NavController, kinds: List<Samples.Kind>) {
    if (kinds.isEmpty()) return
    val s = S
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(s.samplesTitle)
        Text(s.samplesHelp, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        kinds.forEach { kind ->
            val yatra = kind == Samples.Kind.YATRA
            Card(
                Modifier.fillMaxWidth().clickable {
                    val o = Repo.get(kind.id) ?: Samples.add(context, kind)
                    if (o == null) Toast.makeText(context, s.sampleFailed, Toast.LENGTH_LONG).show()
                    else nav.navigate(if (yatra) Routes.yatra(o.id) else Routes.occ(o.id)) { launchSingleTop = true }
                },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (yatra) Icons.Default.Train else Icons.Default.Celebration, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (yatra) s.sampleYatra else s.sampleWedding,
                        Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    )
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

/** On a sample's first tab: says that nothing in it is real. */
@Composable
fun SampleNote() {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(S.sampleNote, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
