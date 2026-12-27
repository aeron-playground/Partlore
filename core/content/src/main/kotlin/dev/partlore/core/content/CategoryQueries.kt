package dev.partlore.core.content

import androidx.sqlite.SQLiteConnection
import dev.partlore.core.model.CategoryPage
import dev.partlore.core.model.CategoryTile
import dev.partlore.core.model.LibraryHome

/** Reads the category tree: the Library home and one category's page. */
internal class CategoryQueries(private val db: SQLiteConnection) {
    fun library(isPreview: Boolean): LibraryHome {
        val categories = categories()
        val counts = directCounts()
        return LibraryHome(
            isPreview = isPreview,
            partCount = counts.values.sum(),
            starterBoards = CardQueries(db).where("kind = 'board'", limit = STARTER_BOARDS),
            categories = categories.filter {
                it.parentId == null
            }.sortedWith(CATEGORY_ORDER).map { tile(it, categories, counts) },
        )
    }

    fun category(id: String): CategoryPage? {
        val categories = categories()
        val category = categories.firstOrNull { it.id == id } ?: return null
        val counts = directCounts()
        val children = categories.filter { it.parentId == id }.sortedWith(CATEGORY_ORDER)
        val ids = subtree(id, categories)
        val parts = CardQueries(db).where("category_id IN (${ids.joinToString { "?" }})", ids)
        return CategoryPage(
            id = category.id,
            name = category.name,
            children = children.map { tile(it, categories, counts) },
            tags = parts.flatMap { it.tags }.distinct().sortedBy { it.label.lowercase() },
            parts = parts,
            partsByChild =
            children.associate { child ->
                val under = subtree(child.id, categories).toSet()
                child.id to parts.filter { it.categoryId in under }.map { it.id }.toSet()
            },
        )
    }

    private fun categories(): List<CategoryRow> = db.query("SELECT id, parent_id, name, sort FROM category") {
        CategoryRow(it.text(), it.textOrNull(), it.text(), it.intOrNull())
    }

    private fun directCounts(): Map<String, Int> =
        db.query("SELECT category_id, count(*) FROM part GROUP BY category_id") {
            it.text() to it.int()
        }
            .toMap()

    private data class CategoryRow(val id: String, val parentId: String?, val name: String, val sort: Int?)

    private companion object {
        const val STARTER_BOARDS = 12
        val CATEGORY_ORDER = compareBy<CategoryRow>({ it.sort ?: Int.MAX_VALUE }, { it.name.lowercase() })

        /** The category and everything below it. Guarded against parent loops. */
        fun subtree(id: String, all: List<CategoryRow>, seen: MutableSet<String> = mutableSetOf()): List<String> =
            if (!seen.add(id)) {
                emptyList()
            } else {
                listOf(id) +
                    all.filter { it.parentId == id }.flatMap { subtree(it.id, all, seen) }
            }

        fun tile(row: CategoryRow, all: List<CategoryRow>, counts: Map<String, Int>) =
            CategoryTile(row.id, row.name, subtree(row.id, all).sumOf { counts[it] ?: 0 })
    }
}
