package com.yesmin.ai.domain.ai

object Locales {
    val languages = listOf(
        "auto" to "Auto",
        "hinglish" to "Hinglish",
        "hi" to "हिन्दी",
        "en" to "English",
        "bn" to "বাংলা"
    )

    /** BCP-47 tag for speech recognition / TTS, or null to let the device decide. */
    fun speechLocale(language: String): String? = when (language) {
        "hi" -> "hi-IN"
        "en", "hinglish" -> "en-IN"
        "bn" -> "bn-IN"
        else -> null
    }

    /** Picks a TTS locale from the script of the text itself. */
    fun detectFromText(text: String): String {
        for (ch in text) {
            when (ch.code) {
                in 0x0900..0x097F -> return "hi-IN"
                in 0x0980..0x09FF -> return "bn-IN"
            }
        }
        return "en-IN"
    }
}
