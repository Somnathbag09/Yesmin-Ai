package com.yesmin.ai.data.ai

import com.yesmin.ai.data.secure.SecureStore
import com.yesmin.ai.domain.ai.AiError
import com.yesmin.ai.domain.ai.AiEvent
import com.yesmin.ai.domain.ai.AiException
import com.yesmin.ai.domain.ai.AiProvider
import com.yesmin.ai.domain.ai.ChatTurn
import com.yesmin.ai.domain.ai.GenConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiProvider @Inject constructor(
    private val secure: SecureStore
) : AiProvider {

    override val id = "gemini"
    override val displayName = "Google Gemini"
    private val base = "https://generativelanguage.googleapis.com/v1beta"

    private fun key(): String? = secure.get(SecureStore.GEMINI_API_KEY)?.takeIf { it.isNotBlank() }

    suspend fun hasKey(): Boolean = withContext(Dispatchers.IO) { key() != null }
    suspend fun saveKey(k: String) = withContext(Dispatchers.IO) { secure.put(SecureStore.GEMINI_API_KEY, k.trim()) }
    suspend fun removeKey() = withContext(Dispatchers.IO) { secure.remove(SecureStore.GEMINI_API_KEY) }

    private fun open(url: String, method: String, apiKey: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 15_000
        c.readTimeout = 90_000
        // Key is sent in a header, never in the URL, so it cannot leak into logs.
        c.setRequestProperty("x-goog-api-key", apiKey)
        c.setRequestProperty("Content-Type", "application/json")
        return c
    }

    private fun wrap(e: Throwable): AiException = when (e) {
        is AiException -> e
        is IOException -> AiException(AiError.Network)
        else -> AiException(AiError.Unknown(e.message ?: "Unknown error"))
    }

    private fun <T> Result<T>.wrapErrors(): Result<T> =
        fold({ Result.success(it) }, { Result.failure(wrap(it)) })

    override suspend fun listModels(): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val k = key() ?: throw AiException(AiError.MissingApiKey)
            val c = open("$base/models?pageSize=100", "GET", k)
            try {
                val code = c.responseCode
                if (code !in 200..299) {
                    val err = c.errorStream?.bufferedReader()?.readText().orEmpty()
                    throw AiException(mapHttpError(code, err, null))
                }
                val arr = JSONObject(c.inputStream.bufferedReader().readText())
                    .optJSONArray("models") ?: JSONArray()
                val out = ArrayList<String>()
                for (i in 0 until arr.length()) {
                    val m = arr.getJSONObject(i)
                    val methods = m.optJSONArray("supportedGenerationMethods") ?: continue
                    var ok = false
                    for (j in 0 until methods.length()) if (methods.getString(j) == "generateContent") ok = true
                    if (ok) out.add(m.getString("name").removePrefix("models/"))
                }
                out.sorted()
            } finally {
                c.disconnect()
            }
        }.wrapErrors()
    }

    override suspend fun testConnection(): Result<Unit> = listModels().map { }

    override fun streamChat(
        model: String,
        systemPrompt: String,
        history: List<ChatTurn>,
        config: GenConfig
    ): Flow<AiEvent> = callbackFlow {
        if (!MODEL_NAME_REGEX.matches(model)) {
            trySend(AiEvent.Failed(AiError.ModelUnavailable(model)))
            close()
            return@callbackFlow
        }
        var conn: HttpURLConnection? = null
        val job = launch(Dispatchers.IO) {
            try {
                val k = key()
                if (k == null) {
                    trySend(AiEvent.Failed(AiError.MissingApiKey))
                    return@launch
                }
                val streaming = config.streaming
                val url = if (streaming) "$base/models/$model:streamGenerateContent?alt=sse"
                else "$base/models/$model:generateContent"
                val c = open(url, "POST", k)
                conn = c
                c.doOutput = true
                c.outputStream.use { it.write(buildGeminiBody(systemPrompt, history, config).toByteArray()) }
                val code = c.responseCode
                if (code !in 200..299) {
                    val err = c.errorStream?.bufferedReader()?.readText().orEmpty()
                    trySend(AiEvent.Failed(mapHttpError(code, err, model)))
                    return@launch
                }
                var gotText = false
                if (streaming) {
                    c.inputStream.bufferedReader().useLines { lines ->
                        for (line in lines) {
                            if (!line.startsWith("data:")) continue
                            val text = parseGeminiText(line.removePrefix("data:").trim())
                            if (text.isNotEmpty()) { gotText = true; trySend(AiEvent.Token(text)) }
                        }
                    }
                } else {
                    val text = parseGeminiText(c.inputStream.bufferedReader().readText())
                    if (text.isNotEmpty()) { gotText = true; trySend(AiEvent.Token(text)) }
                }
                if (gotText) trySend(AiEvent.Done)
                else trySend(AiEvent.Failed(AiError.Unknown("Gemini ne koi reply nahi diya (safety filter ya empty response).")))
            } catch (e: IOException) {
                if (isActive) trySend(AiEvent.Failed(AiError.Network))
            } catch (e: Exception) {
                if (isActive) trySend(AiEvent.Failed(AiError.Unknown(e.message ?: "Unknown error")))
            } finally {
                close()
            }
        }
        awaitClose {
            conn?.disconnect()
            job.cancel()
        }
    }
}
