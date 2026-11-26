package com.yesmin.ai.ui.settings

import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.data.ai.GeminiProvider
import com.yesmin.ai.data.repo.ChatRepository
import com.yesmin.ai.data.settings.AppSettings
import com.yesmin.ai.data.settings.SettingsKeys
import com.yesmin.ai.data.settings.SettingsRepository
import com.yesmin.ai.domain.ai.AiException
import com.yesmin.ai.domain.ai.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repo: SettingsRepository,
    private val gemini: GeminiProvider,
    private val chat: ChatRepository
) : ViewModel() {
    val settings: StateFlow<AppSettings> =
        repo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val keySaved = MutableStateFlow(false)
    val status = MutableStateFlow<String?>(null)
    val models = MutableStateFlow<List<String>>(emptyList())
    val busy = MutableStateFlow(false)

    init { viewModelScope.launch { keySaved.value = gemini.hasKey() } }

    fun <T> set(key: Preferences.Key<T>, value: T) { viewModelScope.launch { repo.set(key, value) } }

    fun saveAssistantName(n: String) {
        val clean = n.trim().take(24)
        if (clean.isEmpty()) { status.value = "Naam khali nahi ho sakta."; return }
        set(SettingsKeys.ASSISTANT_NAME, clean)
        status.value = "Assistant name saved."
    }

    fun resetAssistantName() { viewModelScope.launch { repo.resetAssistantName() } }

    fun saveKey(k: String) {
        if (k.isBlank()) { status.value = "Key khali hai."; return }
        viewModelScope.launch {
            gemini.saveKey(k)
            keySaved.value = true
            status.value = "Key saved (encrypted). Test karke verify karo."
        }
    }

    fun removeKey() {
        viewModelScope.launch {
            gemini.removeKey()
            keySaved.value = false
            models.value = emptyList()
            status.value = "Key removed."
        }
    }

    fun test() {
        viewModelScope.launch {
            busy.value = true
            gemini.testConnection().fold(
                onSuccess = { status.value = "Connected ✓ — key valid hai." },
                onFailure = { status.value = (it as? AiException)?.error?.userMessage() ?: (it.message ?: "Error") }
            )
            busy.value = false
        }
    }

    fun fetchModels() {
        viewModelScope.launch {
            busy.value = true
            gemini.listModels().fold(
                onSuccess = { models.value = it; status.value = "${it.size} models mile (generateContent supported)." },
                onFailure = { status.value = (it as? AiException)?.error?.userMessage() ?: (it.message ?: "Error") }
            )
            busy.value = false
        }
    }

    fun clearHistory() {
        viewModelScope.launch { chat.deleteAll(); status.value = "Saari chat history delete ho gayi." }
    }
}
