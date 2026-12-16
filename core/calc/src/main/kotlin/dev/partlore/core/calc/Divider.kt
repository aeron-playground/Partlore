package dev.partlore.core.calc

sealed interface DividerResult {
    data class Ok(val r1: Double, val r2: Double, val vOut: Double, val currentA: Double) : DividerResult

    data class Invalid(val problem: DividerProblem) : DividerResult
}

enum class DividerProblem {
    InputNotPositive,
    ResistorNotPositive,
    TargetNotPositive,
    TargetNotBelowInput,
    NoPair,
    OutOfRange,
}

// Pick mode tries E24 pairs whose total sits in this range.
private const val PICK_MIN_TOTAL = 10e3
private const val PICK_MAX_TOTAL = 1e6
private const val PICK_MAX_ONE = 910e3
private val PICK_VALUES by lazy { ESeries.E24.values(1.0, PICK_MAX_ONE) }

/** V out = V in × R2 / (R1 + R2), and the current through the pair. */
fun dividerOut(vIn: Double, r1: Double, r2: Double): DividerResult {
    val total = r1 + r2
    val problem =
        when {
            vIn <= 0 -> DividerProblem.InputNotPositive
            r1 <= 0 || r2 <= 0 -> DividerProblem.ResistorNotPositive
            !total.isFinite() -> DividerProblem.OutOfRange
            else -> null
        }
    // A tiny total can push the current past the largest double. V out never passes V in.
    return problem?.let(DividerResult::Invalid)
        ?: pair(vIn, r1, r2).takeIf { it.currentA.isFinite() }
        ?: DividerResult.Invalid(DividerProblem.OutOfRange)
}

/** The E24 pair with the highest V out at or below [targetV]. Ties go to the smaller total. */
fun dividerPick(vIn: Double, targetV: Double): DividerResult {
    val problem =
        when {
            vIn <= 0 -> DividerProblem.InputNotPositive
            targetV <= 0 -> DividerProblem.TargetNotPositive
            targetV >= vIn -> DividerProblem.TargetNotBelowInput
            else -> null
        }
    if (problem != null) return DividerResult.Invalid(problem)
    val best =
        PICK_VALUES.asSequence()
            .flatMap { r1 -> PICK_VALUES.asSequence().map { r2 -> r1 to r2 } }
            .filter { (r1, r2) -> r1 + r2 in PICK_MIN_TOTAL..PICK_MAX_TOTAL }
            .map { (r1, r2) -> pair(vIn, r1, r2) }
            .filter { it.vOut <= targetV * (1 + EPSILON) }
            .reduceOrNull { best, next -> if (next.beats(best)) next else best }
    return best ?: DividerResult.Invalid(DividerProblem.NoPair)
}

private fun pair(vIn: Double, r1: Double, r2: Double): DividerResult.Ok {
    val total = r1 + r2
    return DividerResult.Ok(r1 = r1, r2 = r2, vOut = vIn * (r2 / total), currentA = vIn / total)
}

// A smaller total is a stiffer divider: a load pulls its V out down less.
private fun DividerResult.Ok.beats(other: DividerResult.Ok): Boolean =
    vOut > other.vOut * (1 + EPSILON) || (vOut >= other.vOut * (1 - EPSILON) && r1 + r2 < other.r1 + other.r2)
