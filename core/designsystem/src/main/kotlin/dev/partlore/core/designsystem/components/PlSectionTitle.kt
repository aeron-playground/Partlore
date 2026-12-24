package dev.partlore.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.partlore.core.designsystem.theme.PartloreTheme

/** A section heading in a list page. TalkBack can jump between them. */
@Composable
fun PlSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = PartloreTheme.typography.title,
        color = PartloreTheme.colors.textPrimary,
        modifier = modifier.padding(top = PartloreTheme.spacing.space8).semantics { heading() },
    )
}
