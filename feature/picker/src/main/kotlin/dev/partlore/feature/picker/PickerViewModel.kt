package dev.partlore.feature.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** The picker ranks every part in this category and the ones below it. */
const val BOARDS_CATEGORY = "boards"

/** Step 0 to 3 is a question; step QUESTION_COUNT is the results page. */
data class PickerState(val step: Int, val answers: PickerAnswers, val matches: List<BoardMatch>)

class PickerViewModel(private val content: ContentRepository) : ViewModel() {
    private val answers = MutableStateFlow(PickerAnswers())
    private val step = MutableStateFlow(0)

    /** Null while the boards load. Matches are ranked again on every answer. */
    val state: StateFlow<ContentResult<PickerState>?> =
        combine(flow { emit(load()) }, answers, step) { boards, given, at -> boards.toState(given, at) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun answer(answers: PickerAnswers) {
        this.answers.value = answers
    }

    fun next() = step.update { (it + 1).coerceAtMost(QUESTION_COUNT) }

    fun back() = step.update { (it - 1).coerceAtLeast(0) }

    fun startOver() {
        answers.value = PickerAnswers()
        step.value = 0
    }

    private suspend fun load(): ContentResult<List<PickerBoard>> =
        when (val category = content.category(BOARDS_CATEGORY)) {
            is ContentResult.Ok -> boards(category.value.parts)
            is ContentResult.Failed -> ContentResult.Failed(category.problem, category.detail)
            ContentResult.NotFound -> ContentResult.NotFound
        }

    private suspend fun boards(cards: List<PartCard>): ContentResult<List<PickerBoard>> {
        val loaded = mutableListOf<PickerBoard>()
        for (card in cards) {
            when (val page = content.part(card.id)) {
                is ContentResult.Ok -> loaded += PickerBoard(card, page.value.glance, page.value.dangerCount)

                // A card whose page a newer pack dropped: leave it out.
                ContentResult.NotFound -> Unit

                is ContentResult.Failed -> return page
            }
        }
        return ContentResult.Ok(loaded)
    }
}

private fun ContentResult<List<PickerBoard>>.toState(answers: PickerAnswers, step: Int): ContentResult<PickerState> =
    when (this) {
        is ContentResult.Ok -> ContentResult.Ok(PickerState(step, answers, rankBoards(value, answers)))
        is ContentResult.Failed -> ContentResult.Failed(problem, detail)
        ContentResult.NotFound -> ContentResult.NotFound
    }
