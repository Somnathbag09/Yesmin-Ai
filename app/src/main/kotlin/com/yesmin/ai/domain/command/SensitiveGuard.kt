package com.yesmin.ai.domain.command

/** Blocks obviously sensitive text from being saved to memory. */
object SensitiveGuard {
    private val pattern = Regex(
        """(password|passcode|\botp\b|\bpin\b|\bcvv\b|api[\s_-]?key|secret|aadhaar|aadhar|card\s*number|\bssn\b|\b\d{12,19}\b)""",
        RegexOption.IGNORE_CASE
    )

    fun looksSensitive(text: String): Boolean = pattern.containsMatchIn(text)
}
