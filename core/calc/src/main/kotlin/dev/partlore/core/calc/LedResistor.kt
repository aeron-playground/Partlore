package dev.partlore.core.calc

sealed interface LedResult {
    /** [ohms] is the E12 value; [currentA] and [powerW] are what flows with it, not with [exactOhms]. */
    data class Ok(val exactOhms: Double, val ohms: Double, val currentA: Double, val powerW: Double) : LedResult

    data class Invalid(val problem: LedProblem) : LedResult
}

enum class LedProblem { SupplyNotPositive, LedNotPositive, LedNotBelowSupply, CurrentNotPositive, OutOfRange }

/** The next E12 resistor up for an LED, so the current stays at or below [currentA]. R = (V supply − V LED) / I. */
fun ledResistor(supplyV: Double, ledV: Double, currentA: Double): LedResult {
    val drop = supplyV - ledV
    val exact = drop / currentA
    val problem =
        when {
            supplyV <= 0 -> LedProblem.SupplyNotPositive
            ledV <= 0 -> LedProblem.LedNotPositive
            ledV >= supplyV -> LedProblem.LedNotBelowSupply
            currentA <= 0 -> LedProblem.CurrentNotPositive
            !exact.isFinite() -> LedProblem.OutOfRange
            else -> null
        }
    if (problem != null) return LedResult.Invalid(problem)
    val ohms = ESeries.E12.atLeast(exact)
    val current = drop / ohms
    return LedResult.Ok(exactOhms = exact, ohms = ohms, currentA = current, powerW = drop * current)
}
