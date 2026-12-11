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

/** How a list picks out the letters that matched: heavier as well as coloured, so colour is never the only sign. */
@Composable
fun plMatchStyle(): SpanStyle = SpanStyle(fontWeight = FontWeight.SemiBold, color = PartloreTheme.colors.primary)

/**
 * One result in a list: a title that can pick out the matching letters, a line under it, and an
 * optional badge below that, where a long badge still fits at 200 % text. The whole row is one button.
 */
@Composable
fun PlResultRow(
    title: AnnotatedString,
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
        badge?.invoke()
    }
}
