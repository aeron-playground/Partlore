package dev.partlore.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.LibraryHome
import dev.partlore.core.model.PartCard
import dev.partlore.core.userdata.BenchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** How many recently opened parts the Continue row shows. */
const val CONTINUE_LIMIT = 5

class LibraryHomeViewModel(private val repository: ContentRepository, bench: BenchRepository) : ViewModel() {
    private val loaded = MutableStateFlow<ContentResult<LibraryHome>?>(null)

    /** Null until the pack has been read. */
    val state: StateFlow<ContentResult<LibraryHome>?> = loaded.asStateFlow()

    /** Empty when the pack can't be read: the row is extra, the rest of the page still shows. */
    val continueParts: StateFlow<List<PartCard>> =
        bench.recent
            .map { ids -> (repository.cards(ids) as? ContentResult.Ok)?.value.orEmpty().take(CONTINUE_LIMIT) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch { loaded.value = repository.library() }
    }
}
