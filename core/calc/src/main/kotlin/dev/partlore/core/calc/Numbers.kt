package dev.partlore.core.calc

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

// Digits only: Kotlin's own parser also takes "3f" and hex like "0x1p3".
private val PLAIN_NUMBER = Regex("""[+-]?(\d+\.?\d*|\.\d+)([eE][+-]?\d+)?""")

// "4k7" is 4.7 kΩ: the letter stands where the decimal point goes.
private val OHMS = Regex("""(\d*\.?\d*)\s*([kKMR]?)(\d*)""")
private val OHM_WORD = Regex("""\s*(?i:ohms?|Ω)$""")

// "4,700" could be 4.7 or 4700, so a comma before exactly three digits is refused.
private val THOUSANDS = Regex("""[+-]?[1-9]\d{0,2},\d{3}(\D.*)?""")

/** The text with its decimal comma made a point. Null when the comma may separate thousands. */
private fun commaAsPoint(text: String): String? = text.trim().takeUnless(THOUSANDS::matches)?.replace(',', '.')

/** A number as people type it: "3.3" or "3,3". Null for anything half-typed or not finite. */
fun parseNumber(text: String): Double? =
    commaAsPoint(text)?.takeIf(PLAIN_NUMBER::matches)?.toDouble()?.takeIf { it.isFinite() }

/** A resistance in ohms: "470", "470R", "4.7k", "4k7", "1M", "2.2 kΩ". Lowercase "m" is refused. */
fun parseOhms(text: String): Double? {
    val clean = commaAsPoint(text)?.replace(OHM_WORD, "")?.trim()
    val (whole, letter, after) = clean?.let(OHMS::matchEntire)?.destructured ?: return null
    val number =
        when {
            after.isEmpty() -> parseNumber(whole)
            letter.isEmpty() || '.' in whole -> null
            else -> parseNumber("$whole.$after")
        }
    val factor =
        when (letter) {
            "M" -> SiPrefix.Mega.factor
            "k", "K" -> SiPrefix.Kilo.factor
            else -> 1.0
        }
    return number?.times(factor)?.takeIf { it.isFinite() }
}

private const val MICRO = 1e-6
private const val MILLI = 1e-3
private const val KILO = 1e3
private const val MEGA = 1e6

enum class SiPrefix(val symbol: String, val factor: Double) {
    Micro("µ", MICRO),
    Milli("m", MILLI),
    None("", 1.0),
    Kilo("k", KILO),
    Mega("M", MEGA),
}

/** A number ready to show next to its prefix: "4.7" and [SiPrefix.Kilo] for 4.7 kΩ. */
data class Scaled(val number: String, val prefix: SiPrefix)

/** Rounds to [significant] digits, then takes the biggest prefix that keeps the number ≥ 1. */
fun scale(value: Double, prefixes: List<SiPrefix>, significant: Int): Scaled {
    val rounded = BigDecimal.valueOf(value).round(MathContext(significant, RoundingMode.HALF_UP))
    val sorted = prefixes.sortedBy { it.factor }
    val prefix = sorted.lastOrNull { rounded.abs() >= BigDecimal.valueOf(it.factor) } ?: sorted.first()
    val number = rounded.divide(BigDecimal.valueOf(prefix.factor)).stripTrailingZeros().toPlainString()
    return Scaled(number, prefix)
}
