package dev.partlore.feature.search

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.partlore.core.designsystem.components.PlChip
import dev.partlore.core.designsystem.components.PlResultRow
import dev.partlore.core.designsystem.components.PlStatusBadge
import dev.partlore.core.designsystem.components.labelRes
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.GotchaHit
import dev.partlore.core.model.PartHit
import dev.partlore.core.model.PinHit
import dev.partlore.core.model.SearchResults

private const val SEPARATOR = " · "

@Composable
internal fun Results(
    state: SearchState,
    found: SearchResults,
    onFilter: (SearchFilter) -> Unit,
    actions: SearchActions,
    modifier: Modifier = Modifier,
) {
    val spacing = PartloreTheme.spacing
    val shown = state.shown
    val words = state.words
    val (exactPins, otherPins) = found.pins.partition { it.exact }
    // New words start at the top, where the best match is. Back from a result keeps the place.
    val list = rememberSaveable(words, saver = LazyListState.Saver) { LazyListState() }
    LazyColumn(
        modifier.fillMaxSize().imePadding(),
        state = list,
        contentPadding = PaddingValues(top = spacing.space8, bottom = spacing.space24),
    ) {
        if (state.filters.isNotEmpty()) item(key = "filters") { Filters(state.filters, shown, onFilter) }
        if (shown.includes(SearchFilter.Pins)) pins(R.string.search_section_exact, exactPins, words, actions)
        if (shown.includes(SearchFilter.Parts)) parts(found.parts, words, actions)
        if (shown.includes(SearchFilter.Pins)) pins(R.string.search_filter_pins, otherPins, words, actions)
        if (shown.includes(SearchFilter.Gotchas)) gotchas(found.gotchas, words, actions)
        if (found.more) item(key = "more") { MoreNote() }
    }
}

private fun SearchFilter.includes(group: SearchFilter) = this == SearchFilter.All || this == group

private fun LazyListScope.parts(hits: List<PartHit>, words: List<String>, actions: SearchActions) {
    if (hits.isEmpty()) return
    item(key = "parts-title") { SectionTitle(R.string.search_filter_parts) }
    items(hits, key = { "part:${it.id}" }) { hit ->
        PlResultRow(
            title = highlighted(hit.name, words),
            detail = listOfNotNull(hit.manufacturer, hit.alias).joinToString(SEPARATOR),
            onClick = { actions.openPart(hit.id) },
            badge = { PlStatusBadge(hit.level) },
        )
    }
}

private fun LazyListScope.pins(
    @StringRes title: Int,
    hits: List<PinHit>,
    words: List<String>,
    actions: SearchActions,
) {
    if (hits.isEmpty()) return
    item(key = "pins-title-$title") { SectionTitle(title) }
    items(hits, key = { "pin:${it.partId}:${it.pinId}" }) { hit ->
        PlResultRow(
            title = highlighted(hit.label, words),
            detail = (listOf(hit.partName) + hit.otherNames).joinToString(SEPARATOR),
            onClick = { actions.openPin(hit.partId, hit.pinId) },
        )
    }
}

private fun LazyListScope.gotchas(hits: List<GotchaHit>, words: List<String>, actions: SearchActions) {
    if (hits.isEmpty()) return
    item(key = "gotchas-title") { SectionTitle(R.string.search_filter_gotchas) }
    items(hits, key = { "gotcha:${it.partId}:${it.id}" }) { hit ->
        PlResultRow(
            title = highlighted(hit.title, words),
            detail = stringResource(hit.severity.labelRes()) + SEPARATOR + hit.partName,
            onClick = { actions.openGotchas(hit.partId) },
        )
    }
}

@Composable
private fun Filters(
    filters: List<SearchFilter>,
    shown: SearchFilter,
    onFilter: (SearchFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = PartloreTheme.spacing
    FlowRow(
        modifier.padding(horizontal = spacing.space16),
        horizontalArrangement = Arrangement.spacedBy(spacing.space8),
    ) {
        filters.forEach { filter ->
            PlChip(stringResource(filter.label()), selected = filter == shown, onClick = { onFilter(filter) })
        }
    }
}

@StringRes
private fun SearchFilter.label(): Int = when (this) {
    SearchFilter.All -> R.string.search_filter_all
    SearchFilter.Parts -> R.string.search_filter_parts
    SearchFilter.Pins -> R.string.search_filter_pins
    SearchFilter.Gotchas -> R.string.search_filter_gotchas
}

@Composable
private fun MoreNote(modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    Text(
        text = stringResource(R.string.search_more),
        style = PartloreTheme.typography.bodyM,
        color = PartloreTheme.colors.textSecondary,
        modifier = modifier.padding(start = spacing.space16, end = spacing.space16, top = spacing.space16),
    )
}
