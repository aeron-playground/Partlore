package dev.partlore.feature.bench

import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.FakeBenchRepository
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.MainDispatcherRule
import dev.partlore.core.testing.SampleContent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BenchViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val dev = SampleContent.devCard
    private val classic = SampleContent.classicCard

    @Test
    fun savedAndRecentBecomeCards() {
        val bench = FakeBenchRepository(saved = listOf(dev.id), recent = listOf(classic.id, dev.id))
        val vm = BenchViewModel(bench, FakeContentRepository())
        assertEquals(ContentResult.Ok(BenchState(saved = listOf(dev), recent = listOf(classic, dev))), vm.state.value)
    }

    @Test
    fun aRemovedPartIsSkipped() {
        val vm = BenchViewModel(FakeBenchRepository(saved = listOf("gone/part", dev.id)), FakeContentRepository())
        assertEquals(ContentResult.Ok(BenchState(saved = listOf(dev), recent = emptyList())), vm.state.value)
    }

    @Test
    fun aPackFailureIsShownNotHidden() {
        val failed = ContentResult.Failed(ContentProblem.Damaged, "bad pack")
        val vm =
            BenchViewModel(FakeBenchRepository(saved = listOf(dev.id)), FakeContentRepository(cardsFailure = failed))
        assertEquals(failed, vm.state.value)
    }

    @Test
    fun savingElsewhereUpdatesTheList() = runTest {
        val bench = FakeBenchRepository()
        val vm = BenchViewModel(bench, FakeContentRepository())
        bench.setSaved(dev.id, true)
        assertEquals(ContentResult.Ok(BenchState(saved = listOf(dev), recent = emptyList())), vm.state.value)
    }
}
