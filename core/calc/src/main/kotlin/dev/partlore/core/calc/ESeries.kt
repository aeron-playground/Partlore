package dev.partlore.core.calc

import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/** Standard resistor values for one decade (IEC 60063), times ten so they stay whole numbers. */
class ESeries private constructor(val base: List<Int>) {
    companion object {
        val E12 = ESeries(listOf(10, 12, 15, 18, 22, 27, 33, 39, 47, 56, 68, 82))
        val E24 =
            ESeries(
                listOf(10, 11, 12, 13, 15, 16, 18, 20, 22, 24, 27, 30, 33, 36, 39, 43, 47, 51, 56, 62, 68, 75, 82, 91),
            )
    }
}

// Lets a value that float maths left a hair off the series (220.00000000000003) still match it.
internal const val EPSILON = 1e-9
private const val DECADE = 10.0

/** The smallest series value at or above [ohms]. The series starts at 1 Ω and has no top. */
fun ESeries.atLeast(ohms: Double): Double {
    require(ohms.isFinite()) { "Resistance must be finite: $ohms" }
    val startDecade = if (ohms <= 1.0) 0 else floor(log10(ohms)).toInt()
    return valuesFrom(startDecade).first { it >= ohms * (1 - EPSILON) }
}

/** Every series value from [fromOhms] to [toOhms], smallest first. */
fun ESeries.values(fromOhms: Double, toOhms: Double): List<Double> = valuesFrom(0)
    .dropWhile { it < fromOhms * (1 - EPSILON) }
    .takeWhile { it <= toOhms * (1 + EPSILON) }
    .toList()

private fun ESeries.valuesFrom(decade: Int): Sequence<Double> =
    generateSequence(decade) { it + 1 }.flatMap { d -> base.asSequence().map { value(it, d) } }

// Decade 0 is 1.0 to 9.1 Ω: divide there, so 91 gives 9.1 and not 9.100000000000001.
private fun value(base: Int, decade: Int): Double = if (decade == 0) base / DECADE else base * DECADE.pow(decade - 1)
