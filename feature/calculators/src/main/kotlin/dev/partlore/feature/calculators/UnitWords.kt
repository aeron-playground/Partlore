package dev.partlore.feature.calculators

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.partlore.core.calc.SiPrefix
import dev.partlore.core.calc.scale

// Significant digits shown. Volts get one more, so 3.297 V reads as under a 3.3 V target.
private const val DIGITS = 3
private const val VOLT_DIGITS = 4

enum class CalcUnit(val symbol: String, val prefixes: List<SiPrefix>, val significant: Int) {
    Ohm("Ω", listOf(SiPrefix.None, SiPrefix.Kilo, SiPrefix.Mega), DIGITS),
    Volt("V", listOf(SiPrefix.None), VOLT_DIGITS),
    Amp("A", listOf(SiPrefix.Micro, SiPrefix.Milli, SiPrefix.None), DIGITS),
    Watt("W", listOf(SiPrefix.Milli, SiPrefix.None), DIGITS),
}

/** A value for the screen ("4.7 kΩ") and for TalkBack ("4.7 kilohms"). */
data class Shown(val text: String, val spoken: String)

private val SPOKEN =
    mapOf(
        (CalcUnit.Ohm to SiPrefix.None) to R.string.calc_spoken_ohms,
        (CalcUnit.Ohm to SiPrefix.Kilo) to R.string.calc_spoken_kilohms,
        (CalcUnit.Ohm to SiPrefix.Mega) to R.string.calc_spoken_megohms,
        (CalcUnit.Volt to SiPrefix.None) to R.string.calc_spoken_volts,
        (CalcUnit.Amp to SiPrefix.Micro) to R.string.calc_spoken_microamps,
        (CalcUnit.Amp to SiPrefix.Milli) to R.string.calc_spoken_milliamps,
        (CalcUnit.Amp to SiPrefix.None) to R.string.calc_spoken_amps,
        (CalcUnit.Watt to SiPrefix.Milli) to R.string.calc_spoken_milliwatts,
        (CalcUnit.Watt to SiPrefix.None) to R.string.calc_spoken_watts,
    )

@Composable
fun shown(value: Double, unit: CalcUnit): Shown {
    val scaled = scale(value, unit.prefixes, unit.significant)
    val text = "${scaled.number} ${scaled.prefix.symbol}${unit.symbol}"
    val spoken = SPOKEN[unit to scaled.prefix]?.let { stringResource(it, scaled.number) } ?: text
    return Shown(text, spoken)
}
