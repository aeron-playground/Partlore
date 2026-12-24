package dev.partlore.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.partlore.core.designsystem.R
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme

/** Fitted columns on phones, a label column on wide screens, "Part: value" lines at big text. */
enum class PlCompareLayout { Columns, LabelColumn, Stacked }

// At 200 % text the columns get too narrow to read.
private const val STACKED_FONT_SCALE = 2f

private const val NAME_LINES = 2

fun plCompareLayout(maxWidth: Dp, fontScale: Float): PlCompareLayout = when {
    fontScale >= STACKED_FONT_SCALE -> PlCompareLayout.Stacked
    maxWidth >= PartloreLayout.expandedWidth -> PlCompareLayout.LabelColumn
    else -> PlCompareLayout.Columns
}

/** One spec across parts: one value per part, null when that part doesn't list it. */
data class PlCompareRow(val label: String, val values: List<String?>, val differs: Boolean)

/** The part names over the value columns. It stays pinned while scrolling, so it is opaque. */
@Composable
fun PlCompareHeader(names: List<String>, layout: PlCompareLayout, modifier: Modifier = Modifier) {
    if (layout == PlCompareLayout.Stacked) return // Every stacked line names its part.
    val spacing = PartloreTheme.spacing
    Row(
        modifier
            .fillMaxWidth()
            .background(PartloreTheme.colors.bg)
            .padding(horizontal = spacing.space16, vertical = spacing.space8),
        horizontalArrangement = Arrangement.spacedBy(spacing.space8),
    ) {
        if (layout == PlCompareLayout.LabelColumn) Spacer(Modifier.weight(1f))
        names.forEach { name ->
            Text(
                name,
                style = PartloreTheme.typography.label,
                color = PartloreTheme.colors.textPrimary,
                maxLines = NAME_LINES,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** One spec row. A row that differs gets a bar on its start edge, so it isn't shown by colour alone. */
// absoluteMax adds "absolute maximum" to what TalkBack reads, so a limit never sounds like a normal value.
@Composable
fun PlCompareRowItem(
    row: PlCompareRow,
    names: List<String>,
    layout: PlCompareLayout,
    modifier: Modifier = Modifier,
    zebra: Boolean = false,
    absoluteMax: Boolean = false,
) {
    val colors = PartloreTheme.colors
    val spacing = PartloreTheme.spacing
    val notListed = stringResource(R.string.pl_compare_not_listed)
    val label = if (absoluteMax) "${row.label}, ${stringResource(R.string.pl_compare_absolute_max)}" else row.label
    val description = describe(row.copy(label = label), names, notListed, stringResource(R.string.pl_compare_differs))
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(if (zebra) colors.surface else colors.bg)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        val bar = Modifier.width(PartloreLayout.accentBar).fillMaxHeight()
        if (row.differs) Box(bar.background(colors.accent)) else Spacer(bar)
        val content =
            Modifier
                .weight(1f)
                .padding(start = spacing.space12, end = spacing.space16, top = spacing.space8, bottom = spacing.space8)
        when (layout) {
            PlCompareLayout.Columns ->
                Column(content, verticalArrangement = Arrangement.spacedBy(spacing.space4)) {
                    Label(row.label)
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.space8)) { Values(row.values, notListed) }
                }

            PlCompareLayout.LabelColumn ->
                Row(content, horizontalArrangement = Arrangement.spacedBy(spacing.space8)) {
                    Label(row.label, Modifier.weight(1f))
                    Values(row.values, notListed)
                }

            PlCompareLayout.Stacked ->
                Column(content, verticalArrangement = Arrangement.spacedBy(spacing.space4)) {
                    Label(row.label)
                    names.zip(row.values).forEach { (name, value) ->
                        Text(
                            "$name: ${value ?: notListed}",
                            style = PartloreTheme.typography.bodyM,
                            color = colors.textPrimary,
                        )
                    }
                }
        }
    }
}

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) = Text(
    text,
    style = PartloreTheme.typography.caption,
    color = PartloreTheme.colors.textSecondary,
    modifier = modifier,
)

@Composable
private fun RowScope.Values(values: List<String?>, notListed: String) {
    values.forEach { value ->
        if (value == null) {
            Text(
                notListed,
                style = PartloreTheme.typography.caption,
                color = PartloreTheme.colors.textSecondary,
                modifier = Modifier.weight(1f),
            )
        } else {
            Text(
                value,
                style = PartloreTheme.typography.monoM,
                color = PartloreTheme.colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// TalkBack reads the whole row at once: "Logic level. Differs. Board A: 3.3 V; Board B: Not listed".
private fun describe(row: PlCompareRow, names: List<String>, notListed: String, differs: String): String {
    val values = names.zip(row.values).joinToString("; ") { (name, value) -> "$name: ${value ?: notListed}" }
    return if (row.differs) "${row.label}. $differs. $values" else "${row.label}. $values"
}
