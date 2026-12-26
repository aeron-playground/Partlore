package dev.partlore.feature.glossary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.partlore.core.designsystem.components.PlEmptyState
import dev.partlore.core.designsystem.components.PlErrorState
import dev.partlore.core.designsystem.components.PlIcons
import dev.partlore.core.designsystem.components.PlResultRow
import dev.partlore.core.designsystem.components.PlSheet
import dev.partlore.core.designsystem.components.PlTermDefinition
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.components.rememberLinkOpener
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GlossaryRoute(onClose: () -> Unit, modifier: Modifier = Modifier, viewModel: GlossaryViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GlossaryScreen(state, onClose, modifier)
}

@Composable
internal fun GlossaryScreen(
    state: ContentResult<List<GlossaryTerm>>?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(PartloreTheme.colors.bg)) {
        PlTopBar(title = stringResource(R.string.glossary_title), onBack = onClose)
        when (state) {
            // Reading takes milliseconds: no spinner, the page draws when the data is there.
            null -> Unit

            is ContentResult.Ok -> Terms(state.value)

            is ContentResult.Failed -> PlErrorState(state)

            ContentResult.NotFound -> PlErrorState(ContentResult.Failed(ContentProblem.Missing, "glossary"))
        }
    }
}

@Composable
private fun Terms(terms: List<GlossaryTerm>, modifier: Modifier = Modifier) {
    if (terms.isEmpty()) {
        PlEmptyState(stringResource(R.string.glossary_empty), modifier, icon = PlIcons.Tools)
        return
    }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = PartloreTheme.spacing.space24),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(terms, key = { it.id }) { term ->
            PlResultRow(
                AnnotatedString(term.name.replaceFirstChar { it.uppercase() }),
                term.definition,
                onClick = { openId = term.id },
                modifier = Modifier.widthIn(max = PartloreLayout.expandedWidth),
            )
        }
    }
    terms.firstOrNull { it.id == openId }?.let { term ->
        PlSheet(onDismiss = { openId = null }) { PlTermDefinition(term, onOpenSource = rememberLinkOpener()) }
    }
}
