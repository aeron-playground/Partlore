package dev.partlore.core.calc

import org.junit.Assert.assertEquals
import org.junit.Test

// Expected values come from an exact-fraction brute force, not from this code.
class LedResistorTest {
    private fun assertLed(result: LedResult, exact: Double, ohms: Double, milliamps: Double, milliwatts: Double) {
        val ok = result as LedResult.Ok
        assertEquals(exact, ok.exactOhms, exact * 1e-6)
        assertEquals(ohms, ok.ohms, 0.0)
        assertEquals(milliamps, ok.currentA * 1000, milliamps * 1e-4)
        assertEquals(milliwatts, ok.powerW * 1000, milliwatts * 1e-4)
    }

    @Test
    fun redLedOnFiveVolts() = assertLed(ledResistor(5.0, 2.0, 0.010), 300.0, 330.0, 9.0909, 27.2727)

    @Test
    fun redLedOnThreePointThreeVolts() = assertLed(ledResistor(3.3, 2.0, 0.010), 130.0, 150.0, 8.6667, 11.2667)

    @Test
    fun brightLedOnFiveVolts() = assertLed(ledResistor(5.0, 3.2, 0.020), 90.0, 100.0, 18.0, 32.4)

    @Test
    fun exactValueOnTheSeriesIsKept() = assertLed(ledResistor(5.0, 2.8, 0.010), 220.0, 220.0, 10.0, 22.0)

    @Test
    fun twelveVoltsGivesOneKilohm() = assertLed(ledResistor(12.0, 2.0, 0.010), 1000.0, 1000.0, 10.0, 100.0)

    @Test
    fun roundingUpCrossesIntoTheNextDecade() = assertLed(ledResistor(5.0, 1.8, 0.0035), 914.2857, 1000.0, 3.2, 10.24)

    @Test
    fun invalidInputsSayWhy() {
        assertEquals(LedResult.Invalid(LedProblem.LedNotBelowSupply), ledResistor(3.3, 3.3, 0.010))
        assertEquals(LedResult.Invalid(LedProblem.CurrentNotPositive), ledResistor(5.0, 2.0, 0.0))
        assertEquals(LedResult.Invalid(LedProblem.SupplyNotPositive), ledResistor(-5.0, 2.0, 0.010))
        assertEquals(LedResult.Invalid(LedProblem.LedNotPositive), ledResistor(5.0, 0.0, 0.010))
    }

    // A tiny current overflows R to infinity: say so instead of crashing.
    @Test
    fun hugeResultIsOutOfRange() {
        assertEquals(LedResult.Invalid(LedProblem.OutOfRange), ledResistor(5.0, 2.0, 1e-320))
    }

    // Finite inputs can still round or multiply past the largest double.
    @Test
    fun aResultPastTheLargestDoubleIsOutOfRange() {
        assertEquals(LedResult.Invalid(LedProblem.OutOfRange), ledResistor(1.7e308, 1.0, 1.0))
        assertEquals(LedResult.Invalid(LedProblem.OutOfRange), ledResistor(1e300, 1.0, 1e9))
    }
}
