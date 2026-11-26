package com.yesmin.ai.ui.tools

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yesmin.ai.ui.components.RoadmapData
import com.yesmin.ai.ui.components.RoadmapList

@Composable
fun ToolsScreen(onOpenMemory: () -> Unit, vm: ToolsViewModel = hiltViewModel()) {
    val ctx = LocalContext.current
    val installed by vm.installed.collectAsStateWithLifecycle()
    val device by vm.device.collectAsStateWithLifecycle()
    val recents by vm.recents.collectAsStateWithLifecycle()
    var ytQuery by remember { mutableStateOf("") }
    var appQuery by remember { mutableStateOf("") }
    val filtered = remember(installed, appQuery) {
        val q = appQuery.trim().lowercase()
        if (q.isEmpty()) installed else installed.filter { it.label.lowercase().contains(q) }
    }
    fun toast(m: String) = Toast.makeText(ctx, m, Toast.LENGTH_SHORT).show()

    LazyColumn(Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Tools", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary) }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YouTube search", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = ytQuery, onValueChange = { ytQuery = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Arijit Singh songs...") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { toast(vm.searchYouTube(ytQuery)) }, enabled = ytQuery.isNotBlank()) { Icon(Icons.Default.Search, null); Text(" Search") }
                        OutlinedButton(onClick = { toast(vm.openMusic()) }) { Text("YouTube Music") }
                    }
                    if (recents.isNotEmpty()) {
                        Text("Recent searches", style = MaterialTheme.typography.labelMedium)
                        recents.take(5).forEach { r -> AssistChip(onClick = { toast(vm.searchYouTube(r)) }, label = { Text(r, maxLines = 1) }) }
                    }
                    Text("Ye sirf official YouTube search kholta hai. Playback control possible nahi.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("Device", style = MaterialTheme.typography.titleMedium)
                    device?.let {
                        Text("Model: ${it.model}")
                        Text("OS: ${it.androidVersion}")
                        Text("Battery: ${if (it.batteryPercent >= 0) "${it.batteryPercent}%" else "n/a"}${if (it.charging) " (charging)" else ""}")
                        Text("Network: ${if (it.online) "online" else "offline"}")
                        Text("Free storage: ${"%.1f".format(it.freeStorageGb)} GB")
                    } ?: Text("Loading...")
                    OutlinedButton(onClick = { vm.refresh() }) { Text("Refresh") }
                }
            }
        }

        item { OutlinedButton(onClick = onOpenMemory, modifier = Modifier.fillMaxWidth()) { Text("Open Memory manager") } }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Apps (${installed.size})", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = appQuery, onValueChange = { appQuery = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search apps...") }, singleLine = true)
            }
        }
        items(filtered, key = { it.packageName }) { a ->
            Row(Modifier.fillMaxWidth().clickable { toast(vm.launch(a.packageName)) }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(a.label, Modifier.weight(1f))
                IconButton(onClick = { vm.appInfo(a.packageName) }) { Icon(Icons.Default.Info, "App info") }
            }
        }

        item { Text("Roadmap (abhi implemented nahi)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp)) }
        item { RoadmapList(RoadmapData.all) }
    }
}
