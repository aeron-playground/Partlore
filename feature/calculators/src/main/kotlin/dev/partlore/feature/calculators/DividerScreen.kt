package dev.partlore.feature.calculators

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import dev.partlore.core.calc.DividerResult
import dev.partlore.core.designsystem.components.PlCalculatorField
import dev.partlore.core.designsystem.components.PlResult
import dev.partlore.core.designsystem.components.PlSegmented
import org.koin.compose.viewmodel.koinViewModel

/** The voltage divider: V out from two resistors, or a standard pair for a target. */
@Composable
fun DividerRoute(onBack: () -> Unit, modifier: Modifier = Modifier, viewModel: DividerViewModel = koinViewModel()) {
    val actions =
        remember(viewModel) {
            DividerActions(viewModel::onMode, viewModel::onVin, viewModel::onR1, viewModel::onR2, viewModel::onTarget)
        }
    DividerScreen(viewModel.state, actions, onBack, modifier)
}

@Composable
internal fun DividerScreen(
    state: DividerState,
    actions: DividerActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = remember(state) { dividerView(state) }
    val modes = DividerMode.entries
    CalculatorPage(
        title = stringResource(R.string.calc_divider_title),
        onBack = onBack,
        modifier = modifier,
        inputs = {
            PlSegmented(
                options = listOf(
                    stringResource(R.string.calc_divider_find),
                    stringResource(R.string.calc_divider_pick),
                ),
                selectedIndex = modes.indexOf(state.mode),
                onSelect = { actions.onMode(modes[it]) },
            )
            VoltField(R.string.calc_divider_vin, state.vin, actions.onVin, view.errors[DividerField.Vin])
            if (state.mode == DividerMode.FindVout) {
                OhmField(
                    R.string.calc_divider_r1_field,
                    state.r1,
                    actions.onR1,
                    view.errors[DividerField.R1],
                    hint = true,
                )
                OhmField(R.string.calc_divider_r2_field, state.r2, actions.onR2, view.errors[DividerField.R2])
            } else {
                VoltField(
                    R.string.calc_divider_target,
                    state.target,
                    actions.onTarget,
                    view.errors[DividerField.Target],
                )
            }
        },
        answer = {
            val result = view.result
            if (result != null) {
                DividerAnswer(result, state.mode)
            } else if (view.errors.isEmpty()) {
                Waiting()
            }
            FormulaCard(stringResource(R.string.calc_divider_formula))
            HowItWorks(stringResource(R.string.calc_divider_explainer))
        },
    )
}

@Composable
private fun VoltField(label: Int, value: String, onChange: (String) -> Unit, error: CalcError?) = PlCalculatorField(
    label = stringResource(label),
    value = value,
    onValueChange = onChange,
    unit = CalcUnit.Volt.symbol,
    spokenUnit = stringResource(R.string.calc_volts),
    error = error?.let { errorText(it) },
)

// Letters are part of a resistance ("4k7"), so these get the full keyboard.
@Composable
private fun OhmField(label: Int, value: String, onChange: (String) -> Unit, error: CalcError?, hint: Boolean = false) =
    PlCalculatorField(
        label = stringResource(label),
        value = value,
        onValueChange = onChange,
        unit = CalcUnit.Ohm.symbol,
        spokenUnit = stringResource(R.string.calc_ohms),
        error = error?.let { errorText(it) },
        hint = if (hint) stringResource(R.string.calc_divider_r1_hint) else null,
        keyboard = KeyboardType.Text,
    )

@Composable
private fun DividerAnswer(result: DividerResult.Ok, mode: DividerMode) {
    if (mode == DividerMode.PickResistors) {
        Value(R.string.calc_divider_r1, result.r1, CalcUnit.Ohm)
        Value(R.string.calc_divider_r2, result.r2, CalcUnit.Ohm)
    }
    Value(R.string.calc_divider_vout, result.vOut, CalcUnit.Volt)
    val current = shown(result.currentA, CalcUnit.Amp)
    ResultDetail(
        stringResource(R.string.calc_divider_current, current.text),
        stringResource(R.string.calc_divider_current, current.spoken),
    )
}

@Composable
private fun Value(label: Int, value: Double, unit: CalcUnit) {
    val shown = shown(value, unit)
    PlResult(value = shown.text, label = stringResource(label), spoken = shown.spoken)
}
