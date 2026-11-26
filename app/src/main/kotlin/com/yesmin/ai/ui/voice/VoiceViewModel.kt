package com.yesmin.ai.ui.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.android.VoiceManager
import com.yesmin.ai.data.settings.AppSettings
import com.yesmin.ai.data.settings.SettingsRepository
import com.yesmin.ai.domain.ai.AiError
import com.yesmin.ai.domain.ai.AiEvent
import com.yesmin.ai.domain.ai.ChatRole
import com.yesmin.ai.domain.ai.ChatTurn
import com.yesmin.ai.domain.ai.Locales
import com.yesmin.ai.domain.ai.userMessage
import com.yesmin.ai.domain.engine.AssistantEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class VoiceStatus { IDLE, LISTENING, THINKING, SPEAKING }
data class VoiceLine(val fromUser: Boolean, val text: String)

/** Speech-to-text → Gemini → text-to-speech loop. Listens only after you tap the mic. */
@HiltViewModel
class VoiceViewModel @Inject constructor(
    private val voice: VoiceManager,
    private val engine: AssistantEngine,
    settingsRepo: SettingsRepository
) : ViewModel() {
    val settings: StateFlow<AppSettings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val level: StateFlow<Float> = voice.level
    val status = MutableStateFlow(VoiceStatus.IDLE)
    val lines = MutableStateFlow<List<VoiceLine>>(emptyList())
    val partial = MutableStateFlow("")
    val error = MutableStateFlow<String?>(null)
    val continuous = MutableStateFlow(false)

    private val history = mutableListOf<ChatTurn>()
    private var job: Job? = null

    fun startListening() {
        if (!voice.recognitionAvailable()) {
            error.value = "Is phone par speech recognition available nahi hai."
            return
        }
        error.value = null
        partial.value = ""
        status.value = VoiceStatus.LISTENING
        voice.startListening(
            Locales.speechLocale(settings.value.language),
            onPartialText = { partial.value = it },
            onFinalText = { handleUser(it) },
            onFailure = { status.value = VoiceStatus.IDLE; continuous.value = false; error.value = it }
        )
    }

    private fun handleUser(text: String) {
        partial.value = ""
        lines.update { it + VoiceLine(true, text) }
        status.value = VoiceStatus.THINKING
        job = viewModelScope.launch {
            val local = engine.tryLocalCommand(text)
            val reply: String
            if (local != null) {
                reply = local
            } else {
                history += ChatTurn(ChatRole.USER, text)
                val r = collectReply()
                if (r == null) { status.value = VoiceStatus.IDLE; return@launch }
                reply = r
                history += ChatTurn(ChatRole.ASSISTANT, r)
                while (history.size > 20) history.removeAt(0)
            }
            lines.update { it + VoiceLine(false, reply) }
            val s = settings.value
            if (s.speakReplies) {
                status.value = VoiceStatus.SPEAKING
                voice.speak(reply, Locales.speechLocale(s.language), s.speechRate) {
                    status.value = VoiceStatus.IDLE
                    if (continuous.value && local == null) startListening()
                }
            } else {
                status.value = VoiceStatus.IDLE
            }
        }
    }

    private suspend fun collectReply(): String? {
        val sb = StringBuilder()
        var failure: AiError? = null
        engine.streamReply(history.toList(), voiceMode = true).collect { ev ->
            when (ev) {
                is AiEvent.Token -> sb.append(ev.text)
                is AiEvent.Failed -> failure = ev.error
                AiEvent.Done -> {}
            }
        }
        failure?.let { error.value = it.userMessage(); return null }
        return sb.toString().ifBlank { null }
    }

    fun setContinuous(v: Boolean) { continuous.value = v }

    fun stop() {
        job?.cancel()
        voice.stopListening()
        voice.stopSpeaking()
        continuous.value = false
        status.value = VoiceStatus.IDLE
    }

    override fun onCleared() { voice.stopListening(); voice.stopSpeaking() }
}
