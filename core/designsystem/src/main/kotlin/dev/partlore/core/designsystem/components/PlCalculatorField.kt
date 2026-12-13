package dev.partlore.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreStroke
import dev.partlore.core.designsystem.theme.PartloreTheme

/** A number input with its unit after the value. TalkBack reads "label, spokenUnit" on the field itself. */
@Composable
fun PlCalculatorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    modifier: Modifier = Modifier,
    spokenUnit: String = unit, // "volts" where the screen shows "V".
    error: String? = null,
    hint: String? = null,
    keyboard: KeyboardType = KeyboardType.Decimal, // Text for resistances like "4k7".
) {
    val colors = PartloreTheme.colors
    val spacing = PartloreTheme.spacing
    val typography = PartloreTheme.typography
    val shape = PartloreTheme.shapes.sm
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.space4)) {
        Text(label, Modifier.clearAndSetSemantics {}, style = typography.label, color = colors.textPrimary)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier =
            Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "$label, $spokenUnit"
                    if (error != null) error(error)
                },
            textStyle = typography.monoM.copy(color = colors.textPrimary),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboard,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next,
            ),
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { field ->
                Row(
                    Modifier
                        .heightIn(min = PartloreLayout.touchTarget)
                        .clip(shape)
                        .background(colors.surfaceSunken)
                        .border(PartloreStroke.hairline, if (error != null) colors.danger else colors.outline, shape)
                        .padding(horizontal = spacing.space12),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) { field() }
                    Text(unit, Modifier.clearAndSetSemantics {}, style = typography.monoM, color = colors.textSecondary)
                }
            },
        )
        // The message carries the meaning, so colour is never the only sign of a problem.
        if (error != null) {
            Text(error, style = typography.caption, color = colors.danger)
        } else if (hint != null) {
            Text(hint, style = typography.caption, color = colors.textSecondary)
        }
    }
}
