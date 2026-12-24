package dev.partlore.core.designsystem.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme

/** One answer out of a few. Put the rows in a `Modifier.selectableGroup()` column. */
@Composable
fun PlChoiceRow(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = PartloreTheme.colors
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .heightIn(min = PartloreLayout.touchTarget)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = PartloreTheme.spacing.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = colors.accent, unselectedColor = colors.textSecondary),
        )
        Text(
            label,
            style = PartloreTheme.typography.bodyL,
            color = colors.textPrimary,
            modifier = Modifier.padding(start = PartloreTheme.spacing.space12),
        )
    }
}
