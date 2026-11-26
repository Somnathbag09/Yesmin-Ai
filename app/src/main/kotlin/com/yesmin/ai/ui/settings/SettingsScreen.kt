package com.yesmin.ai.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yesmin.ai.BuildConfig
import com.yesmin.ai.data.settings.SettingsKeys
import com.yesmin.ai.domain.ai.Locales

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
fun SettingsScreen(vm: SettingsViewModel = hiltViewModel()) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val keySaved by vm.keySaved.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    val models by vm.models.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    var nameField by remember(s.assistantName) { mutableStateOf(s.assistantName) }
    var userField by remember(s.userName) { mutableStateOf(s.userName) }
    var keyField by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var modelField by remember(s.model) { mutableStateOf(s.model) }
    var modelMenu by remember { mutableStateOf(false) }
    var temp by remember(s.temperature) { mutableStateOf(s.temperature) }
    var tokens by remember(s.maxTokens) { mutableStateOf(s.maxTokens.toFloat()) }
    var rate by remember(s.speechRate) { mutableStateOf(s.speechRate) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmAdult by remember { mutableStateOf(false) }
    var micGranted by remember { mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        status?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }

        Section("Profile & Assistant") {
            OutlinedTextField(value = userField, onValueChange = { userField = it }, label = { Text("Your name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = { vm.set(SettingsKeys.USER_NAME, userField.trim().take(40)) }) { Text("Save your name") }
            OutlinedTextField(value = nameField, onValueChange = { nameField = it }, label = { Text("Assistant name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Preview: \"Hi, main ${nameField.ifBlank { "..." }} hoon!\"", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.saveAssistantName(nameField) }) { Text("Save") }
                OutlinedButton(onClick = { vm.resetAssistantName() }) { Text("Reset to Yesmin") }
            }
            Text("Language", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Locales.languages.forEach { (code, label) ->
                    FilterChip(selected = s.language == code, onClick = { vm.set(SettingsKeys.LANGUAGE, code) }, label = { Text(label) })
                }
            }
            Text("Personality", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("companion" to "Companion", "friendly" to "Friendly", "professional" to "Professional").forEach { (code, label) ->
                    FilterChip(selected = s.style == code, onClick = { vm.set(SettingsKeys.STYLE, code) }, label = { Text(label) })
                }
            }
        }

        Section("AI Brain — Google Gemini") {
            Text(if (keySaved) "API key: saved (encrypted)" else "API key: not set")
            OutlinedTextField(
                value = keyField, onValueChange = { keyField = it },
                label = { Text(if (keySaved) "New API key (replace)" else "Gemini API key") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = { IconButton(onClick = { showKey = !showKey }) { Icon(if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility, "Show/hide key") } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.saveKey(keyField); keyField = "" }, enabled = keyField.isNotBlank()) { Text("Save key") }
                OutlinedButton(onClick = { vm.removeKey() }, enabled = keySaved) { Text("Remove") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.test() }, enabled = keySaved && !busy) { Text("Test connection") }
                OutlinedButton(onClick = { vm.fetchModels(); modelMenu = true }, enabled = keySaved && !busy) { Text("Load models") }
            }
            OutlinedTextField(value = modelField, onValueChange = { modelField = it }, label = { Text("Model") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            DropdownMenu(expanded = modelMenu && models.isNotEmpty(), onDismissRequest = { modelMenu = false }) {
                models.forEach { m -> DropdownMenuItem(text = { Text(m) }, onClick = { modelField = m; vm.set(SettingsKeys.MODEL, m); modelMenu = false }) }
            }
            Button(onClick = { vm.set(SettingsKeys.MODEL, modelField.trim()) }) { Text("Save model") }
            Text("Temperature: ${"%.1f".format(temp)}")
            Slider(value = temp, onValueChange = { temp = it }, onValueChangeFinished = { vm.set(SettingsKeys.TEMPERATURE, temp) }, valueRange = 0f..2f)
            Text("Max response tokens: ${tokens.toInt()}")
            Slider(value = tokens, onValueChange = { tokens = it }, onValueChangeFinished = { vm.set(SettingsKeys.MAX_TOKENS, tokens.toInt()) }, valueRange = 128f..8192f)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Streaming responses", Modifier.weight(1f)); Switch(checked = s.streaming, onCheckedChange = { vm.set(SettingsKeys.STREAMING, it) })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Use memory in replies", Modifier.weight(1f)); Switch(checked = s.memoryEnabled, onCheckedChange = { vm.set(SettingsKeys.MEMORY_ENABLED, it) })
            }
        }

        Section("18+ Adult Conversation") {
            Text("Optional mature relationship conversations. This setting does not unlock unrestricted content. It is intended only for adults and can be turned off at any time.", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("I confirm I am 18 or older", Modifier.weight(1f))
                Switch(checked = s.adultAgeConfirmed, onCheckedChange = { enabled ->
                    if (enabled) confirmAdult = true else {
                        vm.set(SettingsKeys.ADULT_AGE_CONFIRMED, false)
                        vm.set(SettingsKeys.ADULT_MODE_ENABLED, false)
                    }
                })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Adult conversation mode", Modifier.weight(1f))
                Switch(
                    checked = s.adultModeEnabled,
                    enabled = s.adultAgeConfirmed,
                    onCheckedChange = { vm.set(SettingsKeys.ADULT_MODE_ENABLED, it) }
                )
            }
            Text(if (s.adultModeEnabled) "Enabled — mature, consensual topics only." else "Off — general-audience romantic conversation.", style = MaterialTheme.typography.bodySmall)
        }

        Section("Voice") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Speak replies aloud (Voice screen)", Modifier.weight(1f)); Switch(checked = s.speakReplies, onCheckedChange = { vm.set(SettingsKeys.SPEAK_REPLIES, it) })
            }
            Text("Speech speed: ${"%.1f".format(rate)}x")
            Slider(value = rate, onValueChange = { rate = it }, onValueChangeFinished = { vm.set(SettingsKeys.SPEECH_RATE, rate) }, valueRange = 0.5f..1.8f)
            Text("Voice Android ke TTS engine se aati hai. Female voice choose karne ke liye phone ki Text-to-speech settings use karo.", style = MaterialTheme.typography.bodySmall)
        }

        Section("Permissions") {
            Text("Microphone: ${if (micGranted) "granted" else "not granted"}")
            OutlinedButton(onClick = {
                ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}")))
                micGranted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            }) { Text("Open app permissions") }
            Text("Accessibility / screen control: abhi implemented nahi (Phase 7).", style = MaterialTheme.typography.bodySmall)
        }

        Section("Privacy & Data") {
            Text("API key encrypted storage me rehti hai. Chats sirf is phone par save hote hain (Gemini ko sirf message bhejte waqt jaate hain). Backup disabled hai.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { confirmClear = true }) { Text("Clear all chat history") }
        }

        Section("About") {
            Text("YESMIN AI v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})")
            Text("Theme: dark only in this build.", style = MaterialTheme.typography.bodySmall)
        }
    }

    if (confirmAdult) {
        AlertDialog(
            onDismissRequest = { confirmAdult = false },
            title = { Text("Adult age confirmation") },
            text = { Text("Confirm that you are 18 or older. This is a self-attestation, not formal age verification. Adult mode can be disabled at any time.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.set(SettingsKeys.ADULT_AGE_CONFIRMED, true)
                    confirmAdult = false
                }) { Text("I am 18+") }
            },
            dismissButton = { TextButton(onClick = { confirmAdult = false }) { Text("Cancel") } }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Saari chat history delete karein?") },
            text = { Text("Ye wapas nahi aayegi.") },
            confirmButton = { TextButton(onClick = { vm.clearHistory(); confirmClear = false }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
}
