package dev.partlore.feature.compare

import dev.partlore.core.model.SpecRow
import dev.partlore.core.model.formatSpec

/** One spec across the chosen parts. A null value means that part doesn't list it. */
data class CompareRow(val key: String, val label: String, val values: List<String?>, val differs: Boolean)

/** Lines specs up by key: the first part's order, then keys only later parts have. */
internal fun compareRows(columns: List<List<SpecRow>>): List<CompareRow> {
    val all = columns.flatten()
    return all.map { it.key }.distinct().map { key ->
        val values = columns.map { rows ->
            rows.filter { it.key == key }.ifEmpty { null }?.joinToString("\n", transform = ::cell)
        }
        CompareRow(key, all.first { it.key == key }.label, values, differs = values.distinct().size > 1)
    }
}

// The condition stays with its value: "5 V (USB)" and "3.3 V (3V3 pin)" are different facts.
private fun cell(row: SpecRow): String = row.condition?.let { "${formatSpec(row)} ($it)" } ?: formatSpec(row)
