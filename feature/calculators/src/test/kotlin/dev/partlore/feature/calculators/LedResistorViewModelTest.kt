package dev.partlore.feature.calculators

import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.MainDispatcherRule
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LedResistorViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val board = SampleContent.devBoard // Its logic level is 3.3 V.

    private fun blank() = LedResistorViewModel(null, FakeContentRepository())

    @Test
    fun prefillsSupplyFromLogicLevel() {
        val vm = LedResistorViewModel(board.id, FakeContentRepository())
        assertEquals("3.3", vm.state.supply)
        assertEquals(board.name, vm.state.prefilledFrom)
    }

    @Test
    fun unknownPartLeavesFieldsBlank() {
        val vm = LedResistorViewModel("nope", FakeContentRepository())
        assertEquals("", vm.state.supply)
        assertNull(vm.state.prefilledFrom)
    }

    @Test
    fun aPartWithoutALogicLevelPrefillsNothing() {
        val repository = FakeContentRepository()
        repository.parts[board.id] = ContentResult.Ok(board.copy(glance = board.glance.copy(logicLevelV = null)))
        val vm = LedResistorViewModel(board.id, repository)
        assertEquals("", vm.state.supply)
        assertNull(vm.state.prefilledFrom)
    }

    @Test
    fun removePrefillClearsSupply() {
        val vm = LedResistorViewModel(board.id, FakeContentRepository())
        vm.removePrefill()
        assertEquals("", vm.state.supply)
        assertNull(vm.state.prefilledFrom)
    }

    // The chip would lie once the value is no longer the part's.
    @Test
    fun editingSupplyDropsThePrefillChip() {
        val vm = LedResistorViewModel(board.id, FakeContentRepository())
        vm.onSupply("5")
        assertEquals("5", vm.state.supply)
        assertNull(vm.state.prefilledFrom)
    }

    @Test
    fun emptyFieldShowsNoError() {
        val vm = blank()
        vm.onLed("2")
        val view = ledView(vm.state)
        assertTrue(view.errors.isEmpty())
        assertNull(view.result)
    }

    @Test
    fun badNumberShowsError() {
        val vm = blank()
        vm.onSupply("3..3")
        assertEquals(CalcError.NotANumber, ledView(vm.state).errors[LedField.Supply])
    }

    @Test
    fun zeroShowsNotPositive() {
        val vm = blank()
        vm.onCurrent("0")
        assertEquals(CalcError.NotPositive, ledView(vm.state).errors[LedField.Current])
    }

    @Test
    fun ledAtTheSupplyIsAnErrorOnTheLedField() {
        val vm = blank()
        vm.onSupply("3.3")
        vm.onLed("3,3")
        val view = ledView(vm.state)
        assertEquals(CalcError.LedNotBelowSupply, view.errors[LedField.Led])
        assertNull(view.result)
    }

    @Test
    fun currentIsTypedInMilliamps() {
        val vm = blank()
        vm.onSupply("5")
        vm.onLed("2")
        assertEquals("10", vm.state.current)
        assertEquals(330.0, ledView(vm.state).result!!.ohms, 0.0)
    }
}
