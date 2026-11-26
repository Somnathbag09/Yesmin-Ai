package com.yesmin.ai

import com.yesmin.ai.domain.ai.AssistantDefaults
import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantDefaultsTest {
    @Test fun defaultNameIsYesmin() = assertEquals("Yesmin", AssistantDefaults.NAME)
    @Test fun defaultProviderIsGemini() = assertEquals("gemini", AssistantDefaults.DEFAULT_PROVIDER_ID)
}
