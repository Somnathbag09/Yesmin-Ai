package com.yesmin.ai.ui.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.data.local.MemoryEntity
import com.yesmin.ai.data.repo.MemoryRepository
import com.yesmin.ai.data.settings.AppSettings
import com.yesmin.ai.data.settings.SettingsKeys
import com.yesmin.ai.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryViewModel @Inject constructor(
    private val repo: MemoryRepository,
    private val settingsRepo: SettingsRepository
) : ViewModel() {
    val query = MutableStateFlow("")
    val message = MutableStateFlow<String?>(null)
    val settings: StateFlow<AppSettings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val memories: StateFlow<List<MemoryEntity>> =
        combine(repo.observeAll(), query) { all, q ->
            val s = q.trim().lowercase()
            if (s.isEmpty()) all else all.filter { it.content.lowercase().contains(s) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(text: String) = viewModelScope.launch {
        message.value = if (repo.add(text)) null else "Ye sensitive lagta hai (password/OTP/card/key) ya khali hai, save nahi kiya."
    }

    fun update(id: Long, text: String) = viewModelScope.launch {
        message.value = if (repo.update(id, text)) null else "Ye save nahi ho sakta (sensitive ya khali)."
    }

    fun delete(id: Long) = viewModelScope.launch { repo.delete(id) }
    fun deleteAll() = viewModelScope.launch { repo.deleteAll() }
    fun setEnabled(v: Boolean) = viewModelScope.launch { settingsRepo.set(SettingsKeys.MEMORY_ENABLED, v) }
    fun dismiss() { message.value = null }
}
