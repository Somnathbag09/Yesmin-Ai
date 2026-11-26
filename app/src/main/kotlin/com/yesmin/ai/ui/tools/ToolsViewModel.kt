package com.yesmin.ai.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.android.AppLauncher
import com.yesmin.ai.android.DeviceInfo
import com.yesmin.ai.android.DeviceSnapshot
import com.yesmin.ai.android.InstalledApp
import com.yesmin.ai.android.YouTubeLauncher
import com.yesmin.ai.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ToolsViewModel @Inject constructor(
    private val apps: AppLauncher,
    private val youTube: YouTubeLauncher,
    private val deviceInfo: DeviceInfo,
    private val settingsRepo: SettingsRepository
) : ViewModel() {
    val installed = MutableStateFlow<List<InstalledApp>>(emptyList())
    val device = MutableStateFlow<DeviceSnapshot?>(null)
    val recents: StateFlow<List<String>> =
        settingsRepo.recentSearches.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            installed.value = withContext(Dispatchers.IO) { apps.listApps() }
            device.value = deviceInfo.snapshot()
        }
    }

    fun launch(pkg: String): String = if (apps.launch(pkg)) "Khol diya" else "App nahi khul paya"
    fun appInfo(pkg: String) = apps.openAppInfo(pkg)

    fun searchYouTube(q: String): String {
        viewModelScope.launch { settingsRepo.addRecentSearch(q) }
        return youTube.search(q)
    }

    fun openMusic(): String = youTube.openMusicApp()
}
