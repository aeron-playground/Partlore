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

/** What the screens read: one call per screen. */
interface ContentRepository {
    suspend fun library(): ContentResult<LibraryHome>

    suspend fun category(id: String): ContentResult<CategoryPage>

    suspend fun part(id: String): ContentResult<PartPage>

    suspend fun pinout(partId: String): ContentResult<Pinout>

    /** What the pack holds for [text], as typed. Blank text finds nothing. */
    suspend fun search(text: String): ContentResult<SearchResults>

    /** Every glossary term, A to Z. A pack without terms gives an empty list. */
    suspend fun glossary(): ContentResult<List<GlossaryTerm>>

    /** Cards for [ids] in that order. IDs the pack doesn't have are skipped. */
    suspend fun cards(ids: List<String>): ContentResult<List<PartCard>>

    /** Which content the app carries, for Settings. */
    suspend fun packInfo(): ContentResult<PackInfo>
}
