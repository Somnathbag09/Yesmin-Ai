package com.yesmin.ai.android

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.yesmin.ai.domain.ai.Locales
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** Speech-to-text (SpeechRecognizer) and text-to-speech (Android TTS). Only listens after an explicit tap. */
@Singleton
class VoiceManager @Inject constructor(@ApplicationContext private val ctx: Context) {
    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeak: (() -> Unit)? = null
    private var doneCallback: (() -> Unit)? = null

    private val _level = MutableStateFlow(0f)
    val level: StateFlow<Float> = _level.asStateFlow()
    private val _listening = MutableStateFlow(false)
    val listening: StateFlow<Boolean> = _listening.asStateFlow()
    private val _speaking = MutableStateFlow(false)
    val speaking: StateFlow<Boolean> = _speaking.asStateFlow()

    fun recognitionAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(ctx)

    fun startListening(
        localeTag: String?,
        onPartialText: (String) -> Unit,
        onFinalText: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        main.post {
            stopSpeakingInternal()
            recognizer?.destroy()
            val r = SpeechRecognizer.createSpeechRecognizer(ctx)
            recognizer = r
            r.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { _listening.value = true }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) { _level.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f) }
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { _listening.value = false; _level.value = 0f }
                override fun onError(error: Int) {
                    _listening.value = false; _level.value = 0f
                    onFailure(describe(error))
                }
                override fun onResults(results: Bundle?) {
                    _listening.value = false; _level.value = 0f
                    val t = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (t.isBlank()) onFailure("Kuch sunai nahi diya.") else onFinalText(t)
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let(onPartialText)
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                if (localeTag != null) putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            }
            r.startListening(i)
        }
    }

    fun stopListening() {
        main.post {
            recognizer?.destroy()
            recognizer = null
            _listening.value = false
            _level.value = 0f
        }
    }

    fun speak(text: String, localeTag: String?, rate: Float, onDone: () -> Unit = {}) {
        main.post {
            ensureTts {
                val t = tts ?: return@ensureTts
                val loc = Locale.forLanguageTag(localeTag ?: Locales.detectFromText(text))
                val r = t.setLanguage(loc)
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    t.setLanguage(Locale.getDefault())
                }
                t.setSpeechRate(rate)
                doneCallback = onDone
                _speaking.value = true
                t.speak(cleanForSpeech(text), TextToSpeech.QUEUE_FLUSH, null, "yesmin-utt")
            }
        }
    }

    fun stopSpeaking() { main.post { stopSpeakingInternal() } }

    private fun stopSpeakingInternal() {
        tts?.stop()
        _speaking.value = false
        doneCallback = null
    }

    private fun ensureTts(then: () -> Unit) {
        if (ttsReady) { then(); return }
        pendingSpeak = then
        if (tts == null) {
            tts = TextToSpeech(ctx) { status ->
                main.post {
                    if (status == TextToSpeech.SUCCESS) {
                        ttsReady = true
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {}
                            override fun onDone(utteranceId: String?) { finished() }
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) { finished() }
                        })
                        pendingSpeak?.invoke()
                    } else {
                        _speaking.value = false
                    }
                    pendingSpeak = null
                }
            }
        }
    }

    private fun finished() {
        main.post {
            _speaking.value = false
            val cb = doneCallback
            doneCallback = null
            cb?.invoke()
        }
    }

    private fun cleanForSpeech(s: String) = s.replace(Regex("[*#`_>]"), "").replace(Regex("\\s+"), " ").trim()

    private fun describe(code: Int) = when (code) {
        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Kuch sunai nahi diya. Dobara bolo."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech recognition ke liye network problem."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission chahiye."
        SpeechRecognizer.ERROR_AUDIO -> "Audio record me problem."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy hai, thodi der baad try karo."
        else -> "Speech recognition error ($code)."
    }
}
