package dev.partlore.core.calc

import org.junit.Assert.assertEquals
import org.junit.Test

// Expected values come from an exact-fraction brute force, not from this code.
class DividerTest {
    private fun assertDivider(result: DividerResult, r1: Double, r2: Double, vOut: Double, milliamps: Double) {
        val ok = result as DividerResult.Ok
        assertEquals(r1, ok.r1, 0.0)
        assertEquals(r2, ok.r2, 0.0)
        assertEquals(vOut, ok.vOut, vOut * 1e-5)
        assertEquals(milliamps, ok.currentA * 1000, milliamps * 1e-4)
    }

    @Test
    fun outHalvesWithEqualResistors() = assertDivider(dividerOut(5.0, 10e3, 10e3), 10e3, 10e3, 2.5, 0.25)

    @Test
    fun outQuartersTwelveVolts() = assertDivider(dividerOut(12.0, 30e3, 10e3), 30e3, 10e3, 3.0, 0.3)

    @Test
    fun outFromSmallResistors() = assertDivider(dividerOut(3.3, 1e3, 2e3), 1e3, 2e3, 2.2, 1.1)

    @Test
    fun outFromOddResistors() = assertDivider(dividerOut(9.0, 47e3, 22e3), 47e3, 22e3, 2.86957, 0.13043)

    @Test
    fun outFromTwentyFourVolts() = assertDivider(dividerOut(24.0, 100e3, 4.7e3), 100e3, 4.7e3, 1.07736, 0.22923)

    @Test
    fun pickFiveVoltsToThreePointThree() = assertDivider(dividerPick(5.0, 3.3), 4.7e3, 9.1e3, 3.29710, 0.36232)

    @Test
    fun pickTwelveVoltsToThreePointThree() = assertDivider(dividerPick(12.0, 3.3), 24e3, 9.1e3, 3.29909, 0.36254)

    // Many pairs hit 2.5 V exactly: the smallest total wins.
    @Test
    fun pickTiesGoToTheSmallestTotal() = assertDivider(dividerPick(5.0, 2.5), 5.1e3, 5.1e3, 2.5, 0.49020)

    @Test
    fun pickExactEighth() = assertDivider(dividerPick(24.0, 3.0), 9.1e3, 1.3e3, 3.0, 2.30769)

    @Test
    fun pickNeverGoesOverTheTarget() = assertDivider(dividerPick(3.3, 1.0), 30e3, 13e3, 0.99767, 0.07674)

    @Test
    fun pickSmallTarget() = assertDivider(dividerPick(9.0, 1.1), 13e3, 1.8e3, 1.09459, 0.60811)

    @Test
    fun invalidInputsSayWhy() {
        assertEquals(DividerResult.Invalid(DividerProblem.ResistorNotPositive), dividerOut(5.0, 0.0, 10e3))
        assertEquals(DividerResult.Invalid(DividerProblem.InputNotPositive), dividerOut(0.0, 10e3, 10e3))
        assertEquals(DividerResult.Invalid(DividerProblem.TargetNotBelowInput), dividerPick(5.0, 5.0))
        assertEquals(DividerResult.Invalid(DividerProblem.TargetNotPositive), dividerPick(5.0, 0.0))
        assertEquals(DividerResult.Invalid(DividerProblem.InputNotPositive), dividerPick(0.0, 1.0))
        assertEquals(DividerResult.Invalid(DividerProblem.NoPair), dividerPick(24.0, 1e-6))
    }

    @Test
    fun hugeResistorsAreOutOfRange() {
        assertEquals(DividerResult.Invalid(DividerProblem.OutOfRange), dividerOut(5.0, 1e308, 1e308))
    }

    @Test
    fun aCurrentPastTheLargestDoubleIsOutOfRange() {
        assertEquals(DividerResult.Invalid(DividerProblem.OutOfRange), dividerOut(1e308, 0.1, 0.1))
    }
}
