package dev.partlore.feature.bench

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartCard
import dev.partlore.core.userdata.BenchRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** The parts on My Bench, newest first. */
data class BenchState(val saved: List<PartCard>, val recent: List<PartCard>)

class BenchViewModel(bench: BenchRepository, private val content: ContentRepository) : ViewModel() {
    /** Null until the pack has been read. Updates when a part is saved or opened anywhere. */
    val state: StateFlow<ContentResult<BenchState>?> =
        combine(bench.saved, bench.recent) { saved, recent -> read(saved, recent) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private suspend fun read(saved: List<String>, recent: List<String>): ContentResult<BenchState> {
        val savedCards = content.cards(saved)
        val recentCards = content.cards(recent)
        return when {
            savedCards is ContentResult.Failed -> savedCards
            recentCards is ContentResult.Failed -> recentCards
            else -> ContentResult.Ok(BenchState(savedCards.orEmpty(), recentCards.orEmpty()))
        }
    }

    private fun ContentResult<List<PartCard>>.orEmpty(): List<PartCard> = (this as? ContentResult.Ok)?.value.orEmpty()
}
