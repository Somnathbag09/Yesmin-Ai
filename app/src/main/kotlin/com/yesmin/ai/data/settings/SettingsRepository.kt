package com.yesmin.ai.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "yesmin_settings")

data class AppSettings(
    val assistantName: String = "Yesmin",
    val userName: String = "",
    val language: String = "auto",      // auto | hinglish | hi | en | bn
    val style: String = "companion",    // companion | friendly | professional
    val model: String = "gemini-2.5-flash",
    val temperature: Float = 0.8f,
    val maxTokens: Int = 1024,
    val streaming: Boolean = true,
    val memoryEnabled: Boolean = true,
    val speakReplies: Boolean = true,
    val speechRate: Float = 1.0f,
    val adultAgeConfirmed: Boolean = false,
    val adultModeEnabled: Boolean = false
)

object SettingsKeys {
    val ASSISTANT_NAME = stringPreferencesKey("assistant_name")
    val USER_NAME = stringPreferencesKey("user_name")
    val LANGUAGE = stringPreferencesKey("language")
    val STYLE = stringPreferencesKey("style")
    val MODEL = stringPreferencesKey("model")
    val TEMPERATURE = floatPreferencesKey("temperature")
    val MAX_TOKENS = intPreferencesKey("max_tokens")
    val STREAMING = booleanPreferencesKey("streaming")
    val MEMORY_ENABLED = booleanPreferencesKey("memory_enabled")
    val SPEAK_REPLIES = booleanPreferencesKey("speak_replies")
    val SPEECH_RATE = floatPreferencesKey("speech_rate")
    val ADULT_AGE_CONFIRMED = booleanPreferencesKey("adult_age_confirmed")
    val ADULT_MODE_ENABLED = booleanPreferencesKey("adult_mode_enabled")
    val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
}

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val d = AppSettings()

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            assistantName = p[SettingsKeys.ASSISTANT_NAME] ?: d.assistantName,
            userName = p[SettingsKeys.USER_NAME] ?: d.userName,
            language = p[SettingsKeys.LANGUAGE] ?: d.language,
            style = p[SettingsKeys.STYLE] ?: d.style,
            model = p[SettingsKeys.MODEL] ?: d.model,
            temperature = p[SettingsKeys.TEMPERATURE] ?: d.temperature,
            maxTokens = p[SettingsKeys.MAX_TOKENS] ?: d.maxTokens,
            streaming = p[SettingsKeys.STREAMING] ?: d.streaming,
            memoryEnabled = p[SettingsKeys.MEMORY_ENABLED] ?: d.memoryEnabled,
            speakReplies = p[SettingsKeys.SPEAK_REPLIES] ?: d.speakReplies,
            speechRate = p[SettingsKeys.SPEECH_RATE] ?: d.speechRate,
            adultAgeConfirmed = p[SettingsKeys.ADULT_AGE_CONFIRMED] ?: d.adultAgeConfirmed,
            adultModeEnabled = p[SettingsKeys.ADULT_MODE_ENABLED] ?: d.adultModeEnabled
        )
    }

    suspend fun current(): AppSettings = settings.first()

    suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }

    suspend fun resetAssistantName() {
        context.dataStore.edit { it.remove(SettingsKeys.ASSISTANT_NAME) }
    }

    val recentSearches: Flow<List<String>> = context.dataStore.data.map { p ->
        (p[SettingsKeys.RECENT_SEARCHES] ?: "").split("\n").filter { it.isNotBlank() }
    }

    suspend fun addRecentSearch(q: String) {
        val clean = q.trim().replace("\n", " ")
        if (clean.isEmpty()) return
        context.dataStore.edit { p ->
            val list = (p[SettingsKeys.RECENT_SEARCHES] ?: "").split("\n").filter { it.isNotBlank() }
            val updated = (listOf(clean) + list.filter { !it.equals(clean, true) }).take(10)
            p[SettingsKeys.RECENT_SEARCHES] = updated.joinToString("\n")
        }
    }
}
