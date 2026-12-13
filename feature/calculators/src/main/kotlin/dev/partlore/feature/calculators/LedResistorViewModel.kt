package dev.partlore.feature.calculators

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.core.calc.LedProblem
import dev.partlore.core.calc.LedResult
import dev.partlore.core.calc.SiPrefix
import dev.partlore.core.calc.ledResistor
import dev.partlore.core.calc.parseNumber
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import kotlinx.coroutines.launch
import java.math.BigDecimal

/** What is typed, as typed. [current] is in milliamps; 10 mA is the design's default. */
data class LedState(
    val supply: String = "",
    val led: String = "",
    val current: String = "10",
    val prefilledFrom: String? = null,
)

enum class LedField { Supply, Led, Current }

class LedActions(
    val onSupply: (String) -> Unit,
    val onLed: (String) -> Unit,
    val onCurrent: (String) -> Unit,
    val removePrefill: () -> Unit,
)

data class LedView(val errors: Map<LedField, CalcError>, val result: LedResult.Ok?)

class LedResistorViewModel(partId: String?, repository: ContentRepository) : ViewModel() {
    // Compose state, not a StateFlow: a text field must see each keystroke at once or it can drop letters.
    var state by mutableStateOf(LedState())
        private set

    init {
        if (partId != null) {
            viewModelScope.launch {
                val part = (repository.part(partId) as? ContentResult.Ok)?.value
                val level = part?.glance?.logicLevelV
                // Someone who typed before the part loaded keeps what they typed.
                if (part != null && level != null && state.supply.isEmpty()) {
                    val supply = BigDecimal.valueOf(level).stripTrailingZeros().toPlainString()
                    state = state.copy(supply = supply, prefilledFrom = part.name)
                }
            }
        }
    }

    fun onSupply(text: String) {
        state = state.copy(supply = text, prefilledFrom = null)
    }

    fun onLed(text: String) {
        state = state.copy(led = text)
    }

    fun onCurrent(text: String) {
        state = state.copy(current = text)
    }

    fun removePrefill() {
        state = state.copy(supply = "", prefilledFrom = null)
    }
}

/** Errors per field and the result. A blank field is no error yet: the person may still be typing. */
internal fun ledView(state: LedState): LedView {
    val texts = mapOf(LedField.Supply to state.supply, LedField.Led to state.led, LedField.Current to state.current)
    val numbers = texts.mapValues { parseNumber(it.value) }
    val errors =
        texts.mapNotNull { (field, text) ->
            val number = numbers.getValue(field)
            when {
                text.isBlank() -> null
                number == null -> field to CalcError.NotANumber
                number <= 0 -> field to CalcError.NotPositive
                else -> null
            }
        }.toMap()
    val values = LedField.entries.mapNotNull { numbers.getValue(it) }
    if (errors.isNotEmpty() || values.size < LedField.entries.size) return LedView(errors, null)
    val (supply, led, milliamps) = values
    return when (val result = ledResistor(supply, led, milliamps * SiPrefix.Milli.factor)) {
        is LedResult.Ok -> LedView(emptyMap(), result)
        is LedResult.Invalid -> LedView(mapOf(result.problem.toFieldError()), null)
    }
}

private fun LedProblem.toFieldError(): Pair<LedField, CalcError> = when (this) {
    LedProblem.SupplyNotPositive -> LedField.Supply to CalcError.NotPositive
    LedProblem.LedNotPositive -> LedField.Led to CalcError.NotPositive
    LedProblem.LedNotBelowSupply -> LedField.Led to CalcError.LedNotBelowSupply
    LedProblem.CurrentNotPositive -> LedField.Current to CalcError.NotPositive
    LedProblem.OutOfRange -> LedField.Current to CalcError.OutOfRange
}
