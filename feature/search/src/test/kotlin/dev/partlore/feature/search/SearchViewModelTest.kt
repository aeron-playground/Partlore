package dev.partlore.feature.search

import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartHit
import dev.partlore.core.model.SearchResults
import dev.partlore.core.model.VerificationLevel
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.MainDispatcherRule
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val full = ContentResult.Ok(SampleContent.searchResults)
    private val onlyParts =
        ContentResult.Ok(
            SearchResults(
                parts = listOf(PartHit("m/a", "A", "M", "board", VerificationLevel.Checked, alias = null)),
            ),
        )

    private fun vm() = SearchViewModel(FakeContentRepository(searches = mutableMapOf("full" to full, "p" to onlyParts)))

    @Test
    fun anEmptyBoxHasNoResults() {
        assertEquals(SearchState(), vm().state.value)
    }

    @Test
    fun typingSearchesAndKeepsWhatTheResultsAnswer() {
        val vm = vm()
        vm.onQuery("full")
        assertEquals("full", vm.state.value.query)
        assertEquals(full, vm.state.value.result)
    }

    @Test
    fun clearingTheBoxGoesBackToNoResults() {
        val vm = vm()
        vm.onQuery("full")
        vm.onQuery("   ")
        assertEquals(null, vm.state.value.result)
    }

    @Test
    fun aDamagedPackIsReported() {
        val failed = ContentResult.Failed(ContentProblem.Damaged, "bad")
        val vm = SearchViewModel(FakeContentRepository(searches = mutableMapOf("x" to failed)))
        vm.onQuery("x")
        assertEquals(failed, vm.state.value.result)
    }

    @Test
    fun chipsAppearOnlyWhenThereIsAChoice() {
        val vm = vm()
        vm.onQuery("p")
        assertEquals(emptyList<SearchFilter>(), vm.state.value.filters)
        vm.onQuery("full")
        assertEquals(
            listOf(SearchFilter.All, SearchFilter.Parts, SearchFilter.Pins, SearchFilter.Gotchas),
            vm.state.value.filters,
        )
    }

    @Test
    fun aFilterNarrowsTheList() {
        val vm = vm()
        vm.onQuery("full")
        vm.onFilter(SearchFilter.Pins)
        assertEquals(SearchFilter.Pins, vm.state.value.shown)
    }

    @Test
    fun aFilterWhoseGroupHasNoHitsShowsEverything() {
        val vm = vm()
        vm.onQuery("full")
        vm.onFilter(SearchFilter.Pins)
        vm.onQuery("p")
        assertEquals(SearchFilter.All, vm.state.value.shown)
        // The choice comes back when its group does.
        vm.onQuery("full")
        assertEquals(SearchFilter.Pins, vm.state.value.shown)
    }

    @Test
    fun theWordsToPickOutFollowTheQuery() {
        val vm = vm()
        vm.onQuery("full")
        assertEquals(listOf("full"), vm.state.value.words)
    }
}
