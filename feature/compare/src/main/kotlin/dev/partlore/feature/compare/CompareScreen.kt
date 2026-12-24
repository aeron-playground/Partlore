package dev.partlore.feature.compare

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.partlore.core.designsystem.components.PlButton
import dev.partlore.core.designsystem.components.PlCompareHeader
import dev.partlore.core.designsystem.components.PlCompareLayout
import dev.partlore.core.designsystem.components.PlCompareRow
import dev.partlore.core.designsystem.components.PlCompareRowItem
import dev.partlore.core.designsystem.components.PlEmptyState
import dev.partlore.core.designsystem.components.PlErrorState
import dev.partlore.core.designsystem.components.PlIcons
import dev.partlore.core.designsystem.components.PlSectionTitle
import dev.partlore.core.designsystem.components.PlStatusBadge
import dev.partlore.core.designsystem.components.PlSwitchRow
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.components.plCompareLayout
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CompareRoute(
    firstId: String?,
    onBack: () -> Unit,
    onOpenPart: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CompareViewModel = koinViewModel(parameters = { parametersOf(firstId) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picks by viewModel.picks.collectAsStateWithLifecycle()
    val actions =
        remember(viewModel, onBack, onOpenPart) {
            CompareActions(
                onBack = onBack,
                onOpenPart = onOpenPart,
                onAdd = viewModel::add,
                onRemove = viewModel::remove,
                onOnlyDifferences = viewModel::showOnlyDifferences,
                onPickerQuery = viewModel::onPickerQuery,
            )
        }
    CompareScreen(state, picks, actions, modifier)
}

@Composable
fun CompareScreen(
    state: ContentResult<CompareState>?,
    picks: ContentResult<List<ComparePick>>,
    actions: CompareActions,
    modifier: Modifier = Modifier,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(PartloreTheme.colors.bg)) {
        PlTopBar(title = stringResource(R.string.compare_title), onBack = actions.onBack)
        when (state) {
            // Reading takes milliseconds: no spinner, the page draws when the data is there.
            null -> Unit

            is ContentResult.Ok -> CompareBody(state.value, actions, onAdd = { picking = true })

            is ContentResult.Failed -> PlErrorState(state)

            ContentResult.NotFound -> PlErrorState(ContentResult.Failed(ContentProblem.Missing, "compare"))
        }
    }
    if (picking) {
        ComparePicker(
            picks = picks,
            onPick = {
                actions.onAdd(it)
                picking = false
            },
            onQuery = actions.onPickerQuery,
            onDismiss = { picking = false },
        )
    }
}

@Composable
private fun CompareBody(
    compare: CompareState,
    actions: CompareActions,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (compare.columns.isEmpty()) {
        PlEmptyState(
            stringResource(R.string.compare_empty),
            modifier,
            icon = PlIcons.Tools,
            actionLabel = stringResource(R.string.compare_add),
            onAction = onAdd,
        )
        return
    }
    val names = compare.columns.map { it.name }
    val spacing = PartloreTheme.spacing
    BoxWithConstraints(modifier.fillMaxSize()) {
        val layout = plCompareLayout(maxWidth, LocalDensity.current.fontScale)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = spacing.space24)) {
            items(compare.columns, key = { "part-${it.id}" }) { ChosenPart(it, actions) }
            if (compare.columns.size < COMPARE_LIMIT) item(key = "add") { AddPart(compare.columns.size, onAdd) }
            if (compare.columns.size > 1) {
                item(key = "only") {
                    PlSwitchRow(
                        stringResource(R.string.compare_only_differences),
                        checked = compare.onlyDifferences,
                        onCheckedChange = actions.onOnlyDifferences,
                        modifier = Modifier.padding(horizontal = spacing.space16),
                    )
                }
            }
            stickyHeader(key = "names") { PlCompareHeader(names, layout) }
            section("specs", R.string.compare_specs, compare.specs, names, layout)
            section("max", R.string.compare_absolute_max, compare.absoluteMax, names, layout, danger = true)
            if (compare.onlyDifferences && compare.specs.isEmpty() && compare.absoluteMax.isEmpty()) {
                item(key = "same") {
                    Note(
                        stringResource(R.string.compare_no_differences),
                        Modifier.padding(horizontal = spacing.space16),
                    )
                }
            }
        }
    }
}

private fun LazyListScope.section(
    key: String,
    @StringRes title: Int,
    rows: List<CompareRow>,
    names: List<String>,
    layout: PlCompareLayout,
    danger: Boolean = false,
) {
    if (rows.isEmpty()) return
    item(key = "$key-title") {
        PlSectionTitle(stringResource(title), Modifier.padding(horizontal = PartloreTheme.spacing.space16), danger)
    }
    if (danger) {
        item(key = "$key-note") {
            Note(
                stringResource(R.string.compare_absolute_max_note),
                Modifier.padding(horizontal = PartloreTheme.spacing.space16),
            )
        }
    }
    itemsIndexed(rows, key = { _, row -> "$key-${row.key}" }) { index, row ->
        val item = PlCompareRow(row.label, row.values, row.differs)
        PlCompareRowItem(item, names, layout, zebra = index % 2 == 1, absoluteMax = danger)
    }
}

// The whole row opens the part; the cross removes it from the table.
@Composable
private fun ChosenPart(column: CompareColumn, actions: CompareActions, modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    Row(
        modifier.fillMaxWidth().padding(end = spacing.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .heightIn(min = PartloreLayout.touchTarget)
                .clickable(role = Role.Button) { actions.onOpenPart(column.id) }
                .padding(horizontal = spacing.space16, vertical = spacing.space8),
            verticalArrangement = Arrangement.spacedBy(spacing.space4),
        ) {
            Text(column.name, style = PartloreTheme.typography.bodyL, color = PartloreTheme.colors.textPrimary)
            PlStatusBadge(column.level)
        }
        IconButton(onClick = { actions.onRemove(column.id) }) {
            Icon(
                painter = painterResource(PlIcons.Close),
                contentDescription = stringResource(R.string.compare_remove, column.name),
                tint = PartloreTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun AddPart(count: Int, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    Column(
        modifier.padding(horizontal = spacing.space16, vertical = spacing.space8),
        verticalArrangement = Arrangement.spacedBy(spacing.space8),
    ) {
        if (count == 1) Note(stringResource(R.string.compare_add_another))
        PlButton(stringResource(R.string.compare_add), onClick = onAdd)
    }
}

@Composable
private fun Note(text: String, modifier: Modifier = Modifier) =
    Text(text, style = PartloreTheme.typography.bodyM, color = PartloreTheme.colors.textSecondary, modifier = modifier)
