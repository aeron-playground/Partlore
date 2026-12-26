package dev.partlore.tools.content.rules

import dev.partlore.core.model.TermLinks
import dev.partlore.tools.content.diag.Diagnostics
import dev.partlore.tools.content.diag.Pos
import dev.partlore.tools.content.model.Content
import dev.partlore.tools.content.model.Glossary
import dev.partlore.tools.content.model.Gotcha
import dev.partlore.tools.content.model.Part
import dev.partlore.tools.content.model.Scalar
import dev.partlore.tools.content.model.Term
import dev.partlore.tools.content.ship.Mode
import dev.partlore.tools.content.ship.Shipping

/** glossary/terms.yaml, its sources, and the `[[links]]` gotchas make to it. */
object GlossaryRules {
    private const val TERMS = "glossary/terms.yaml"
    private const val SOURCES = "glossary/sources.yaml"

    // Search reads the body as it is, so marks inside a word would hide the gotcha.
    private val INSIDE_A_WORD = Regex("""[\p{L}\p{N}/_+-]\[\[|]][\p{L}\p{N}/_+-]""")

    fun check(content: Content, mode: Mode, d: Diagnostics) {
        val glossary = content.glossary
        glossary?.let { terms(it, d) }
        val linked = glossary?.terms.orEmpty()
        content.parts.forEach { part -> part.gotchas?.gotchas?.forEach { links(it, linked, d) } }
        content.parts.flatMap(::plainTexts).forEach { (pos, text) -> noLinks(pos, text, d) }
        // A draft glossary must not hide behind gotchas that already ship with links.
        if (mode == Mode.RELEASE && glossary != null && !Shipping.glossaryShips(glossary, mode)) {
            content.parts.filter { Shipping.gotchasShip(it, mode) }.mapNotNull { it.gotchas }
                .filter { file -> file.gotchas.any { TermLinks.linkTexts(it.body).isNotEmpty() } }
                .forEach { d.error(it.status.pos, "gotchas link to the glossary, but $TERMS isn't checked") }
        }
    }

    private fun terms(glossary: Glossary, d: Diagnostics) {
        reportDuplicates(glossary.terms, { it.id }, { it.pos }, "term", d)
        reportDuplicates(glossary.sources, { it.id }, { it.pos }, "source", d)
        sharedWords(glossary.terms, d)
        noLinks(glossary.status.pos, glossary.status.note, d)
        glossary.terms.forEach { term -> noLinks(term.pos, (listOf(term.term) + term.aliases).joinToString(), d) }
        glossary.terms.filter { hasMarks(it.definition) }.forEach {
            d.error(it.pos, "term ${it.id}: definitions can't hold [[links]] yet")
        }
        val sources = glossary.sources.associateBy { it.id }
        glossary.terms.flatMap { it.cites }.forEach { cite ->
            val source = sources[cite.source]
            if (source == null) {
                d.error(cite.pos, "source \"${cite.source}\" is not in $SOURCES")
            } else {
                CitationRules.placeProblem(source, cite)?.let { d.error(cite.pos, it) }
            }
        }
        glossary.status.against.filterNot { it in sources }.forEach {
            d.error(glossary.status.pos, "status: source \"$it\" is not in $SOURCES")
        }
    }

    // The app shows these as they are, so a link would appear as raw brackets.
    private fun plainTexts(part: Part): List<Pair<Pos, String?>> =
        listOf(part.at("name") to part.name, part.at("summary") to part.summary) +
            listOfNotNull(part.status, part.pins?.status, part.gotchas?.status).map { it.pos to it.note } +
            (part.specs + part.absoluteMax).flatMap { spec ->
                listOf(spec.condition, (spec.value as? Scalar.Text)?.value).map { spec.pos to it }
            } +
            part.i2c.map { it.pos to it.select } +
            part.pins?.pins.orEmpty().map { it.pos to it.note }

    private fun noLinks(pos: Pos, text: String?, d: Diagnostics) {
        if (text != null && hasMarks(text)) d.error(pos, "[[links]] only work in a gotcha's body")
    }

    private fun hasMarks(text: String): Boolean = "[[" in text || "]]" in text

    // A link must point to one term only, so no word may belong to two terms.
    private fun sharedWords(terms: List<Term>, d: Diagnostics) {
        terms.flatMap { term -> (listOf(term.term) + term.aliases).map { it.lowercase() to term } }
            .groupBy({ it.first }, { it.second })
            .forEach { (word, owners) ->
                val others = owners.distinctBy { it.id }
                if (others.size > 1) d.error(others[1].pos, "\"$word\" names both ${others[0].id} and ${others[1].id}")
            }
    }

    private fun links(gotcha: Gotcha, terms: List<Term>, d: Diagnostics) {
        if (hasMarks(gotcha.title)) {
            d.error(gotcha.pos, "gotcha ${gotcha.id}: links go in the body, not the title")
        }
        val rest = TermLinks.PATTERN.replace(gotcha.body, "")
        if (hasMarks(rest)) {
            d.error(gotcha.pos, "gotcha ${gotcha.id}: a \"[[\" or \"]]\" without its pair")
        }
        if (INSIDE_A_WORD.containsMatchIn(gotcha.body)) {
            d.error(gotcha.pos, "gotcha ${gotcha.id}: a link must be a whole word, or search can't find it")
        }
        TermLinks.linkTexts(gotcha.body).filter { text -> terms.none { it.matches(text) } }.forEach {
            d.error(gotcha.pos, "gotcha ${gotcha.id}: [[$it]] is not a term or alias in $TERMS")
        }
    }
}
