package dev.partlore.core.content

import androidx.sqlite.SQLiteConnection
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.model.SourceItem

/** Glossary terms A to Z, each with its aliases, cites and only the sources those cites use. */
internal class GlossaryQueries(private val db: SQLiteConnection) {
    fun all(): List<GlossaryTerm> {
        val aliases =
            db.query("SELECT term_id, alias FROM term_alias ORDER BY term_id, seq") { it.text() to it.text() }
                .groupBy({ it.first }, { it.second })
        val cites =
            db.query("SELECT term_id, source_id, page, section, ref FROM term_cite ORDER BY term_id, seq") {
                it.text() to it.cite()
            }.groupBy({ it.first }, { it.second })
        val sources =
            db.query("SELECT id, type, title, publisher, url, version, retrieved, license FROM term_source") {
                SourceItem(it.text(), it.text(), it.text(), it.text(), it.text(), it.textOrNull(), it.text(), it.text())
            }.associateBy { it.id }
        return db.query("SELECT id, name, definition FROM term ORDER BY name COLLATE NOCASE") { row ->
            Triple(row.text(), row.text(), row.text())
        }.map { (id, name, definition) ->
            val termCites = cites[id].orEmpty()
            val used = termCites.map { it.sourceId }.distinct().mapNotNull { sources[it] }
            GlossaryTerm(id, name, aliases[id].orEmpty(), definition, termCites, used)
        }
    }
}
