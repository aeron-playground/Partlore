package dev.partlore.feature.glossary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class GlossaryViewModel(repository: ContentRepository) : ViewModel() {
    /** Null while the terms load. */
    val state: StateFlow<ContentResult<List<GlossaryTerm>>?> =
        flow { emit(repository.glossary()) }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
