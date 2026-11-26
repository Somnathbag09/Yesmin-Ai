package com.yesmin.ai.ui.home

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yesmin.ai.ui.components.Orb
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    onVoice: () -> Unit,
    onChat: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onSettings: () -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val d by vm.device.collectAsStateWithLifecycle()
    val recent by vm.recent.collectAsStateWithLifecycle()
    val keySet by vm.keySet.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val now by produceState(LocalDateTime.now()) {
        while (true) { value = LocalDateTime.now(); delay(1000) }
    }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("YOUR AI COMPANION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        }
        Orb(active = keySet, diameter = 184.dp)
        Text(s.assistantName, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text("Your personal AI companion", style = MaterialTheme.typography.titleMedium)
        val greet = if (s.userName.isBlank()) "Hi there!" else "Hi, ${s.userName} ❤️"
        Text(
            if (keySet) "$greet I'm here. What would you like to do today?" else "$greet Set up your Gemini API key in Settings to get started.",
            color = MaterialTheme.colorScheme.onBackground
        )
        if (s.adultModeEnabled) AssistChip(onClick = onSettings, label = { Text("18+ mode enabled") }, leadingIcon = { Icon(Icons.Default.Favorite, null) })

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onVoice) { Icon(Icons.Default.Mic, null); Spacer(Modifier.padding(3.dp)); Text("Voice") }
            OutlinedButton(onClick = onChat) { Icon(Icons.Default.ChatBubble, null); Spacer(Modifier.padding(3.dp)); Text("Chat") }
        }

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = { Toast.makeText(ctx, vm.quick("youtube"), Toast.LENGTH_SHORT).show() }, label = { Text("YouTube") }, leadingIcon = { Icon(Icons.Default.PlayCircle, null) })
            AssistChip(onClick = { Toast.makeText(ctx, vm.quick("music"), Toast.LENGTH_SHORT).show() }, label = { Text("YT Music") }, leadingIcon = { Icon(Icons.Default.MusicNote, null) })
            AssistChip(onClick = { Toast.makeText(ctx, vm.quick("camera"), Toast.LENGTH_SHORT).show() }, label = { Text("Camera") }, leadingIcon = { Icon(Icons.Default.CameraAlt, null) })
            AssistChip(onClick = { Toast.makeText(ctx, vm.quick("settings"), Toast.LENGTH_SHORT).show() }, label = { Text("Phone settings") }, leadingIcon = { Icon(Icons.Default.Settings, null) })
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(now.format(DateTimeFormatter.ofPattern("hh:mm:ss a")), style = MaterialTheme.typography.headlineSmall)
                Text(now.format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy")))
                d?.let {
                    val bat = if (it.batteryPercent >= 0) "${it.batteryPercent}%" + if (it.charging) " (charging)" else "" else "n/a"
                    Text("Battery: $bat   •   Network: ${if (it.online) "online" else "offline"}")
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                    Text("  AI Brain", style = MaterialTheme.typography.titleMedium)
                }
                Text("Provider: Google Gemini")
                Text("Model: ${s.model}")
                Text(if (keySet) "API key: saved (not yet verified — use Test in Settings)" else "API key: not set")
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Recent chats", style = MaterialTheme.typography.titleMedium)
                if (recent.isEmpty()) Text("Abhi koi chat nahi.")
                recent.forEach { c ->
                    TextButton(onClick = { onOpenChat(c.id) }) { Text(c.title, maxLines = 1) }
                }
            }
        }

        OutlinedButton(onClick = onSettings) { Icon(Icons.Default.Settings, null); Spacer(Modifier.padding(3.dp)); Text("Settings") }
        Spacer(Modifier.height(8.dp))
    }
}
