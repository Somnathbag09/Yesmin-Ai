package com.yesmin.ai.domain.engine

import com.yesmin.ai.android.AppLauncher
import com.yesmin.ai.android.YouTubeLauncher
import com.yesmin.ai.data.ai.GeminiProvider
import com.yesmin.ai.data.repo.MemoryRepository
import com.yesmin.ai.data.settings.SettingsRepository
import com.yesmin.ai.domain.ai.AiEvent
import com.yesmin.ai.domain.ai.ChatTurn
import com.yesmin.ai.domain.ai.GenConfig
import com.yesmin.ai.domain.ai.PromptBuilder
import com.yesmin.ai.domain.command.Command
import com.yesmin.ai.domain.command.CommandRouter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/** Shared brain for Chat and Voice: local phone commands first, otherwise Gemini. */
@Singleton
class AssistantEngine @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val gemini: GeminiProvider,
    private val memory: MemoryRepository,
    private val apps: AppLauncher,
    private val youTube: YouTubeLauncher
) {
    /** Returns the reply text if the input was a local command, else null (send to Gemini). */
    suspend fun tryLocalCommand(input: String): String? {
        val s = settingsRepo.current()
        return when (val cmd = CommandRouter.parse(input, s.assistantName)) {
            null -> null
            is Command.OpenApp -> apps.openByName(cmd.query)
            is Command.YouTubeSearch -> {
                settingsRepo.addRecentSearch(cmd.query)
                youTube.search(cmd.query)
            }
            is Command.Remember -> {
                if (!s.memoryEnabled) "Memory band hai. Settings me on karo."
                else if (memory.add(cmd.text)) "Theek hai, yaad rakh liya: ${cmd.text}"
                else "Ye sensitive lagta hai (password/OTP/card/key jaisa), isliye main isse save nahi karungi."
            }
        }
    }

    fun streamReply(history: List<ChatTurn>, voiceMode: Boolean = false): Flow<AiEvent> = flow {
        val s = settingsRepo.current()
        val memories = if (s.memoryEnabled) memory.observeAll().first().take(30).map { it.content } else emptyList()
        emitAll(
            gemini.streamChat(
                model = s.model,
                systemPrompt = PromptBuilder.system(s, memories, voiceMode),
                history = history.takeLast(30),
                config = GenConfig(s.temperature, s.maxTokens, s.streaming)
            )
        )
    }
}
