package com.yesmin.ai.data.ai

import com.yesmin.ai.domain.ai.AiError
import com.yesmin.ai.domain.ai.ChatRole
import com.yesmin.ai.domain.ai.ChatTurn
import com.yesmin.ai.domain.ai.GenConfig
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Extracts concatenated text from one Gemini response (or one SSE chunk). */
internal fun parseGeminiText(json: String): String {
    return try {
        val parts = JSONObject(json).optJSONArray("candidates")
            ?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
            ?: return ""
        buildString {
            for (i in 0 until parts.length()) append(parts.getJSONObject(i).optString("text", ""))
        }
    } catch (e: JSONException) {
        ""
    }
}

internal fun mapHttpError(code: Int, body: String, model: String?): AiError = when {
    code == 429 -> AiError.QuotaExceeded
    code == 401 || code == 403 -> AiError.Unauthorized
    code == 400 && body.contains("API key", ignoreCase = true) -> AiError.Unauthorized
    code == 404 -> AiError.ModelUnavailable(model ?: "unknown")
    else -> AiError.Unknown("Gemini error HTTP $code: ${body.take(200)}")
}

internal fun buildGeminiBody(system: String, history: List<ChatTurn>, config: GenConfig): String {
    val contents = JSONArray()
    history.filter { it.role != ChatRole.SYSTEM && it.text.isNotBlank() }.forEach { turn ->
        contents.put(
            JSONObject()
                .put("role", if (turn.role == ChatRole.USER) "user" else "model")
                .put("parts", JSONArray().put(JSONObject().put("text", turn.text)))
        )
    }
    return JSONObject()
        .put(
            "systemInstruction",
            JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system)))
        )
        .put("contents", contents)
        .put(
            "generationConfig",
            JSONObject()
                .put("temperature", config.temperature.toDouble())
                .put("maxOutputTokens", config.maxOutputTokens)
        )
        .toString()
}

internal val MODEL_NAME_REGEX = Regex("^[A-Za-z0-9._-]{1,80}$")
