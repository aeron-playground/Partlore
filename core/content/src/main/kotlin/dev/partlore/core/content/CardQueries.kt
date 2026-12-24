package dev.partlore.core.content

import androidx.sqlite.SQLiteConnection
import dev.partlore.core.model.PartCard
import dev.partlore.core.model.Tag
import dev.partlore.core.model.VerificationLevel

/** Part cards for list pages: name, kind, tags and the level of the part's least checked file. */
internal class CardQueries(private val db: SQLiteConnection) {
    /** Cards for [ids] in that order. IDs the pack doesn't have are skipped. */
    fun byIds(ids: List<String>): List<PartCard> {
        if (ids.isEmpty()) return emptyList()
        val byId = where("id IN (${ids.joinToString { "?" }})", ids).associateBy { it.id }
        return ids.distinct().mapNotNull { byId[it] }
    }

    /**
     * Part cards matching [where] (SQL over the `part` table), A–Z, with tags and the level of their
     * least checked file.
     * The parts are picked and sorted first; status and tags are then looked up for those parts only,
     * so a screen that shows 12 cards never reads the statuses or tags of the whole pack.
     */
    fun where(where: String, args: List<String> = emptyList(), limit: Int = Int.MAX_VALUE): List<PartCard> {
        val rows =
            db.query(
                "SELECT id, name, kind, category_id FROM part WHERE $where " +
                    "ORDER BY name COLLATE NOCASE, id LIMIT $limit",
                args,
            ) { CardRow(it.text(), it.text(), it.text(), it.text()) }
        val ids = rows.map { it.id }
        // Every file's level (part, pins, gotchas): a card shows the least checked one, as the Part page does.
        val levels =
            db.query("SELECT part_id, level FROM status WHERE part_id IN (${ids.joinToString { "?" }})", ids) {
                it.text() to VerificationLevel.fromPack(it.text())
            }.groupBy({ it.first }, { it.second })
        val tags =
            db.query(
                "SELECT pt.part_id, t.id, t.label FROM part_tag pt JOIN tag t ON t.id = pt.tag_id " +
                    "WHERE pt.part_id IN (${ids.joinToString { "?" }}) ORDER BY t.label COLLATE NOCASE",
                ids,
            ) { it.text() to Tag(it.text(), it.text()) }
                .groupBy({ it.first }, { it.second })
        return rows.map { row ->
            PartCard(
                row.id,
                row.name,
                row.kind,
                row.categoryId,
                VerificationLevel.weakestOf(levels[row.id].orEmpty()),
                tags[row.id].orEmpty(),
            )
        }
    }

    private data class CardRow(val id: String, val name: String, val kind: String, val categoryId: String)
}
