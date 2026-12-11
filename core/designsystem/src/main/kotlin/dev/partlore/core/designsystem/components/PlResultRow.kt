package dev.partlore.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme

/** Matched letters are heavier as well as coloured, so colour is never the only sign. */
@Composable
fun plMatchStyle(): SpanStyle = SpanStyle(fontWeight = FontWeight.SemiBold, color = PartloreTheme.colors.primary)

/** One result in a list, all one button: a title, a detail line and an optional badge. */
@Composable
fun PlResultRow(
    title: AnnotatedString, // Can pick out the matched letters.
    detail: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)? = null,
) {
    val colors = PartloreTheme.colors
    val spacing = PartloreTheme.spacing
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = PartloreLayout.touchTarget)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = spacing.space16, vertical = spacing.space8),
        verticalArrangement = Arrangement.spacedBy(spacing.space4),
    ) {
        Text(title, style = PartloreTheme.typography.bodyL, color = colors.textPrimary)
        if (detail != null) Text(detail, style = PartloreTheme.typography.caption, color = colors.textSecondary)
        badge?.invoke() // Under the text, so a long badge still fits at 200 % text.
    }
}
