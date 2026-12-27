package dev.partlore.core.model

import java.math.BigDecimal

/** The words for a spec value: "3 – 3.6 V (typ 3.3)", "≤ 240 mA", "3.3 V", or the text as written. */
fun formatSpec(row: SpecRow): String = row.text ?: formatNumbers(row)

/** The value with its condition: "5 V (USB)" and "3.3 V (3V3 pin)" are different facts. */
fun formatSpecWithCondition(row: SpecRow): String = row.condition?.let { "${formatSpec(row)} ($it)" } ?: formatSpec(row)

private fun formatNumbers(row: SpecRow): String {
    val unit = row.unit?.let { " $it" }.orEmpty()
    val number = row.number
    val min = row.min
    val max = row.max
    val typ = row.typ?.let(::plainNumber)
    val range =
        when {
            number != null -> plainNumber(number)
            min != null && max != null -> "${plainNumber(min)} – ${plainNumber(max)}"
            min != null -> "≥ ${plainNumber(min)}"
            max != null -> "≤ ${plainNumber(max)}"
            else -> null
        }
    return when {
        range == null && typ == null -> ""
        range == null -> "$typ$unit"
        typ == null || number != null -> "$range$unit"
        else -> "$range$unit (typ $typ)"
    }
}

/** 3.0 → "3", 3.30 → "3.3", 2.4E8 → "240000000": no trailing zeros and no exponent. */
fun plainNumber(value: Double): String = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
