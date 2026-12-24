package dev.partlore.feature.bench

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.partlore.core.designsystem.components.PlErrorState
import dev.partlore.core.designsystem.components.PlIcons
import dev.partlore.core.designsystem.components.PlPartCard
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartCard
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BenchHomeRoute(
    onOpenPart: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    appVersion: String? = null,
    viewModel: BenchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BenchHomeScreen(state, onOpenPart, onOpenSettings, modifier, appVersion)
}

@Composable
fun BenchHomeScreen(
    state: ContentResult<BenchState>?,
    onOpenPart: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    appVersion: String? = null,
) {
    Column(modifier.fillMaxSize().background(PartloreTheme.colors.bg)) {
        PlTopBar(title = stringResource(R.string.bench_title), large = true) {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    painter = painterResource(PlIcons.Settings),
                    contentDescription = stringResource(R.string.bench_open_settings),
                    tint = PartloreTheme.colors.textPrimary,
                )
            }
        }
        when (state) {
            // Reading takes milliseconds: no spinner, the page draws when the data is there.
            null -> Unit

            is ContentResult.Ok -> BenchBody(state.value, onOpenPart)

            is ContentResult.Failed -> PlErrorState(state, appVersion = appVersion)

            ContentResult.NotFound -> PlErrorState(
                ContentResult.Failed(ContentProblem.Missing, "bench"),
                appVersion = appVersion,
            )
        }
    }
}

@Composable
private fun BenchBody(bench: BenchState, onOpenPart: (String) -> Unit, modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = spacing.space16, end = spacing.space16, bottom = spacing.space24),
        verticalArrangement = Arrangement.spacedBy(spacing.space12),
    ) {
        section("saved", R.string.bench_saved, bench.saved, R.string.bench_empty, onOpenPart)
        section("recent", R.string.bench_recent, bench.recent, R.string.bench_recent_empty, onOpenPart)
    }
}

private fun LazyListScope.section(
    key: String,
    @StringRes title: Int,
    cards: List<PartCard>,
    @StringRes empty: Int,
    onOpenPart: (String) -> Unit,
) {
    item(key = "$key-title") { SectionTitle(stringResource(title)) }
    if (cards.isEmpty()) {
        item(key = "$key-empty") {
            Text(
                stringResource(empty),
                style = PartloreTheme.typography.bodyM,
                color = PartloreTheme.colors.textSecondary,
            )
        }
    } else {
        items(cards, key = { "$key:${it.id}" }) { card ->
            PlPartCard(card.name, card.line(), card.kind, card.level, onClick = { onOpenPart(card.id) })
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = PartloreTheme.typography.title,
        color = PartloreTheme.colors.textPrimary,
        modifier = modifier.padding(top = PartloreTheme.spacing.space8).semantics { heading() },
    )
}

private fun PartCard.line(): String = tags.joinToString(" · ") { it.label }
