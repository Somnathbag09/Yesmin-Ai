package com.yesmin.ai.ui.navigation

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navArgument
import com.yesmin.ai.ui.chat.ChatScreen
import com.yesmin.ai.ui.coding.CodingScreen
import com.yesmin.ai.ui.gaming.GamingScreen
import com.yesmin.ai.ui.home.HomeScreen
import com.yesmin.ai.ui.memory.MemoryScreen
import com.yesmin.ai.ui.settings.SettingsScreen
import com.yesmin.ai.ui.tools.ToolsScreen
import com.yesmin.ai.ui.voice.VoiceScreen

enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Default.Home),
    Chat("chat", "Chat", Icons.Default.ChatBubble),
    Voice("voice", "Voice", Icons.Default.Mic),
    Tools("tools", "Tools", Icons.Default.Build),
    Coding("coding", "Coding", Icons.Default.Code),
    Gaming("gaming", "Gaming", Icons.Default.SportsEsports),
    Memory("memory", "Memory", Icons.Default.Psychology),
    Settings("settings", "Settings", Icons.Default.Settings)
}

fun NavController.goTop(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

fun NavController.openChat(cid: Long = -1L, prefill: String = "") =
    navigate("chat?cid=$cid&prefill=${Uri.encode(prefill)}")

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            if (!imeVisible) {
                Surface(tonalElevation = 3.dp, color = MaterialTheme.colorScheme.surface) {
                    Row(
                        Modifier.navigationBarsPadding().horizontalScroll(rememberScrollState()).padding(vertical = 6.dp)
                    ) {
                        Dest.entries.forEach { d ->
                            val selected = entry?.destination?.hierarchy?.any { it.route?.startsWith(d.route) == true } == true
                            val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            Column(
                                Modifier.width(76.dp).clickable { nav.goTop(d.route) }.padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(d.icon, contentDescription = d.label, tint = tint)
                                Text(d.label, color = tint, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    ) { inner ->
        NavHost(nav, startDestination = Dest.Home.route, modifier = Modifier.padding(inner)) {
            composable(Dest.Home.route) {
                HomeScreen(
                    onVoice = { nav.goTop(Dest.Voice.route) },
                    onChat = { nav.goTop(Dest.Chat.route) },
                    onOpenChat = { nav.openChat(it) },
                    onSettings = { nav.goTop(Dest.Settings.route) }
                )
            }
            composable(
                "chat?cid={cid}&prefill={prefill}",
                arguments = listOf(
                    navArgument("cid") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("prefill") { type = NavType.StringType; defaultValue = "" }
                )
            ) { ChatScreen() }
            composable(Dest.Voice.route) { VoiceScreen() }
            composable(Dest.Tools.route) { ToolsScreen(onOpenMemory = { nav.goTop(Dest.Memory.route) }) }
            composable(Dest.Coding.route) { CodingScreen(onAsk = { nav.openChat(prefill = it) }) }
            composable(Dest.Gaming.route) { GamingScreen(onAsk = { nav.openChat(prefill = it) }) }
            composable(Dest.Memory.route) { MemoryScreen() }
            composable(Dest.Settings.route) { SettingsScreen() }
        }
    }
}
