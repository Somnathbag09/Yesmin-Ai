package com.yesmin.ai

import com.yesmin.ai.data.ai.buildGeminiBody
import com.yesmin.ai.data.ai.mapHttpError
import com.yesmin.ai.data.ai.parseGeminiText
import com.yesmin.ai.domain.ai.AiError
import com.yesmin.ai.domain.ai.ChatRole
import com.yesmin.ai.domain.ai.ChatTurn
import com.yesmin.ai.domain.ai.GenConfig
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiParsingTest {
    @Test fun parsesSseChunk() {
        val j = """{"candidates":[{"content":{"parts":[{"text":"Hello "},{"text":"there"}]}}]}"""
        assertEquals("Hello there", parseGeminiText(j))
    }
    @Test fun emptyOnGarbage() = assertEquals("", parseGeminiText("not json"))
    @Test fun emptyWhenNoCandidates() = assertEquals("", parseGeminiText("""{"promptFeedback":{"blockReason":"SAFETY"}}"""))

    @Test fun httpErrorMapping() {
        assertEquals(AiError.QuotaExceeded, mapHttpError(429, "", "m"))
        assertEquals(AiError.Unauthorized, mapHttpError(403, "", "m"))
        assertEquals(AiError.Unauthorized, mapHttpError(400, "API key not valid", "m"))
        assertEquals(AiError.ModelUnavailable("x"), mapHttpError(404, "", "x"))
        assertTrue(mapHttpError(500, "boom", "m") is AiError.Unknown)
    }

    @Test fun requestBodyShape() {
        val body = buildGeminiBody(
            "sys",
            listOf(ChatTurn(ChatRole.USER, "hi"), ChatTurn(ChatRole.ASSISTANT, "hello"), ChatTurn(ChatRole.SYSTEM, "ignored")),
            GenConfig(0.5f, 256, true)
        )
        val o = JSONObject(body)
        assertEquals(2, o.getJSONArray("contents").length())
        assertEquals("model", o.getJSONArray("contents").getJSONObject(1).getString("role"))
        assertEquals(256, o.getJSONObject("generationConfig").getInt("maxOutputTokens"))
        assertEquals("sys", o.getJSONObject("systemInstruction").getJSONArray("parts").getJSONObject(0).getString("text"))
    }
}
