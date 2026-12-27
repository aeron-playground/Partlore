package dev.partlore.core.content

import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Installs the pack on first use, opens it once and answers every read on one background thread
 * (a SQLite connection must not be shared between threads). A damaged pack is re-copied once.
 */
internal class PackSession(
    private val install: (force: Boolean) -> InstallResult,
    private val dispatcher: CoroutineDispatcher,
) {
    // Only touched on [dispatcher].
    private var reader: PackReader? = null
    private var recopied = false

    suspend fun <T : Any> read(query: (PackReader) -> T?): ContentResult<T> = withContext(dispatcher) {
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
