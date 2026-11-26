package com.yesmin.ai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.android.AppLauncher
import com.yesmin.ai.android.DeviceInfo
import com.yesmin.ai.android.DeviceSnapshot
import com.yesmin.ai.android.YouTubeLauncher
import com.yesmin.ai.data.ai.GeminiProvider
import com.yesmin.ai.data.local.ConversationEntity
import com.yesmin.ai.data.repo.ChatRepository
import com.yesmin.ai.data.settings.AppSettings
import com.yesmin.ai.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    settingsRepo: SettingsRepository,
    chatRepo: ChatRepository,
    private val deviceInfo: DeviceInfo,
    private val gemini: GeminiProvider,
    private val apps: AppLauncher,
    private val youTube: YouTubeLauncher
) : ViewModel() {
    val settings: StateFlow<AppSettings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val recent: StateFlow<List<ConversationEntity>> =
        chatRepo.observeConversations().map { it.take(3) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val device = MutableStateFlow<DeviceSnapshot?>(null)
    val keySet = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            while (true) {
                device.value = deviceInfo.snapshot()
                keySet.value = gemini.hasKey()
                delay(10_000)
            }
        }
    }

    fun quick(id: String): String = when (id) {
        "youtube" -> apps.openByName("youtube")
        "music" -> youTube.openMusicApp()
        "camera" -> apps.openByName("camera")
        else -> apps.openByName("settings")
    }
}
