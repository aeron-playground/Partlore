package dev.partlore.core.calc

sealed interface LedResult {
    /** [currentA] and [powerW] are what flows through the E12 value [ohms], not through [exactOhms]. */
    data class Ok(val exactOhms: Double, val ohms: Double, val currentA: Double, val powerW: Double) : LedResult

    data class Invalid(val problem: LedProblem) : LedResult
}

enum class LedProblem { SupplyNotPositive, LedNotPositive, LedNotBelowSupply, CurrentNotPositive, OutOfRange }

/** The next E12 resistor up, so the LED current stays at or below [currentA]. */
fun ledResistor(supplyV: Double, ledV: Double, currentA: Double): LedResult {
    val drop = supplyV - ledV
    val exact = drop / currentA // R = (V supply − V LED) / I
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
    val ok = LedResult.Ok(exactOhms = exact, ohms = ohms, currentA = current, powerW = drop * current)
    // Rounding up or multiplying can pass the largest double even when every input is finite.
    return if (ok.isFinite()) ok else LedResult.Invalid(LedProblem.OutOfRange)
}

private fun LedResult.Ok.isFinite() = listOf(exactOhms, ohms, currentA, powerW).all(Double::isFinite)
