package com.yesmin.ai.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class RoadmapItem(val title: String, val phase: String, val needs: String)

object RoadmapData {
    val coding = listOf(
        RoadmapItem("Code editor + file explorer + project manager", "Phase 9", "Compose text editor with a syntax tokenizer, app-private project directory, SAF import/export, ZIP via java.util.zip."),
        RoadmapItem("Coding agent with sandboxed commands", "Phase 10", "Tool-calling loop on Gemini function calling, per-tool permission prompts. Android has no general shell sandbox, so real command execution needs Termux integration or a remote runner.")
    )
    val all = listOf(
        RoadmapItem("Screen touch / Accessibility automation", "Phase 7", "AccessibilityService the user enables manually, gesture dispatch, node-tree clicks, visible 'automation active' indicator and a Stop button. Cannot touch secure screens or permission dialogs."),
        RoadmapItem("Wake word 'Hey Yesmin'", "Phase 5b", "Foreground service (microphone type) plus an on-device keyword engine. Android's SpeechRecognizer is not suitable for always-on listening."),
        RoadmapItem("Gemini Live (real-time audio)", "Phase 5b", "WebSocket Live API, AudioRecord/AudioTrack streaming, and a model that supports it (must be verified for your key). Until then Voice uses speech-to-text → Gemini → text-to-speech."),
        RoadmapItem("ElevenLabs voices", "Phase 5b", "API key setting, voice list endpoint, MP3 playback with fallback to Android TTS."),
        RoadmapItem("Vision, camera, file analysis", "Phase 11", "CameraX capture, Gemini inline image/file parts, PDF/DOCX text extraction libraries."),
        RoadmapItem("Gmail / Calendar / Contacts", "Phase 11", "Google Cloud OAuth client + consent screen, runtime permissions, user approval before any send or delete."),
        RoadmapItem("Reminders, alarms, notes, to-dos", "Phase 11", "Room tables + AlarmManager/WorkManager + notification permission."),
        RoadmapItem("Autonomous multi-step agent", "Phase 10", "Planner/executor loop with approval gates and separate read/write/delete/command permissions."),
        RoadmapItem("Optional 18+ companion mode", "Not planned for now", "Needs verified age gating and legal review. Not implemented.")
    )
}

@Composable
fun RoadmapList(items: List<RoadmapItem>) {
    items.forEach { r ->
        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text(r.title, style = MaterialTheme.typography.titleSmall)
                Text("Status: planned — ${r.phase} (not implemented yet)", color = MaterialTheme.colorScheme.secondary)
                Text("Needs: ${r.needs}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
