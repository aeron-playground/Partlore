package dev.partlore.core.content

import dev.partlore.core.model.CategoryPage
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.model.LibraryHome
import dev.partlore.core.model.PartCard
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.Pinout
import dev.partlore.core.model.SearchResults
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Installs the pack on first use, opens it once and answers every read on one background thread
 * (a SQLite connection must not be shared between threads). A damaged pack is re-copied once.
 */
class PackContentRepository(
    private val install: (force: Boolean) -> InstallResult,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1),
) : ContentRepository {
    // Only touched on [dispatcher].
    private var reader: PackReader? = null
    private var recopied = false

    override suspend fun library(): ContentResult<LibraryHome> = read { it.library() }

    override suspend fun category(id: String): ContentResult<CategoryPage> = read { it.category(id) }

    override suspend fun part(id: String): ContentResult<PartPage> = read { it.part(id) }

    override suspend fun pinout(partId: String): ContentResult<Pinout> = read { it.pinout(partId) }

    override suspend fun search(text: String): ContentResult<SearchResults> = read { it.search(text) }

    override suspend fun glossary(): ContentResult<List<GlossaryTerm>> = read { it.glossary() }

    override suspend fun cards(ids: List<String>): ContentResult<List<PartCard>> = read { it.cards(ids) }

    private suspend fun <T : Any> read(query: (PackReader) -> T?): ContentResult<T> = withContext(dispatcher) {
        val first = readOnce(query, force = false)
        // A damaged pack, found when it opens or later in a page, is copied again from the APK once per run.
        if (first.isDamaged() && !recopied) {
            recopied = true
            readOnce(query, force = true)
        } else {
            first
        }
    }

    private fun <T : Any> readOnce(query: (PackReader) -> T?, force: Boolean): ContentResult<T> =
        when (val opened = openReader(force)) {
            is ContentResult.Ok -> ask(opened.value, query, forget = { reader = null })
            is ContentResult.Failed -> opened
            ContentResult.NotFound -> ContentResult.NotFound
        }

    /**
     * The open reader, or a newly installed and opened pack. After a failure [reader] is null, so [force]
     * reaches the installer.
     */
    private fun openReader(force: Boolean): ContentResult<PackReader> {
        reader?.let { return ContentResult.Ok(it) }
        val result =
            when (val installed = installSafely(install, force)) {
                is InstallResult.Ready -> PackReader.open(installed.file)
                is InstallResult.KeptPrevious -> PackReader.open(installed.file)
                is InstallResult.Failed -> ContentResult.Failed(installed.problem, installed.detail)
            }
        if (result is ContentResult.Ok) reader = result.value
        return result
    }
}

// A query that fails on a damaged file closes it, and [forget] drops it so the next read reopens.
private fun <T : Any> ask(open: PackReader, query: (PackReader) -> T?, forget: () -> Unit): ContentResult<T> =
    catchingSqlite<ContentResult<T>>({ query(open)?.let { ContentResult.Ok(it) } ?: ContentResult.NotFound }) { e ->
        forget()
        open.close()
        ContentResult.Failed(ContentProblem.Damaged, e.message.orEmpty())
    }

private fun ContentResult<*>.isDamaged() = this is ContentResult.Failed && problem == ContentProblem.Damaged

// Copying can fail on a full disk or a storage error. That shows the error screen, never a crash.
private fun installSafely(install: (force: Boolean) -> InstallResult, force: Boolean): InstallResult = try {
    install(force)
} catch (e: IOException) {
    InstallResult.Failed(ContentProblem.Damaged, "The content pack can't be installed: ${e.message}")
} catch (e: SecurityException) {
    InstallResult.Failed(ContentProblem.Damaged, "The content pack can't be installed: ${e.message}")
}
