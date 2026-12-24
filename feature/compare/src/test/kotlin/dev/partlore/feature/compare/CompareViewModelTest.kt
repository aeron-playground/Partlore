package dev.partlore.feature.compare

import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartHit
import dev.partlore.core.model.SearchResults
import dev.partlore.core.testing.FakeBenchRepository
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.MainDispatcherRule
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CompareViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val dev = SampleContent.devBoard
    private val classic = SampleContent.classicBoard

    private fun vm(
        first: String? = dev.id,
        content: FakeContentRepository = FakeContentRepository(),
        bench: FakeBenchRepository = FakeBenchRepository(),
    ) = CompareViewModel(first, content, bench)

    private fun CompareViewModel.ok(): CompareState = (state.value as ContentResult.Ok).value

    private fun CompareViewModel.ids() = ok().columns.map { it.id }

    @Test
    fun theFirstPartIsChosen() =
        assertEquals(listOf(CompareColumn(dev.id, dev.name, dev.partStatus.level)), vm().ok().columns)

    @Test
    fun noFirstPartStartsEmpty() =
        assertEquals(CompareState(emptyList(), emptyList(), emptyList(), false), vm(null).ok())

    @Test
    fun addingAPartAddsAColumn() {
        val vm = vm()
        vm.add(classic.id)
        assertEquals(listOf(dev.id, classic.id), vm.ids())
        assertEquals(listOf("3.3 V", "5 V"), vm.ok().specs.single { it.key == "io.logic_level" }.values)
    }

    @Test
    fun theSamePartIsAddedOnce() {
        val vm = vm()
        vm.add(dev.id)
        assertEquals(listOf(dev.id), vm.ids())
    }

    @Test
    fun aFifthPartIsIgnored() {
        val ids = (1..5).map { "example/p$it" }
        val content = FakeContentRepository().apply { ids.forEach { parts[it] = ContentResult.Ok(dev.copy(id = it)) } }
        val vm = vm(null, content)
        ids.forEach(vm::add)
        assertEquals(ids.take(COMPARE_LIMIT), vm.ids())
    }

    @Test
    fun removingAPartDropsItsColumn() {
        val vm = vm()
        vm.add(classic.id)
        vm.remove(dev.id)
        assertEquals(listOf(classic.id), vm.ids())
    }

    @Test
    fun onlyDifferencesHidesSameRows() {
        // A twin that differs from the dev board in logic level only.
        val twin = dev.copy(
            id = "example/twin",
            specs = dev.specs.map { if (it.key == "io.logic_level") it.copy(number = 5.0) else it },
        )
        val vm = vm(content = FakeContentRepository().apply { parts[twin.id] = ContentResult.Ok(twin) })
        vm.add(twin.id)
        assertEquals(dev.specs.size, vm.ok().specs.size)
        vm.showOnlyDifferences(true)
        assertTrue(vm.ok().onlyDifferences)
        assertEquals(listOf("io.logic_level"), vm.ok().specs.map { it.key })
        assertEquals(emptyList<CompareRow>(), vm.ok().absoluteMax)
    }

    @Test
    fun aRemovedPartIsSkipped() = assertEquals(
        ContentResult.Ok(CompareState(emptyList(), emptyList(), emptyList(), false)),
        vm("gone/part").state.value,
    )

    @Test
    fun aPackFailureIsShown() {
        val failed = ContentResult.Failed(ContentProblem.Damaged, "bad pack")
        assertEquals(failed, vm(content = FakeContentRepository().apply { parts[dev.id] = failed }).state.value)
    }

    @Test
    fun onePartLeftShowsEveryRow() {
        val vm = vm()
        vm.add(classic.id)
        vm.showOnlyDifferences(true)
        vm.remove(classic.id)
        assertEquals(dev.specs.map { it.key }.distinct().size, vm.ok().specs.size)
        assertFalse(vm.ok().onlyDifferences)
    }

    @Test
    fun aPickerFailureIsShown() {
        val failed = ContentResult.Failed(ContentProblem.Damaged, "bad pack")
        assertEquals(failed, vm(first = null, content = FakeContentRepository(cardsFailure = failed)).picks.value)
    }

    @Test
    fun blankPickerShowsRecentPartsNotChosen() {
        val vm = vm(bench = FakeBenchRepository(recent = listOf(dev.id, classic.id)))
        assertEquals(
            ContentResult.Ok(listOf(ComparePick(classic.id, classic.name, SampleContent.classicCard.level))),
            vm.picks.value,
        )
    }

    @Test
    fun typedPickerShowsMatchingParts() {
        val classicHit =
            PartHit(classic.id, classic.name, "Example Labs", "board", SampleContent.classicCard.level, null)
        val devHit = PartHit(dev.id, dev.name, "Example Labs", "board", dev.partStatus.level, null)
        val content = FakeContentRepository().apply {
            searches["classic"] = ContentResult.Ok(SearchResults(parts = listOf(classicHit, devHit)))
        }
        val vm = vm(content = content)
        vm.onPickerQuery("classic")
        assertEquals(
            ContentResult.Ok(listOf(ComparePick(classic.id, classic.name, SampleContent.classicCard.level))),
            vm.picks.value,
        )
    }
}
