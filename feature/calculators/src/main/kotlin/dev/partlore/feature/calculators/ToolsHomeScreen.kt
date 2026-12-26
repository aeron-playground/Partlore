package dev.partlore.feature.calculators

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import dev.partlore.core.designsystem.components.PlResultRow
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.theme.PartloreTheme

/** The Tools tab's start page: a list of the calculators. */
@Composable
fun ToolsHomeRoute(
    onOpenLedResistor: () -> Unit,
    onOpenDivider: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenPicker: () -> Unit,
    onOpenGlossary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(PartloreTheme.colors.bg)) {
        PlTopBar(title = stringResource(R.string.calc_tools_title), large = true)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            SectionTitle(R.string.calc_tools_parts)
            ToolRow(R.string.calc_compare_title, R.string.calc_tools_compare_detail, onOpenCompare)
            ToolRow(R.string.calc_picker_title, R.string.calc_tools_picker_detail, onOpenPicker)
            SectionTitle(R.string.calc_tools_calculators)
            ToolRow(R.string.calc_led_title, R.string.calc_tools_led_detail, onOpenLedResistor)
            ToolRow(R.string.calc_divider_title, R.string.calc_tools_divider_detail, onOpenDivider)
            SectionTitle(R.string.calc_tools_learn)
            ToolRow(R.string.calc_glossary_title, R.string.calc_tools_glossary_detail, onOpenGlossary)
        }
    }
}

@Composable
private fun ToolRow(@StringRes title: Int, @StringRes detail: Int, onClick: () -> Unit) =
    PlResultRow(AnnotatedString(stringResource(title)), stringResource(detail), onClick)

@Composable
private fun SectionTitle(@StringRes text: Int) {
    val spacing = PartloreTheme.spacing
    Text(
        text = stringResource(text),
        style = PartloreTheme.typography.title,
        color = PartloreTheme.colors.textPrimary,
        modifier =
        Modifier
            .padding(start = spacing.space16, end = spacing.space16, top = spacing.space16, bottom = spacing.space4)
            .semantics { heading() },
    )
}
