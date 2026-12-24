package dev.partlore.feature.compare

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import dev.partlore.core.designsystem.components.PlErrorState
import dev.partlore.core.designsystem.components.PlResultRow
import dev.partlore.core.designsystem.components.PlSearchInput
import dev.partlore.core.designsystem.components.PlSectionTitle
import dev.partlore.core.designsystem.components.PlSheet
import dev.partlore.core.designsystem.components.PlStatusBadge
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentResult

/** The sheet that adds a part: blank shows parts opened lately, typing searches. */
@Composable
internal fun ComparePicker(
    picks: ContentResult<List<ComparePick>>,
    onPick: (String) -> Unit,
    onQuery: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val field = rememberTextFieldState()
    val query by rememberUpdatedState(onQuery)
    LaunchedEffect(field) { snapshotFlow { field.text.toString() }.collect { query(it) } }
    // The next time the sheet opens it starts blank, so the list must too.
    DisposableEffect(Unit) { onDispose { query("") } }
    val blank = field.text.isBlank()
    PlSheet(onDismiss, modifier) {
        PlSearchInput(field, stringResource(R.string.compare_search_hint))
        if (picks is ContentResult.Failed) {
            PlErrorState(picks)
            return@PlSheet
        }
        val found = (picks as? ContentResult.Ok)?.value.orEmpty()
        if (found.isEmpty()) {
            Text(
                stringResource(if (blank) R.string.compare_type_a_name else R.string.compare_no_match),
                style = PartloreTheme.typography.bodyM,
                color = PartloreTheme.colors.textSecondary,
            )
        } else if (blank) {
            PlSectionTitle(stringResource(R.string.compare_recent))
        }
        found.forEach { pick ->
            PlResultRow(AnnotatedString(pick.name), detail = null, onClick = { onPick(pick.id) }) {
                PlStatusBadge(pick.level)
            }
        }
    }
}
