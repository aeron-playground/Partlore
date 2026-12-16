package dev.partlore.feature.calculators

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DividerViewModelTest {
    private val vm = DividerViewModel()

    @Test
    fun findVout() {
        vm.onVin("5")
        vm.onR1("10k")
        vm.onR2("10k")
        assertEquals(2.5, dividerView(vm.state).result!!.vOut, 1e-12)
    }

    @Test
    fun pickResistors() {
        vm.onMode(DividerMode.PickResistors)
        vm.onVin("5")
        vm.onTarget("3.3")
        val result = dividerView(vm.state).result!!
        assertEquals(4700.0, result.r1, 0.0)
        assertEquals(9100.0, result.r2, 0.0)
    }

    @Test
    fun modeSwitchKeepsInput() {
        vm.onR1("4k7")
        vm.onMode(DividerMode.PickResistors)
        vm.onMode(DividerMode.FindVout)
        assertEquals("4k7", vm.state.r1)
    }

    @Test
    fun targetAtInputShowsMessage() {
        vm.onMode(DividerMode.PickResistors)
        vm.onVin("5")
        vm.onTarget("5")
        val view = dividerView(vm.state)
        assertEquals(CalcError.TargetNotBelowInput, view.errors[DividerField.Target])
        assertNull(view.result)
    }

    @Test
    fun aTinyTargetHasNoPair() {
        vm.onMode(DividerMode.PickResistors)
        vm.onVin("5")
        vm.onTarget("0.000001") // Below 5 V × 1 Ω ÷ 910 kΩ, the lowest pair.
        assertEquals(CalcError.NoPair, dividerView(vm.state).errors[DividerField.Target])
    }

    // A lowercase m would mean milliohms, so it is refused rather than read as mega.
    @Test
    fun aBadResistanceShowsError() {
        vm.onR1("4m7")
        assertEquals(CalcError.NotAResistance, dividerView(vm.state).errors[DividerField.R1])
    }

    // The hidden field of the other mode must not block or flag anything.
    @Test
    fun theOtherModesFieldIsIgnored() {
        vm.onTarget("nope")
        vm.onVin("5")
        vm.onR1("10k")
        vm.onR2("10k")
        val view = dividerView(vm.state)
        assertTrue(view.errors.isEmpty())
        assertEquals(2.5, view.result!!.vOut, 1e-12)
    }
}
