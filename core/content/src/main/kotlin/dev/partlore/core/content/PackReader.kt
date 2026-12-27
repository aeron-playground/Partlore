package dev.partlore.core.content

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import dev.partlore.core.model.CategoryPage
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.model.LibraryHome
import dev.partlore.core.model.PackInfo
import dev.partlore.core.model.PartCard
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.Pinout
import dev.partlore.core.model.SearchResults
import dev.partlore.core.packformat.PackFormat
import java.io.File

/** Reads one content pack. Not thread-safe: [PackSession] uses it from one thread at a time. */
class PackReader private constructor(private val db: SQLiteConnection) : AutoCloseable {
    fun library(): LibraryHome = CategoryQueries(db).library(isPreview = db.meta("preview") == "1")

    fun category(id: String): CategoryPage? = CategoryQueries(db).category(id)

    fun part(id: String): PartPage? = PartQueries(db).part(id, db.meta("pack_version").orEmpty())

    fun pinout(partId: String): Pinout? = PartQueries(db).pinout(partId, db.meta("pack_version").orEmpty())

    fun search(text: String): SearchResults = SearchQueries(db).search(text)

    fun glossary(): List<GlossaryTerm> = GlossaryQueries(db).all()

    /** Cards for [ids] in that order. IDs the pack doesn't have are skipped. */
    fun cards(ids: List<String>): List<PartCard> = CardQueries(db).byIds(ids)

    fun packInfo(): PackInfo = PackInfo(
        version = db.meta("pack_version").orEmpty(),
        fingerprint = db.meta("content_sha256").orEmpty().take(FINGERPRINT_LENGTH),
        partCount = db.meta("part_count")?.toIntOrNull() ?: 0,
        termCount = db.query("SELECT count(*) FROM term") { it.int() }.single(),
        isPreview = db.meta("preview") == "1",
    )

    override fun close() = db.close()

    companion object {
        private const val FINGERPRINT_LENGTH = 7

        /** Opens [file] read-only and checks that this app understands its format. */
        fun open(file: File): ContentResult<PackReader> {
            val db = if (file.isFile) connect(file) else null
            val version = db?.let(::schemaVersion)
            val problem =
                when {
                    !file.isFile -> ContentProblem.Missing
                    version == null -> ContentProblem.Damaged
                    version > PackFormat.SCHEMA_VERSION -> ContentProblem.TooNew
                    version < PackFormat.SCHEMA_VERSION -> ContentProblem.Damaged
                    else -> null
                }
            return if (problem == null && db != null) {
                ContentResult.Ok(PackReader(db))
            } else {
                db?.close()
                ContentResult.Failed(problem ?: ContentProblem.Damaged, describe(problem, file, version))
            }
        }

        private fun connect(file: File): SQLiteConnection? =
            catchingSqlite({ BundledSQLiteDriver().open(file.path, SQLITE_OPEN_READONLY) }) { null }

        private fun schemaVersion(db: SQLiteConnection): Int? = catchingSqlite({
            db.query("SELECT value FROM meta WHERE key = 'schema_version'") {
                it.text()
            }.firstOrNull()?.toIntOrNull()
        }) { null }

        private fun describe(problem: ContentProblem?, file: File, version: Int?): String = when (problem) {
            ContentProblem.Missing -> "No content pack at ${file.path}"

            ContentProblem.TooNew ->
                "The content pack at ${file.path} has format $version, " +
                    "newer than this app's ${PackFormat.SCHEMA_VERSION}"

            else -> "The content pack at ${file.path} can't be read (format ${version ?: "unknown"})"
        }
    }
}

private fun SQLiteConnection.meta(key: String): String? =
    query("SELECT value FROM meta WHERE key = ?", listOf(key)) { it.text() }.firstOrNull()
