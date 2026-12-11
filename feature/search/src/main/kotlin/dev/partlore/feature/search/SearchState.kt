package dev.partlore.feature.search

import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.SearchQuery
import dev.partlore.core.model.SearchResults

enum class SearchFilter { All, Parts, Pins, Gotchas }

/** What the page shows. */
data class SearchState(
    val query: String = "", // What [result] answers, so highlights match the list while a newer search runs.
    val filter: SearchFilter = SearchFilter.All,
    val result: ContentResult<SearchResults>? = null, // Null while the box is empty.
) {
    val words: List<String> get() = SearchQuery.parse(query).words

    /** The chips to offer: only when there are at least two groups to choose between. */
    val filters: List<SearchFilter>
        get() {
            val found = (result as? ContentResult.Ok)?.value ?: return emptyList()
            val groups =
                buildList {
                    if (found.parts.isNotEmpty()) add(SearchFilter.Parts)
                    if (found.pins.isNotEmpty()) add(SearchFilter.Pins)
                    if (found.gotchas.isNotEmpty()) add(SearchFilter.Gotchas)
                }
            return if (groups.size < 2) emptyList() else listOf(SearchFilter.All) + groups
        }

    /** A filter whose group has no hits shows everything, so a list never looks empty by mistake. */
    val shown: SearchFilter get() = if (filter in filters) filter else SearchFilter.All
}

/** What a result may ask the app to open. */
class SearchActions(
    val openPart: (String) -> Unit,
    val openPin: (partId: String, pinId: String) -> Unit,
    val openGotchas: (String) -> Unit,
)
