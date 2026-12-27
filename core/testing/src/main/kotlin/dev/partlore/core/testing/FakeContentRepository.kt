package dev.partlore.core.testing

import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.CategoryPage
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.model.LibraryHome
import dev.partlore.core.model.PackInfo
import dev.partlore.core.model.PartCard
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.Pinout
import dev.partlore.core.model.SearchResults

/** Content from memory, for screen and ViewModel tests. Unknown IDs are NotFound. */
class FakeContentRepository(
    var library: ContentResult<LibraryHome> = ContentResult.Ok(SampleContent.library),
    val categories: MutableMap<String, ContentResult<CategoryPage>> =
        mutableMapOf(SampleContent.boards.id to ContentResult.Ok(SampleContent.boards)),
    val parts: MutableMap<String, ContentResult<PartPage>> =
        mutableMapOf(
            SampleContent.devBoard.id to ContentResult.Ok(SampleContent.devBoard),
            SampleContent.classicBoard.id to ContentResult.Ok(SampleContent.classicBoard),
        ),
    val pinouts: MutableMap<String, ContentResult<Pinout>> =
        mutableMapOf(SampleContent.devBoard.id to ContentResult.Ok(SampleContent.devBoardPinout)),
    val searches: MutableMap<String, ContentResult<SearchResults>> = mutableMapOf(),
    val cardsById: MutableMap<String, PartCard> = SampleContent.library.starterBoards.associateByTo(mutableMapOf()) {
        it.id
    },
    var cardsFailure: ContentResult.Failed? = null,
    var glossary: ContentResult<List<GlossaryTerm>> = ContentResult.Ok(SampleContent.glossary),
    var packInfo: ContentResult<PackInfo> = ContentResult.Ok(SampleContent.packInfo),
) : ContentRepository {
    override suspend fun library(): ContentResult<LibraryHome> = library

    override suspend fun category(id: String): ContentResult<CategoryPage> = categories[id] ?: ContentResult.NotFound

    override suspend fun part(id: String): ContentResult<PartPage> = parts[id] ?: ContentResult.NotFound

    override suspend fun pinout(partId: String): ContentResult<Pinout> = pinouts[partId] ?: ContentResult.NotFound

    override suspend fun search(text: String): ContentResult<SearchResults> =
        searches[text] ?: ContentResult.Ok(SearchResults())

    override suspend fun glossary(): ContentResult<List<GlossaryTerm>> = glossary

    override suspend fun cards(ids: List<String>): ContentResult<List<PartCard>> =
        cardsFailure ?: ContentResult.Ok(ids.distinct().mapNotNull { cardsById[it] })

    override suspend fun packInfo(): ContentResult<PackInfo> = packInfo
}
