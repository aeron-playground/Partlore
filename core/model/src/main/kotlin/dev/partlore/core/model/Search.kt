package dev.partlore.core.model

/** What someone typed, as the words the app looks for. */
data class SearchQuery(val words: List<String>) {
    companion object {
        /** Prefixes of pin names: "gpio 34" means the pin GPIO34, and a plain 34 can mean any of them. */
        val PIN_PREFIXES: List<String> = listOf("gpio", "gp", "io", "d", "a")

        /** Offered when the box is empty. RealSearchTest proves each finds something in the real content. */
        val SUGGESTIONS: List<String> = listOf("esp32 gpio 34", "uno d4", "boot mode")

        private const val PIN_WORD = "pin"

        // Habits from web search. They name nothing, so a search that needs every word would fail.
        private val FILLER = setOf("pins", "pinout", "pinouts")
        private val PIN_NAME = Regex("(${PIN_PREFIXES.joinToString("|")})?[0-9]+")

        // A paste can be any size, and every word adds checks to each query.
        private const val MAX_WORDS = 6
        private const val MAX_WORD_LENGTH = 64
        private val SEPARATORS = Regex("[\\s\\p{Z}\\p{Cc}]+")

        fun parse(text: String): SearchQuery {
            val words = mutableListOf<String>()
            text.split(SEPARATORS).filter { it.isNotEmpty() }.forEach { raw ->
                // SQLite's LIKE ignores case for A to Z only: an Ω lowered to ω would stop matching.
                val word = raw.map { if (it in 'A'..'Z') it.lowercaseChar() else it }.joinToString("")
                val previous = words.lastOrNull()
                // "gpio 34" is the pin GPIO34.
                val pinNumber = isNumber(word) && previous in PIN_PREFIXES
                if (pinNumber) words[words.lastIndex] = previous + word else words += word
            }
            // "pin" is filler only before a pin name: "uno pin d4", but not "pin header".
            val named = words.filterIndexed { i, word ->
                !(word == PIN_WORD && words.getOrNull(i + 1)?.matches(PIN_NAME) == true)
            }
            val kept = named.filterNot { it in FILLER }.ifEmpty { named }
            return SearchQuery(kept.take(MAX_WORDS).map { it.take(MAX_WORD_LENGTH) })
        }

        fun isNumber(word: String): Boolean = word.isNotEmpty() && word.all { it in '0'..'9' }
    }
}

/** A part that matches every word. */
data class PartHit(
    val id: String,
    val name: String,
    val manufacturer: String,
    val kind: String,
    val level: VerificationLevel,
    val alias: String?, // Shown when the name and maker don't explain the match.
)

/** A pin named by one word. */
data class PinHit(
    val partId: String,
    val partName: String,
    val pinId: String,
    val label: String, // The name that matched.
    val otherNames: List<String>,
    val exact: Boolean, // The whole name matched, not just part of it.
)

data class GotchaHit(
    val partId: String,
    val partName: String,
    val id: String,
    val title: String,
    val severity: Severity,
)

/** What one search found. Each list is cut at the same length. */
data class SearchResults(
    val parts: List<PartHit> = emptyList(),
    val pins: List<PinHit> = emptyList(),
    val gotchas: List<GotchaHit> = emptyList(),
    val more: Boolean = false, // The pack may hold more than the lists show.
) {
    val isEmpty: Boolean get() = parts.isEmpty() && pins.isEmpty() && gotchas.isEmpty()
}
