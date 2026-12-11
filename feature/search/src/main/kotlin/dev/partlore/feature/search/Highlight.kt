package dev.partlore.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import dev.partlore.core.designsystem.components.plMatchStyle

/** Where [words] appear in [text], whatever the case, as sorted ranges that don't touch. */
internal fun matchRanges(text: String, words: List<String>): List<IntRange> {
    val merged = mutableListOf<IntRange>()
    words.flatMap { occurrences(text, it) }.sortedBy { it.first }.forEach { hit ->
        val last = merged.lastOrNull()
        if (last != null && hit.first <= last.last + 1) {
            merged[merged.lastIndex] = last.first..maxOf(last.last, hit.last)
        } else {
            merged += hit
        }
    }
    return merged
}

private fun occurrences(text: String, word: String): List<IntRange> = buildList {
    var at = text.indexOf(word, ignoreCase = true)
    while (at >= 0) {
        add(at until at + word.length)
        at = text.indexOf(word, at + 1, ignoreCase = true)
    }
}

/** [text] with the letters that matched picked out. */
@Composable
internal fun highlighted(text: String, words: List<String>): AnnotatedString {
    val style = plMatchStyle()
    return remember(text, words, style) {
        buildAnnotatedString {
            append(text)
            matchRanges(text, words).forEach { addStyle(style, it.first, it.last + 1) }
        }
    }
}
