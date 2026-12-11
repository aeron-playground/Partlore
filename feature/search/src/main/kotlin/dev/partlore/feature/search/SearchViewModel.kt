package dev.partlore.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.SearchQuery
import dev.partlore.core.model.SearchResults
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

class SearchViewModel(private val repository: ContentRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(SearchFilter.All)

    // A new letter drops the search before it: only the newest text matters.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val found = query.mapLatest { text -> Found(text, answer(text)) }

    val state: StateFlow<SearchState> =
        combine(found, filter) { latest, chosen -> SearchState(latest.query, chosen, latest.result) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, SearchState())

    fun onQuery(text: String) {
        query.value = text
    }

    fun onFilter(chosen: SearchFilter) {
        filter.value = chosen
    }

    private suspend fun answer(text: String): ContentResult<SearchResults>? =
        if (SearchQuery.parse(text).words.isEmpty()) null else repository.search(text)

    private data class Found(val query: String, val result: ContentResult<SearchResults>?)
}
