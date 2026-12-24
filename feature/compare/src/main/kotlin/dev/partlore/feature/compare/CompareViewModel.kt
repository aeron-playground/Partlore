package dev.partlore.feature.compare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.SpecRow
import dev.partlore.core.model.VerificationLevel
import dev.partlore.core.userdata.BenchRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

const val COMPARE_LIMIT = 4

data class CompareColumn(val id: String, val name: String, val level: VerificationLevel)

data class CompareState(
    val columns: List<CompareColumn>,
    val specs: List<CompareRow>,
    val absoluteMax: List<CompareRow>,
    val onlyDifferences: Boolean,
)

/** A part the picker offers. */
data class ComparePick(val id: String, val name: String, val level: VerificationLevel)

@OptIn(ExperimentalCoroutinesApi::class)
class CompareViewModel(firstId: String?, private val content: ContentRepository, bench: BenchRepository) : ViewModel() {
    private val chosen = MutableStateFlow(listOfNotNull(firstId))
    private val onlyDifferences = MutableStateFlow(false)
    private val pickerQuery = MutableStateFlow("")

    // A new choice drops the load before it: only the newest set of parts matters.
    private val pages = chosen.mapLatest(::load)

    /** Null while the parts load. */
    val state: StateFlow<ContentResult<CompareState>?> =
        combine(pages, onlyDifferences) { result, only -> result.toState(only) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val picks: StateFlow<List<ComparePick>> =
        combine(pickerQuery, bench.recent, ::Pair)
            .mapLatest { (text, recent) -> find(text, recent) }
            .combine(chosen) { found, ids -> found.filterNot { it.id in ids } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Adds [id] unless it is already in or the table is full. */
    fun add(id: String) = chosen.update { if (id in it || it.size >= COMPARE_LIMIT) it else it + id }

    fun remove(id: String) = chosen.update { it - id }

    fun showOnlyDifferences(on: Boolean) {
        onlyDifferences.value = on
    }

    fun onPickerQuery(text: String) {
        pickerQuery.value = text
    }

    private suspend fun load(ids: List<String>): ContentResult<List<PartPage>> {
        val loaded = mutableListOf<PartPage>()
        for (id in ids) {
            when (val page = content.part(id)) {
                is ContentResult.Ok -> loaded += page.value

                ContentResult.NotFound -> Unit

                // A part a newer pack dropped.
                is ContentResult.Failed -> return page
            }
        }
        return ContentResult.Ok(loaded)
    }

    // Blank text shows the parts opened lately, so the usual next pick is one tap away.
    private suspend fun find(text: String, recent: List<String>): List<ComparePick> = if (text.isBlank()) {
        (content.cards(recent) as? ContentResult.Ok)?.value.orEmpty().map { ComparePick(it.id, it.name, it.level) }
    } else {
        (content.search(text) as? ContentResult.Ok)?.value?.parts.orEmpty().map {
            ComparePick(it.id, it.name, it.level)
        }
    }
}

private fun ContentResult<List<PartPage>>.toState(onlyDifferences: Boolean): ContentResult<CompareState> = when (this) {
    is ContentResult.Ok -> ContentResult.Ok(compareState(value, onlyDifferences))
    is ContentResult.Failed -> ContentResult.Failed(problem, detail)
    ContentResult.NotFound -> ContentResult.NotFound
}

private fun compareState(pages: List<PartPage>, onlyDifferences: Boolean): CompareState {
    fun rows(pick: (PartPage) -> List<SpecRow>) = compareRows(pages.map(pick)).filter { !onlyDifferences || it.differs }
    val columns = pages.map { CompareColumn(it.id, it.name, it.partStatus.level) }
    return CompareState(columns, rows(PartPage::specs), rows(PartPage::absoluteMax), onlyDifferences)
}
