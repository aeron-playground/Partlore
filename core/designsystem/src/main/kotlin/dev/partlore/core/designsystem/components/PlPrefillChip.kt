package dev.partlore.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreStroke
import dev.partlore.core.designsystem.theme.PartloreTheme

/** Says where values came from ("Prefilled from Uno"); the ✕ is a 48 dp button that clears them. */
@Composable
fun PlPrefillChip(label: String, removeLabel: String, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val colors = PartloreTheme.colors
    val shape = PartloreTheme.shapes.xs
    Row(
        modifier
            .clip(shape)
            .background(colors.primaryContainer)
            .border(PartloreStroke.hairline, colors.outline, shape)
            .padding(start = PartloreTheme.spacing.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Weighted, so the ✕ is measured first and a long label wraps instead of squeezing it.
        Text(
            label,
            Modifier.weight(1f, fill = false),
            style = PartloreTheme.typography.label,
            color = colors.textPrimary,
        )
        // IconButton lays out at 40 dp in this Material version: give it the full touch target.
        IconButton(onClick = onRemove, modifier = Modifier.size(PartloreLayout.touchTarget)) {
            Icon(painterResource(PlIcons.Close), contentDescription = removeLabel, tint = colors.textSecondary)
        }
    }
}
