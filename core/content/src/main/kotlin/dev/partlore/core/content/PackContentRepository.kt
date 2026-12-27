package dev.partlore.core.content

import dev.partlore.core.model.CategoryPage
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.model.LibraryHome
import dev.partlore.core.model.PackInfo
import dev.partlore.core.model.PartCard
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.Pinout
import dev.partlore.core.model.SearchResults
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** The app's content, read from the bundled pack. */
class PackContentRepository(
    install: (force: Boolean) -> InstallResult,
    dispatcher: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1),
) : ContentRepository {
    private val pack = PackSession(install, dispatcher)

    override suspend fun library(): ContentResult<LibraryHome> = pack.read { it.library() }

    override suspend fun category(id: String): ContentResult<CategoryPage> = pack.read { it.category(id) }

    override suspend fun part(id: String): ContentResult<PartPage> = pack.read { it.part(id) }

    override suspend fun pinout(partId: String): ContentResult<Pinout> = pack.read { it.pinout(partId) }

    override suspend fun search(text: String): ContentResult<SearchResults> = pack.read { it.search(text) }

    override suspend fun glossary(): ContentResult<List<GlossaryTerm>> = pack.read { it.glossary() }

    override suspend fun cards(ids: List<String>): ContentResult<List<PartCard>> = pack.read { it.cards(ids) }

    override suspend fun packInfo(): ContentResult<PackInfo> = pack.read { it.packInfo() }
}
