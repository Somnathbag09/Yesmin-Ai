package com.yesmin.ai.domain.command

sealed interface Command {
    data class OpenApp(val query: String) : Command
    data class YouTubeSearch(val query: String) : Command
    data class Remember(val text: String) : Command
}

/** Turns spoken/typed phrases into local phone actions. Returns null for normal conversation. */
object CommandRouter {
    private val rememberRe = Regex(
        """^(?:remember(?:\s+that)?|yaad\s+rakho(?:\s+ki)?|yaad\s+rakhna(?:\s+ki)?)\s*[:,-]?\s+(.+)$""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val ytA = Regex("""^youtube\s+(?:par|pe|me|mein)\s+(.+?)\s+(?:search\s+karo|chalao|play\s+karo|dhundo|dikhao)$""")
    private val ytB = Regex("""^(?:play|search)\s+(.+?)\s+on\s+youtube$""")
    private val ytC = Regex("""^(.+?)\s+(?:ka\s+gana|ke\s+gane|ka\s+song|ke\s+songs)\s+(?:chalao|play\s+karo|bajao|sunao)$""")
    private val ytD = Regex("""^(.+?)\s+(?:songs?|gane|gana)\s+(?:play\s+karo|chalao|bajao)$""")
    private val openA = Regex("""^(?:open|launch)\s+(.+)$""")
    private val openB = Regex("""^(.+?)\s+(?:kholo|khol\s+do|khol\s+de|open\s+karo|open\s+kar\s+do|chalu\s+karo|launch\s+karo)$""")

    private fun clean(input: String, assistantName: String): String {
        val t = input.trim().trimEnd('.', '!', '?', '।').trim()
        val prefix = Regex(
            "^(?:hey\\s+|hi\\s+|ok\\s+)?(?:yesmin|${Regex.escape(assistantName.lowercase())})\\s*[,:\\-]?\\s+",
            RegexOption.IGNORE_CASE
        )
        return prefix.replace(t, "").trim()
    }

    fun parse(input: String, assistantName: String = "Yesmin"): Command? {
        val original = clean(input, assistantName)
        if (original.isEmpty()) return null

        rememberRe.find(original)?.let { return Command.Remember(it.groupValues[1].trim()) }

        val t = original.lowercase()
        for (re in listOf(ytA, ytB)) {
            re.find(t)?.let { return Command.YouTubeSearch(it.groupValues[1].trim()) }
        }
        ytC.find(t)?.let { return Command.YouTubeSearch(it.groupValues[1].trim() + " songs") }
        ytD.find(t)?.let {
            val w = if (t.contains("gane") || t.contains("gana")) "songs" else "songs"
            return Command.YouTubeSearch(it.groupValues[1].trim() + " " + w)
        }
        for (re in listOf(openA, openB)) {
            val q = re.find(t)?.groupValues?.get(1)?.trim() ?: continue
            if (q.isNotEmpty() && q.split(" ").size <= 4) return Command.OpenApp(q)
        }
        return null
    }
}
