package dev.partlore.core.model

/** A glossary word and its short definition; [sources] holds only the sources its [cites] use. */
data class GlossaryTerm(
    val id: String,
    val name: String,
    val aliases: List<String>,
    val definition: String,
    val cites: List<Cite>,
    val sources: List<SourceItem>,
) {
    /** True when [text] is the name or an alias, ignoring case. */
    fun matches(text: String): Boolean =
        name.equals(text, ignoreCase = true) || aliases.any { it.equals(text, ignoreCase = true) }
}

/** The term a `[[text]]` link points to, or null. */
fun List<GlossaryTerm>.termFor(text: String): GlossaryTerm? = firstOrNull { it.matches(text) }

/** A run of gotcha text: plain words, or a glossary link. */
sealed interface TextPiece {
    data class Plain(val text: String) : TextPiece

    data class Link(val text: String) : TextPiece
}

/** `[[text]]` marks a glossary word in a gotcha body. The validator and the app both read it here. */
object TermLinks {
    val PATTERN: Regex = Regex("""\[\[([^\[\]]+)]]""")

    fun pieces(text: String): List<TextPiece> = buildList {
        var start = 0
        PATTERN.findAll(text).forEach { match ->
            if (match.range.first > start) add(TextPiece.Plain(text.substring(start, match.range.first)))
            add(TextPiece.Link(match.groupValues[1]))
            start = match.range.last + 1
        }
        if (start < text.length) add(TextPiece.Plain(text.substring(start)))
    }

    fun linkTexts(text: String): List<String> = PATTERN.findAll(text).map { it.groupValues[1] }.toList()

    /** The text with each link's brackets removed. */
    fun plain(text: String): String = PATTERN.replace(text) { it.groupValues[1] }
}
