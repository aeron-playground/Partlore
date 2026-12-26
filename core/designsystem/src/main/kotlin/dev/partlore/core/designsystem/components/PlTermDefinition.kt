package dev.partlore.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.partlore.core.designsystem.R
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.GlossaryTerm

/** What a glossary word means, its other names, and a button per cite that opens the source page. */
@Composable
fun PlTermDefinition(term: GlossaryTerm, onOpenSource: (url: String) -> Unit, modifier: Modifier = Modifier) {
    val colors = PartloreTheme.colors
    val typography = PartloreTheme.typography
    val spacing = PartloreTheme.spacing
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.space8)) {
        Text(
            term.name.replaceFirstChar { it.uppercase() },
            style = typography.headline,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        if (term.aliases.isNotEmpty()) {
            Text(
                stringResource(R.string.pl_term_also_called, term.aliases.joinToString(", ")),
                style = typography.caption,
                color = colors.textSecondary,
            )
        }
        Text(term.definition, style = typography.bodyL, color = colors.textPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.space4)) {
            term.cites.forEach { cite ->
                term.sources.firstOrNull { it.id == cite.sourceId }?.let { source ->
                    PlTextButton(citeChip(cite, term.sources), onClick = { onOpenSource(source.url) })
                }
            }
        }
    }
}
