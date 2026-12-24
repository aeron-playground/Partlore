package dev.partlore.core.designsystem.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.partlore.core.designsystem.R
import dev.partlore.core.designsystem.theme.PartloreTheme

/** The save star for a part. TalkBack reads "Save part" and whether it is on. */
@Composable
fun PlSaveButton(saved: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    IconToggleButton(checked = saved, onCheckedChange = { onToggle() }, modifier = modifier) {
        Icon(
            painter = painterResource(if (saved) PlIcons.StarFilled else PlIcons.Star),
            contentDescription = stringResource(R.string.pl_save),
            tint = if (saved) PartloreTheme.colors.accent else PartloreTheme.colors.textPrimary,
        )
    }
}
