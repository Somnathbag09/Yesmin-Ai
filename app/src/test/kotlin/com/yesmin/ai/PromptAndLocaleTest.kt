package com.yesmin.ai

import com.yesmin.ai.data.settings.AppSettings
import com.yesmin.ai.domain.ai.Locales
import com.yesmin.ai.domain.ai.PromptBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptAndLocaleTest {
    @Test fun promptUsesAssistantNameAndMemory() {
        val p = PromptBuilder.system(AppSettings(assistantName = "Riya"), listOf("likes tea"), false)
        assertTrue(p.contains("You are Riya"))
        assertTrue(p.contains("likes tea"))
        assertFalse(p.contains("Yesmin"))
    }
    @Test fun voiceModeIsShort() = assertTrue(PromptBuilder.system(AppSettings(), emptyList(), true).contains("speaking aloud"))
    @Test fun neverClaimsHuman() = assertTrue(PromptBuilder.system(AppSettings(), emptyList(), false).contains("Never claim to be a human"))

    @Test fun localeMapping() {
        assertEquals("hi-IN", Locales.speechLocale("hi"))
        assertEquals("en-IN", Locales.speechLocale("hinglish"))
        assertEquals(null, Locales.speechLocale("auto"))
    }
    @Test fun scriptDetection() {
        assertEquals("hi-IN", Locales.detectFromText("नमस्ते"))
        assertEquals("bn-IN", Locales.detectFromText("আমি ভালো আছি"))
        assertEquals("en-IN", Locales.detectFromText("hello"))
    }
}
