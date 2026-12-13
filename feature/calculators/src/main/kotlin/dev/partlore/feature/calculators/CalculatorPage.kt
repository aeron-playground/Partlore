package dev.partlore.feature.calculators

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.partlore.core.designsystem.components.PlCard
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme

/** A calculator's page: the inputs, then the answer. From the expanded width up they sit side by side. */
@Composable
internal fun CalculatorPage(
    title: String,
    onBack: () -> Unit,
    inputs: @Composable ColumnScope.() -> Unit,
    answer: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = PartloreTheme.spacing
    val gap = Arrangement.spacedBy(spacing.space16)
    val pane = Modifier.padding(start = spacing.space16, end = spacing.space16, bottom = spacing.space32)
    Column(modifier.fillMaxSize().background(PartloreTheme.colors.bg)) {
        PlTopBar(title = title, onBack = onBack)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth >= PartloreLayout.expandedWidth) {
                Row(Modifier.fillMaxSize()) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).then(pane), gap, content = inputs)
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).then(pane), gap, content = answer)
                }
            } else {
                Column(Modifier.verticalScroll(rememberScrollState()).then(pane), gap) {
                    inputs()
                    answer()
                }
            }
        }
    }
}

/** One line under the result, like "Current: 9.09 mA"; TalkBack hears the units as words. */
@Composable
internal fun ResultDetail(text: String, spoken: String) {
    Text(
        text,
        Modifier.semantics { contentDescription = spoken },
        style = PartloreTheme.typography.monoM,
        color = PartloreTheme.colors.textPrimary,
    )
}

@Composable
internal fun FormulaCard(formula: String) {
    PlCard(Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.calc_formula),
            style = PartloreTheme.typography.label,
            color = PartloreTheme.colors.textSecondary,
        )
        Text(formula, style = PartloreTheme.typography.monoM, color = PartloreTheme.colors.textPrimary)
    }
}

@Composable
internal fun HowItWorks(text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(PartloreTheme.spacing.space8)) {
        Text(
            stringResource(R.string.calc_how_it_works),
            Modifier.semantics { heading() },
            style = PartloreTheme.typography.title,
            color = PartloreTheme.colors.textPrimary,
        )
        Text(text, style = PartloreTheme.typography.bodyM, color = PartloreTheme.colors.textPrimary)
    }
}

/** Shown until every field has a value. */
@Composable
internal fun Waiting() {
    Text(
        stringResource(R.string.calc_waiting),
        style = PartloreTheme.typography.bodyM,
        color = PartloreTheme.colors.textSecondary,
    )
}

/** Why a typed value can't be used, or null. Blank is no error yet: the person may still be typing. */
internal fun inputError(text: String, value: Double?, unreadable: CalcError = CalcError.NotANumber): CalcError? = when {
    text.isBlank() -> null
    value == null -> unreadable
    value <= 0 -> CalcError.NotPositive
    else -> null
}

/** Errors the calculators share, plus the ones only one calculator can hit. */
enum class CalcError {
    NotANumber,
    NotAResistance,
    NotPositive,
    LedNotBelowSupply,
    TargetNotBelowInput,
    NoPair,
    OutOfRange,
}
