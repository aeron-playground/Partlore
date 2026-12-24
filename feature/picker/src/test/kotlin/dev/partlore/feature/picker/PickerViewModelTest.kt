package dev.partlore.feature.picker

import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.MainDispatcherRule
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PickerViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val dev = SampleContent.devBoard
    private val classic = SampleContent.classicBoard
    private val failed = ContentResult.Failed(ContentProblem.Damaged, "bad pack")

    private fun vm(content: FakeContentRepository = FakeContentRepository()) = PickerViewModel(content)

    private fun PickerViewModel.ok(): PickerState = (state.value as ContentResult.Ok).value

    @Test
    fun startsAtTheFirstQuestion() {
        val state = vm().ok()
        assertEquals(0, state.step)
        assertEquals(PickerAnswers(), state.answers)
        assertEquals(2, state.matches.size)
    }

    @Test
    fun nextAndBackMoveOneStep() {
        val vm = vm()
        vm.next()
        vm.next()
        assertEquals(2, vm.ok().step)
        vm.back()
        assertEquals(1, vm.ok().step)
    }

    @Test
    fun stepsStayInRange() {
        val vm = vm()
        vm.back()
        assertEquals(0, vm.ok().step)
        repeat(6) { vm.next() }
        assertEquals(QUESTION_COUNT, vm.ok().step)
    }

    @Test
    fun backKeepsTheAnswers() {
        val vm = vm()
        vm.answer(PickerAnswers(wireless = Wireless.WiFi))
        vm.next()
        vm.back()
        assertEquals(Wireless.WiFi, vm.ok().answers.wireless)
    }

    @Test
    fun answersRankTheBoards() {
        val vm = vm()
        vm.answer(PickerAnswers(wireless = Wireless.WiFi))
        assertEquals(dev.id, vm.ok().matches.first().board.card.id)
    }

    @Test
    fun startOverClearsEverything() {
        val vm = vm()
        vm.answer(PickerAnswers(wireless = Wireless.WiFi))
        vm.next()
        vm.next()
        vm.startOver()
        assertEquals(0, vm.ok().step)
        assertEquals(PickerAnswers(), vm.ok().answers)
    }

    @Test
    fun aPackFailureIsShown() {
        assertEquals(failed, vm(FakeContentRepository().apply { categories[BOARDS_CATEGORY] = failed }).state.value)
    }

    @Test
    fun aFailedPartIsShown() {
        assertEquals(failed, vm(FakeContentRepository().apply { parts[dev.id] = failed }).state.value)
    }

    @Test
    fun aMissingPartIsSkipped() {
        val vm = vm(FakeContentRepository().apply { parts.remove(classic.id) })
        assertEquals(listOf(dev.id), vm.ok().matches.map { it.board.card.id })
    }

    @Test
    fun noBoardsCategoryIsNotFound() {
        assertEquals(
            ContentResult.NotFound,
            vm(
                FakeContentRepository().apply {
                    categories.remove(BOARDS_CATEGORY)
                },
            ).state.value,
        )
    }
}
