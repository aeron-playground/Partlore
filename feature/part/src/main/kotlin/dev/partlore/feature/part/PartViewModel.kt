package dev.partlore.feature.part

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartPage
import dev.partlore.core.userdata.BenchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PartViewModel(
    private val id: String,
    private val repository: ContentRepository,
    private val bench: BenchRepository,
) : ViewModel() {
    private val loaded = MutableStateFlow<ContentResult<PartPage>?>(null)

    /** Null until the pack has been read. */
    val state: StateFlow<ContentResult<PartPage>?> = loaded.asStateFlow()

    /** Whether the user saved this part. */
    val saved: StateFlow<Boolean> = bench.saved.map { id in it }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        viewModelScope.launch {
            val result = repository.part(id)
            loaded.value = result
            if (result is ContentResult.Ok) bench.markOpened(id)
        }
    }

    fun toggleSaved() {
        viewModelScope.launch { bench.toggleSaved(id) }
    }
}
