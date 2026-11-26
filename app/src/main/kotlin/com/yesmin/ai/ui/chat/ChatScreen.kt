package com.yesmin.ai.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yesmin.ai.data.local.MessageEntity
import com.yesmin.ai.ui.components.MarkdownText
import com.yesmin.ai.ui.components.rememberMicRequester

@Composable
fun ChatScreen(vm: ChatViewModel = hiltViewModel()) {
    val messages by vm.messages.collectAsStateWithLifecycle()
    val streaming by vm.streaming.collectAsStateWithLifecycle()
    val generating by vm.generating.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val listening by vm.listening.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var input by rememberSaveable { mutableStateOf(vm.initialInput) }
    var menuOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<MessageEntity?>(null) }
    var editText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val micRequest = rememberMicRequester { vm.startVoiceInput { input = it } }

    LaunchedEffect(messages.size, streaming) {
        val count = messages.size + if (streaming != null) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(settings.assistantName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            Box {
                IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.History, "History") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    if (conversations.isEmpty()) DropdownMenuItem(text = { Text("Koi history nahi") }, onClick = { menuOpen = false })
                    conversations.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.title, maxLines = 1) },
                            onClick = { vm.open(c.id); menuOpen = false },
                            trailingIcon = { IconButton(onClick = { vm.deleteConversation(c.id) }) { Icon(Icons.Default.Delete, "Delete chat") } }
                        )
                    }
                }
            }
            IconButton(onClick = { vm.newChat(); input = "" }) { Icon(Icons.Default.Add, "New chat") }
        }

        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (messages.isEmpty() && streaming == null) {
                item { Text("${settings.assistantName} se kuch bhi pucho ya baat karo. Try: \"YouTube kholo\", \"remember: mujhe chai pasand hai\".", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)) }
            }
            items(messages, key = { it.id }) { m ->
                val isLast = m.id == messages.lastOrNull()?.id
                Bubble(
                    m = m,
                    canRegenerate = isLast && m.role == "assistant" && !generating,
                    onCopy = { clipboard.setText(AnnotatedString(m.text)) },
                    onRegenerate = { vm.regenerate() },
                    onEdit = { editing = m; editText = m.text },
                    onSpeak = { vm.speak(m.text) }
                )
            }
            if (streaming != null) {
                item { StreamBubble(streaming ?: "") }
            }
        }

        error?.let { msg ->
            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.errorContainer).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(msg, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                TextButton(onClick = { vm.dismissError(); vm.regenerate() }) { Text("Retry") }
                TextButton(onClick = { vm.dismissError() }) { Text("OK") }
            }
        }

        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.Bottom) {
            IconButton(onClick = { if (listening) vm.stop() else micRequest() }) {
                Icon(if (listening) Icons.Default.Stop else Icons.Default.Mic, "Voice input", tint = if (listening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f), maxLines = 5,
                placeholder = { Text("Message...") }
            )
            if (generating) {
                IconButton(onClick = { vm.stop() }) { Icon(Icons.Default.Stop, "Stop generation", tint = MaterialTheme.colorScheme.error) }
            } else {
                IconButton(onClick = { vm.send(input); input = "" }, enabled = input.isNotBlank()) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    editing?.let { m ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit message") },
            text = { OutlinedTextField(value = editText, onValueChange = { editText = it }) },
            confirmButton = { TextButton(onClick = { vm.edit(m.id, editText); editing = null }) { Text("Resend") } },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Bubble(
    m: MessageEntity,
    canRegenerate: Boolean,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit,
    onEdit: () -> Unit,
    onSpeak: () -> Unit
) {
    val user = m.role == "user"
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (user) Alignment.End else Alignment.Start) {
        Box(
            Modifier
                .background(if (user) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            if (user) Text(m.text, color = MaterialTheme.colorScheme.onSurface)
            else MarkdownText(m.text, MaterialTheme.colorScheme.onSurface)
        }
        Row {
            IconButton(onClick = onCopy) { Icon(Icons.Default.ContentCopy, "Copy") }
            if (user) IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit") }
            else {
                IconButton(onClick = onSpeak) { Icon(Icons.Default.VolumeUp, "Speak") }
                if (canRegenerate) IconButton(onClick = onRegenerate) { Icon(Icons.Default.Refresh, "Regenerate") }
            }
        }
    }
}

@Composable
private fun StreamBubble(text: String) {
    Box(Modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).padding(12.dp)) {
        MarkdownText(text, MaterialTheme.colorScheme.onSurface)
    }
}
