package dev.partlore.feature.calculators

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.partlore.core.calc.LedResult
import dev.partlore.core.designsystem.components.PlCalculatorField
import dev.partlore.core.designsystem.components.PlPrefillChip
import dev.partlore.core.designsystem.components.PlResult
import dev.partlore.core.designsystem.theme.PartloreTheme
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The LED resistor calculator; [partId] fills the supply with that part's logic level. */
@Composable
fun LedResistorRoute(
    partId: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LedResistorViewModel = koinViewModel(parameters = { parametersOf(partId) }),
) {
    val actions =
        remember(viewModel) {
            LedActions(viewModel::onSupply, viewModel::onLed, viewModel::onCurrent, viewModel::removePrefill)
        }
    LedResistorScreen(viewModel.state, actions, onBack, modifier)
}

@Composable
internal fun LedResistorScreen(
    state: LedState,
    actions: LedActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = remember(state) { ledView(state) }
    CalculatorPage(
        title = stringResource(R.string.calc_led_title),
        onBack = onBack,
        modifier = modifier,
        inputs = {
            state.prefilledFrom?.let {
                PlPrefillChip(
                    stringResource(R.string.calc_prefilled, it),
                    stringResource(R.string.calc_remove_prefill),
                    actions.removePrefill,
                )
            }
            PlCalculatorField(
                label = stringResource(R.string.calc_supply),
                value = state.supply,
                onValueChange = actions.onSupply,
                unit = CalcUnit.Volt.symbol,
                spokenUnit = stringResource(R.string.calc_volts),
                error = view.errors[LedField.Supply]?.let { errorText(it) },
            )
            PlCalculatorField(
                label = stringResource(R.string.calc_led_voltage),
                value = state.led,
                onValueChange = actions.onLed,
                unit = CalcUnit.Volt.symbol,
                spokenUnit = stringResource(R.string.calc_volts),
                error = view.errors[LedField.Led]?.let { errorText(it) },
                hint = stringResource(R.string.calc_led_voltage_hint),
            )
            PlCalculatorField(
                label = stringResource(R.string.calc_led_current),
                value = state.current,
                onValueChange = actions.onCurrent,
                unit = "m${CalcUnit.Amp.symbol}",
                spokenUnit = stringResource(R.string.calc_milliamps),
                error = view.errors[LedField.Current]?.let { errorText(it) },
            )
        },
        answer = {
            val result = view.result
            if (result != null) {
                LedAnswer(result)
            } else if (view.errors.isEmpty()) {
                Text(
                    stringResource(R.string.calc_led_waiting),
                    style = PartloreTheme.typography.bodyM,
                    color = PartloreTheme.colors.textSecondary,
                )
            }
            FormulaCard(stringResource(R.string.calc_led_formula))
            HowItWorks(stringResource(R.string.calc_led_explainer))
        },
    )
}

@Composable
private fun LedAnswer(result: LedResult.Ok) {
    val ohms = shown(result.ohms, CalcUnit.Ohm)
    PlResult(value = ohms.text, label = stringResource(R.string.calc_led_result), spoken = ohms.spoken)
    listOf(
        R.string.calc_led_exact to shown(result.exactOhms, CalcUnit.Ohm),
        R.string.calc_led_flows to shown(result.currentA, CalcUnit.Amp),
        R.string.calc_led_power to shown(result.powerW, CalcUnit.Watt),
    ).forEach { (line, value) -> ResultDetail(stringResource(line, value.text), stringResource(line, value.spoken)) }
}

@Composable
internal fun errorText(error: CalcError): String = stringResource(
    when (error) {
        CalcError.NotANumber -> R.string.calc_error_number
        CalcError.NotPositive -> R.string.calc_error_positive
        CalcError.LedNotBelowSupply -> R.string.calc_error_led_supply
        CalcError.OutOfRange -> R.string.calc_error_range
        else -> R.string.calc_error_number
    },
)
