package dev.partlore.tools.content.load

import dev.partlore.tools.content.model.Glossary
import dev.partlore.tools.content.model.Term
import tools.jackson.databind.JsonNode

internal fun mapGlossary(terms: JsonNode, termsFile: String, sources: JsonNode, sourcesFile: String): Glossary =
    Glossary(
        status = mapStatus(terms.get("status"), termsFile),
        terms =
        terms.items("terms").map { t ->
            Term(
                id = t.text("id"),
                term = t.text("term"),
                aliases = t.texts("aliases"),
                definition = t.text("definition"),
                cites = t.items("cites").map { mapCite(it, termsFile) },
                pos = t.pos(termsFile),
            )
        },
        sources = mapSources(sources, sourcesFile),
    )
