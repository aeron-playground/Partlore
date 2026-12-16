package dev.partlore.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import dev.partlore.core.designsystem.theme.PartloreStroke
import dev.partlore.core.designsystem.theme.PartloreTheme

/** A choice that can be on or off. A checkbox for TalkBack; the touch target is at least 48 dp. */
@Composable
fun PlChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) =
    ChipBox(label, selected, onClick, modifier)

/** An action shaped like a chip, such as opening a tool. A button for TalkBack, at least 48 dp. */
@Composable
fun PlActionChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    ChipBox(label, selected = null, onClick, modifier)

@Composable
private fun ChipBox(label: String, selected: Boolean?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val on = selected == true
    // No selected state means an action chip: a button, not a checkbox.
    val action =
        if (selected == null) {
            Modifier.clickable(onClick = onClick, role = Role.Button)
        } else {
            Modifier.selectable(selected = selected, onClick = onClick, role = Role.Checkbox)
        }
    val colors = PartloreTheme.colors
    val shape = PartloreTheme.shapes.xs
    Box(
        modifier =
        modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(if (on) colors.primary else colors.surface)
            .border(PartloreStroke.hairline, if (on) colors.primary else colors.outline, shape)
            .then(action)
            .padding(horizontal = PartloreTheme.spacing.space12, vertical = PartloreTheme.spacing.space4),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = PartloreTheme.typography.label,
            color = if (on) colors.onPrimary else colors.textPrimary,
        )
    }
}
