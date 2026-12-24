package dev.partlore.feature.picker

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.partlore.core.designsystem.components.PlButton
import dev.partlore.core.designsystem.components.PlCard
import dev.partlore.core.designsystem.components.PlStatusBadge
import dev.partlore.core.designsystem.theme.PartloreTheme

/** Every board, best fit first. Tapping a card opens that board's page. */
@Composable
internal fun PickerResults(matches: List<BoardMatch>, actions: PickerActions, modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    LazyColumn(
        modifier.fillMaxHeight(),
        contentPadding = PaddingValues(
            start = spacing.space16,
            end = spacing.space16,
            top = spacing.space8,
            bottom = spacing.space32,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.space12),
    ) {
        items(matches, key = { it.board.card.id }) { match ->
            MatchCard(match, onOpen = { actions.onOpenPart(match.board.card.id) })
        }
        item { PlButton(stringResource(R.string.picker_start_over), actions.onStartOver, Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun MatchCard(match: BoardMatch, onOpen: () -> Unit) {
    PlCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        // Badge under the name, as on library cards: side by side, a long name broke mid-word at 200 % font.
        Text(match.board.card.name, style = PartloreTheme.typography.title, color = PartloreTheme.colors.textPrimary)
        PlStatusBadge(match.board.card.level, Modifier.padding(top = PartloreTheme.spacing.space4))
        Reasons(R.string.picker_fits, match.fits)
        Reasons(R.string.picker_watch_out, match.watchOuts)
    }
}

@Composable
private fun Reasons(@StringRes label: Int, reasons: List<Reason>) {
    if (reasons.isEmpty()) return
    val colors = PartloreTheme.colors
    Text(
        stringResource(label),
        modifier = Modifier.padding(top = PartloreTheme.spacing.space8),
        style = PartloreTheme.typography.label,
        color = colors.textSecondary,
    )
    reasons.forEach { Text(reasonText(it), style = PartloreTheme.typography.bodyM, color = colors.textPrimary) }
}
