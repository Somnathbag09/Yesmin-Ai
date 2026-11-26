package com.yesmin.ai.ui.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yesmin.ai.ui.components.Orb
import com.yesmin.ai.ui.components.rememberMicRequester

@Composable
fun VoiceScreen(vm: VoiceViewModel = hiltViewModel()) {
    val status by vm.status.collectAsStateWithLifecycle()
    val lines by vm.lines.collectAsStateWithLifecycle()
    val partial by vm.partial.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val continuous by vm.continuous.collectAsStateWithLifecycle()
    val level by vm.level.collectAsStateWithLifecycle()
    val s by vm.settings.collectAsStateWithLifecycle()
    val mic = rememberMicRequester { vm.startListening() }

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Orb(level = level, active = status != VoiceStatus.IDLE, diameter = 220.dp)
        Text(
            when (status) {
                VoiceStatus.IDLE -> "Mic dabao aur ${s.assistantName} se baat karo"
                VoiceStatus.LISTENING -> "Sun rahi hoon..."
                VoiceStatus.THINKING -> "Soch rahi hoon..."
                VoiceStatus.SPEAKING -> "Bol rahi hoon..."
            },
            color = MaterialTheme.colorScheme.primary
        )
        if (partial.isNotEmpty()) Text(partial, textAlign = TextAlign.Center)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center) }

        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(lines) { l ->
                Text(
                    (if (l.fromUser) "Tum: " else "${s.assistantName}: ") + l.text,
                    color = if (l.fromUser) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Continuous")
            Switch(checked = continuous, onCheckedChange = { vm.setContinuous(it) })
            FloatingActionButton(onClick = { if (status == VoiceStatus.IDLE) mic() else vm.stop() }) {
                Icon(if (status == VoiceStatus.IDLE) Icons.Default.Mic else Icons.Default.Stop, "Mic / Stop")
            }
        }
        Text(
            "Gemini Live aur wake word abhi nahi hain (Tools → Roadmap). Ye STT → Gemini → TTS mode hai.",
            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
