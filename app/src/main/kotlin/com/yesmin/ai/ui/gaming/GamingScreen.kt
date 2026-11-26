package com.yesmin.ai.ui.gaming

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.yesmin.ai.android.AppLauncher
import com.yesmin.ai.ui.components.RoadmapItem
import com.yesmin.ai.ui.components.RoadmapList
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class GamingViewModel @Inject constructor(private val apps: AppLauncher) : ViewModel() {
    fun installed(pkg: String) = apps.isInstalled(pkg)
    fun launch(pkg: String) = apps.launch(pkg)
}

private data class Game(val name: String, val pkg: String)

private val games = listOf(
    Game("Free Fire", "com.dts.freefireth"),
    Game("Free Fire MAX", "com.dts.freefiremax"),
    Game("PUBG Mobile", "com.tencent.ig"),
    Game("BGMI", "com.pubg.imobile")
)

@Composable
fun GamingScreen(onAsk: (String) -> Unit, vm: GamingViewModel = hiltViewModel()) {
    val ctx = LocalContext.current
    var mode by remember { mutableStateOf("Guide") }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Gaming Hub", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text("Mode", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Guide", "Strategy", "Training").forEach { m ->
                FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
            }
        }
        games.forEach { g ->
            val installed = vm.installed(g.pkg)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(g.name, style = MaterialTheme.typography.titleMedium)
                    Text(if (installed) "Installed" else "Not installed on this phone")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(enabled = installed, onClick = {
                            if (!vm.launch(g.pkg)) Toast.makeText(ctx, "Game nahi khul paya", Toast.LENGTH_SHORT).show()
                        }) { Text("Launch") }
                        OutlinedButton(onClick = { onAsk("[$mode mode] ${g.name}: ") }) { Text("Ask for tips") }
                    }
                }
            }
        }
        Text(
            "Ye sirf game launcher aur AI tips deta hai. Cheats, aimbot, anti-cheat bypass ya auto-play support nahi hai.",
            style = MaterialTheme.typography.bodySmall
        )
        RoadmapList(
            listOf(
                RoadmapItem("Screen Analysis mode", "Phase 7/11", "Needs explicit user permission and either MediaProjection screenshots or Accessibility, then Gemini vision. Not implemented."),
                RoadmapItem("User gaming profiles", "Phase 12", "Room table for per-game sensitivity/notes. Not implemented.")
            )
        )
    }
}
