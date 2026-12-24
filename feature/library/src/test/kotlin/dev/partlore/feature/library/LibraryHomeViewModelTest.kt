package dev.partlore.feature.library

import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.FakeBenchRepository
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.MainDispatcherRule
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LibraryHomeViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test
    fun theLibraryArrivesFromTheRepository() {
        val vm = LibraryHomeViewModel(FakeContentRepository(), FakeBenchRepository())
        assertEquals(ContentResult.Ok(SampleContent.library), vm.state.value)
    }

    @Test
    fun aFailureIsPassedOn() {
        val failed = ContentResult.Failed(ContentProblem.Missing, "no pack")
        val vm = LibraryHomeViewModel(FakeContentRepository(library = failed), FakeBenchRepository())
        assertEquals(failed, vm.state.value)
    }

    @Test
    fun continueShowsRecentParts() {
        val bench = FakeBenchRepository(recent = listOf(SampleContent.devCard.id))
        val vm = LibraryHomeViewModel(FakeContentRepository(), bench)
        assertEquals(listOf(SampleContent.devCard), vm.continueParts.value)
    }

    @Test
    fun continueStopsAtFive() {
        val cards = (1..7).map { SampleContent.devCard.copy(id = "example/board-$it", name = "Board $it") }
        val content = FakeContentRepository(cardsById = cards.associateByTo(mutableMapOf()) { it.id })
        val vm = LibraryHomeViewModel(content, FakeBenchRepository(recent = cards.map { it.id }))
        assertEquals(cards.take(CONTINUE_LIMIT), vm.continueParts.value)
        assertEquals(5, CONTINUE_LIMIT)
    }

    @Test
    fun aCardFailureOnlyHidesContinue() {
        val failed = ContentResult.Failed(ContentProblem.Damaged, "bad pack")
        val content = FakeContentRepository(cardsFailure = failed)
        val vm = LibraryHomeViewModel(content, FakeBenchRepository(recent = listOf(SampleContent.devCard.id)))
        assertEquals(emptyList<Any>(), vm.continueParts.value)
        assertEquals(ContentResult.Ok(SampleContent.library), vm.state.value)
    }
}
