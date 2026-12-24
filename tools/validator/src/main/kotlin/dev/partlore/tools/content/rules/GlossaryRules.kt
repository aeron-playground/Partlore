package dev.partlore.tools.content.rules

import dev.partlore.core.model.TermLinks
import dev.partlore.tools.content.diag.Diagnostics
import dev.partlore.tools.content.model.Content
import dev.partlore.tools.content.model.Glossary
import dev.partlore.tools.content.model.Gotcha
import dev.partlore.tools.content.model.Term
import dev.partlore.tools.content.ship.Mode
import dev.partlore.tools.content.ship.Shipping

/** glossary/terms.yaml, its sources, and the `[[links]]` gotchas make to it. */
object GlossaryRules {
    private const val TERMS = "glossary/terms.yaml"
    private const val SOURCES = "glossary/sources.yaml"

    fun check(content: Content, mode: Mode, d: Diagnostics) {
        val glossary = content.glossary
        glossary?.let { terms(it, d) }
        val linked = glossary?.terms.orEmpty()
        content.parts.forEach { part -> part.gotchas?.gotchas?.forEach { links(it, linked, d) } }
        // A draft glossary must not hide behind gotchas that already ship with links.
        if (mode == Mode.RELEASE && glossary != null && !Shipping.glossaryShips(glossary, mode)) {
            content.parts.filter { Shipping.gotchasShip(it, mode) }.mapNotNull { it.gotchas }
                .filter { file -> file.gotchas.any { TermLinks.linkTexts(it.body).isNotEmpty() } }
                .forEach { d.error(it.status.pos, "gotchas link to the glossary, but $TERMS isn't checked yet") }
        }
    }

    private fun terms(glossary: Glossary, d: Diagnostics) {
        reportDuplicates(glossary.terms, { it.id }, { it.pos }, "term", d)
        reportDuplicates(glossary.sources, { it.id }, { it.pos }, "source", d)
        sharedWords(glossary.terms, d)
        glossary.terms.filter { "[[" in it.definition || "]]" in it.definition }.forEach {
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
        if ("[[" in gotcha.title || "]]" in gotcha.title) {
            d.error(gotcha.pos, "gotcha ${gotcha.id}: links go in the body, not the title")
        }
        val rest = TermLinks.PATTERN.replace(gotcha.body, "")
        if ("[[" in rest ||
            "]]" in rest
        ) {
            d.error(gotcha.pos, "gotcha ${gotcha.id}: a \"[[\" or \"]]\" without its pair")
        }
        TermLinks.linkTexts(gotcha.body).filter { text -> terms.none { it.matches(text) } }.forEach {
            d.error(gotcha.pos, "gotcha ${gotcha.id}: [[$it]] is not a term or alias in $TERMS")
        }
    }
}
