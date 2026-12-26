package dev.partlore.tools.packer

import dev.partlore.tools.content.model.Glossary

/** Terms keep the author's order of aliases and cites through seq. */
internal fun Rows.glossary(glossary: Glossary) {
    glossary.terms.forEach { term ->
        insert("term", listOf(term.id, term.term, term.definition))
        term.aliases.forEachIndexed { seq, alias -> insert("term_alias", listOf(term.id, seq, alias)) }
        term.cites.forEachIndexed { seq, c -> insert("term_cite", listOf(term.id, seq) + cite(c)) }
    }
    glossary.sources.forEach { s ->
        insert(
            "term_source",
            listOf(s.id, s.type, s.title, s.publisher, s.url, s.version, s.retrieved, s.sha256, s.license),
        )
    }
}
