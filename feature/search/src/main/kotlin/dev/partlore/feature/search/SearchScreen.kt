package dev.partlore.feature.search

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.partlore.core.designsystem.components.PlEmptyState
import dev.partlore.core.designsystem.components.PlErrorState
import dev.partlore.core.designsystem.components.PlIcons
import dev.partlore.core.designsystem.components.PlResultRow
import dev.partlore.core.designsystem.components.PlSearchInput
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.components.rememberLinkOpener
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import org.koin.compose.viewmodel.koinViewModel

// RealSearchTest proves each of these finds something in the real content.
internal val SEARCH_SUGGESTIONS = listOf("esp32 gpio 34", "uno d4", "boot mode")

private const val REQUEST_URL = "https://github.com/aeron-playground/Partlore/issues/new/choose"

// A long paste would fill the page with the "nothing found" message.
private const val QUERY_SHOWN = 60

@Composable
fun SearchRoute(
    actions: SearchActions,
    modifier: Modifier = Modifier,
    appVersion: String? = null,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val field = rememberTextFieldState()
    val focus = remember { FocusRequester() }
    LaunchedEffect(field) { snapshotFlow { field.text.toString() }.collect(viewModel::onQuery) }
    // An empty box means someone came here to type. Coming back to results leaves the keyboard down.
    LaunchedEffect(Unit) { if (field.text.isEmpty()) focus.requestFocus() }
    SearchScreen(state, field, viewModel::onFilter, actions, modifier, appVersion, focus)
}

@Composable
fun SearchScreen(
    state: SearchState,
    field: TextFieldState,
    onFilter: (SearchFilter) -> Unit,
    actions: SearchActions,
    modifier: Modifier = Modifier,
    appVersion: String? = null,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    Column(modifier.fillMaxSize().background(PartloreTheme.colors.bg)) {
        PlTopBar(title = stringResource(R.string.search_title), large = true)
        PlSearchInput(
            field,
            stringResource(R.string.search_hint),
            Modifier.padding(horizontal = PartloreTheme.spacing.space16),
            focusRequester,
        )
        when (val result = state.result) {
            null -> Suggestions(onPick = { field.setTextAndPlaceCursorAtEnd(it) })

            is ContentResult.Ok ->
                // A list that was cut may hide the hit, so it never claims there is nothing.
                if (result.value.isEmpty && !result.value.more) {
                    NothingFound(state.query)
                } else {
                    Results(state, result.value, onFilter, actions)
                }

            is ContentResult.Failed -> PlErrorState(result, appVersion = appVersion)

            ContentResult.NotFound ->
                PlErrorState(ContentResult.Failed(ContentProblem.Missing, "search"), appVersion = appVersion)
        }
    }
}

@Composable
private fun Suggestions(onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(top = PartloreTheme.spacing.space8)) {
        SectionTitle(R.string.search_try)
        SEARCH_SUGGESTIONS.forEach { PlResultRow(AnnotatedString(it), detail = null, onClick = { onPick(it) }) }
    }
}

@Composable
private fun NothingFound(query: String, modifier: Modifier = Modifier) {
    val openLink = rememberLinkOpener()
    PlEmptyState(
        message = stringResource(R.string.search_nothing, query.trim().take(QUERY_SHOWN)),
        modifier = modifier,
        icon = PlIcons.Search,
        actionLabel = stringResource(R.string.search_request),
        onAction = { openLink(REQUEST_URL) },
    )
}

@Composable
internal fun SectionTitle(@StringRes text: Int, modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    Text(
        text = stringResource(text),
        style = PartloreTheme.typography.title,
        color = PartloreTheme.colors.textPrimary,
        modifier =
        modifier
            .padding(start = spacing.space16, end = spacing.space16, top = spacing.space16, bottom = spacing.space4)
            .semantics { heading() },
    )
}
