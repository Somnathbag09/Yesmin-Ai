package com.yesmin.ai.domain.ai

import kotlinx.coroutines.flow.Flow

object AssistantDefaults {
    const val NAME = "Yesmin"
    const val DEFAULT_PROVIDER_ID = "gemini"
}

enum class ChatRole { USER, ASSISTANT, SYSTEM }

data class ChatTurn(val role: ChatRole, val text: String)

data class GenConfig(
    val temperature: Float = 0.8f,
    val maxOutputTokens: Int = 1024,
    val streaming: Boolean = true
)

/** Typed failures so the UI can show real, specific errors (never a fake reply). */
sealed interface AiError {
    data object MissingApiKey : AiError
    data object Unauthorized : AiError
    data object QuotaExceeded : AiError
    data object Network : AiError
    data class ModelUnavailable(val model: String) : AiError
    data class Unknown(val message: String) : AiError
}

class AiException(val error: AiError) : Exception(error.toString())

sealed interface AiEvent {
    data class Token(val text: String) : AiEvent
    data object Done : AiEvent
    data class Failed(val error: AiError) : AiEvent
}

/** Every AI backend (Gemini first; OpenAI, Groq, etc. later) implements this. */
interface AiProvider {
    val id: String
    val displayName: String
    suspend fun listModels(): Result<List<String>>
    suspend fun testConnection(): Result<Unit>
    fun streamChat(
        model: String,
        systemPrompt: String,
        history: List<ChatTurn>,
        config: GenConfig
    ): Flow<AiEvent>
}

fun AiError.userMessage(): String = when (this) {
    AiError.MissingApiKey -> "Gemini API key nahi mili. Settings → AI Brain me key daal kar Save karo."
    AiError.Unauthorized -> "API key galat hai ya permission nahi hai. Key dobara check karo."
    AiError.QuotaExceeded -> "Gemini ka quota/limit khatam ho gaya. Thodi der baad try karo."
    AiError.Network -> "Internet connection me problem hai. Network check karke dobara try karo."
    is AiError.ModelUnavailable -> "Model '$model' available nahi hai. Settings me dusra model choose karo."
    is AiError.Unknown -> message
}
