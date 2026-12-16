package dev.partlore.feature.calculators

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dev.partlore.core.calc.DividerProblem
import dev.partlore.core.calc.DividerResult
import dev.partlore.core.calc.dividerOut
import dev.partlore.core.calc.dividerPick
import dev.partlore.core.calc.parseNumber
import dev.partlore.core.calc.parseOhms

enum class DividerMode { FindVout, PickResistors }

enum class DividerField(val ohms: Boolean = false) { Vin, R1(ohms = true), R2(ohms = true), Target }

/** What is typed, as typed. Switching mode keeps every field, so switching back loses nothing. */
data class DividerState(
    val mode: DividerMode = DividerMode.FindVout,
    val vin: String = "",
    val r1: String = "",
    val r2: String = "",
    val target: String = "",
)

class DividerActions(
    val onMode: (DividerMode) -> Unit,
    val onVin: (String) -> Unit,
    val onR1: (String) -> Unit,
    val onR2: (String) -> Unit,
    val onTarget: (String) -> Unit,
)

data class DividerView(val errors: Map<DividerField, CalcError>, val result: DividerResult.Ok?)

class DividerViewModel : ViewModel() {
    // Compose state, like the LED screen: each keystroke lands at once.
    var state by mutableStateOf(DividerState())
        private set

    fun onMode(mode: DividerMode) {
        state = state.copy(mode = mode)
    }

    fun onVin(text: String) {
        state = state.copy(vin = text)
    }

    fun onR1(text: String) {
        state = state.copy(r1 = text)
    }

    fun onR2(text: String) {
        state = state.copy(r2 = text)
    }

    fun onTarget(text: String) {
        state = state.copy(target = text)
    }
}

/** Errors per field and the result, for the fields the current mode shows. */
internal fun dividerView(state: DividerState): DividerView {
    val fields = state.mode.fields()
    val values = fields.associateWith { it.parse(state.text(it)) }
    val errors =
        fields.mapNotNull { field ->
            val unreadable = if (field.ohms) CalcError.NotAResistance else CalcError.NotANumber
            inputError(state.text(field), values[field], unreadable)?.let { field to it }
        }.toMap()
    val numbers = values.values.filterNotNull()
    if (errors.isNotEmpty() || numbers.size < fields.size) return DividerView(errors, null)
    val result =
        if (state.mode == DividerMode.FindVout) {
            val (vin, r1, r2) = numbers
            dividerOut(vin, r1, r2)
        } else {
            val (vin, target) = numbers
            dividerPick(vin, target)
        }
    return when (result) {
        is DividerResult.Ok -> DividerView(emptyMap(), result)
        is DividerResult.Invalid -> DividerView(mapOf(result.problem.toFieldError(state.mode)), null)
    }
}

private fun DividerMode.fields() = when (this) {
    DividerMode.FindVout -> listOf(DividerField.Vin, DividerField.R1, DividerField.R2)
    DividerMode.PickResistors -> listOf(DividerField.Vin, DividerField.Target)
}

private fun DividerField.parse(text: String) = if (ohms) parseOhms(text) else parseNumber(text)

private fun DividerState.text(field: DividerField) = when (field) {
    DividerField.Vin -> vin
    DividerField.R1 -> r1
    DividerField.R2 -> r2
    DividerField.Target -> target
}

private fun DividerProblem.toFieldError(mode: DividerMode): Pair<DividerField, CalcError> {
    val typed = if (mode == DividerMode.FindVout) DividerField.R1 else DividerField.Target
    return when (this) {
        DividerProblem.InputNotPositive -> DividerField.Vin to CalcError.NotPositive
        DividerProblem.ResistorNotPositive -> DividerField.R1 to CalcError.NotPositive
        DividerProblem.TargetNotPositive -> DividerField.Target to CalcError.NotPositive
        DividerProblem.TargetNotBelowInput -> DividerField.Target to CalcError.TargetNotBelowInput
        DividerProblem.NoPair -> DividerField.Target to CalcError.NoPair
        DividerProblem.OutOfRange -> typed to CalcError.OutOfRange
    }
}
