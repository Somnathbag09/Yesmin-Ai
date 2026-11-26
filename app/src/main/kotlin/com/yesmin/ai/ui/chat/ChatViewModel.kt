package com.yesmin.ai.ui.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.android.VoiceManager
import com.yesmin.ai.data.local.ConversationEntity
import com.yesmin.ai.data.local.MessageEntity
import com.yesmin.ai.data.repo.ChatRepository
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ChatViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repo: ChatRepository,
    private val engine: AssistantEngine,
    private val voice: VoiceManager,
    settingsRepo: SettingsRepository
) : ViewModel() {

    val initialInput: String = savedState.get<String>("prefill").orEmpty()
    private val convId = MutableStateFlow(savedState.get<Long>("cid")?.takeIf { it >= 0 })

    val settings: StateFlow<AppSettings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val conversations: StateFlow<List<ConversationEntity>> =
        repo.observeConversations().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val messages: StateFlow<List<MessageEntity>> =
        convId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.observeMessages(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streaming = MutableStateFlow<String?>(null)
    val generating = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    val listening: StateFlow<Boolean> = voice.listening
    private var job: Job? = null

    fun newChat() { stop(); convId.value = null; error.value = null }
    fun open(id: Long) { stop(); convId.value = id; error.value = null }
    fun dismissError() { error.value = null }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            if (convId.value == id) { stop(); convId.value = null }
            repo.deleteConversation(id)
        }
    }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty() || generating.value) return
        job = viewModelScope.launch {
            error.value = null
            generating.value = true
            try {
                val cid = convId.value ?: repo.createConversation(t.take(40)).also { convId.value = it }
                repo.addMessage(cid, "user", t)
                val local = engine.tryLocalCommand(t)
                if (local != null) repo.addMessage(cid, "assistant", local) else generate(cid)
            } finally {
                generating.value = false
                streaming.value = null
            }
        }
    }

    fun regenerate() {
        val cid = convId.value ?: return
        if (generating.value) return
        job = viewModelScope.launch {
            error.value = null
            generating.value = true
            try {
                val last = repo.list(cid).lastOrNull()
                if (last != null && last.role == "assistant") repo.deleteMessage(last.id)
                generate(cid)
            } finally {
                generating.value = false
                streaming.value = null
            }
        }
    }

    fun edit(messageId: Long, newText: String) {
        val cid = convId.value ?: return
        if (generating.value) return
        viewModelScope.launch {
            repo.deleteFrom(cid, messageId)
            send(newText)
        }
    }

    fun stop() { job?.cancel(); voice.stopListening(); voice.stopSpeaking() }

    private suspend fun generate(cid: Long) {
        val history = repo.list(cid).map {
            ChatTurn(if (it.role == "user") ChatRole.USER else ChatRole.ASSISTANT, it.text)
        }
        val sb = StringBuilder()
        var failure: AiError? = null
        try {
            engine.streamReply(history).collect { ev ->
                when (ev) {
                    is AiEvent.Token -> { sb.append(ev.text); streaming.value = sb.toString() }
                    is AiEvent.Failed -> failure = ev.error
                    AiEvent.Done -> {}
                }
            }
        } catch (e: CancellationException) {
            if (sb.isNotEmpty()) withContext(NonCancellable) { repo.addMessage(cid, "assistant", sb.toString()) }
            throw e
        }
        if (sb.isNotEmpty()) repo.addMessage(cid, "assistant", sb.toString())
        failure?.let { error.value = it.userMessage() }
    }

    fun startVoiceInput(onText: (String) -> Unit) {
        if (!voice.recognitionAvailable()) { error.value = "Is phone par speech recognition available nahi hai."; return }
        voice.startListening(
            Locales.speechLocale(settings.value.language),
            onPartialText = onText,
            onFinalText = onText,
            onFailure = { error.value = it }
        )
    }

    fun speak(text: String) {
        val s = settings.value
        voice.speak(text, Locales.speechLocale(s.language), s.speechRate)
    }

    override fun onCleared() { voice.stopListening(); voice.stopSpeaking() }
}
