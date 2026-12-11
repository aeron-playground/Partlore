package dev.partlore.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import dev.partlore.core.designsystem.R
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreStroke
import dev.partlore.core.designsystem.theme.PartloreTheme

/** Looks like a search field; tapping it opens the Search tab. */
@Composable
fun PlSearchField(hint: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = PartloreTheme.colors
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .searchBox(colors.surfaceSunken, colors.outline, PartloreTheme.shapes.full)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = PartloreTheme.spacing.space16),
        horizontalArrangement = Arrangement.spacedBy(PartloreTheme.spacing.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(PlIcons.Search), contentDescription = null, tint = colors.textSecondary)
        Hint(hint)
    }
}

/**
 * The search box you type in. The text lives in [state], so typing never waits for results. The
 * keyboard's search key only closes the keyboard: results already follow every letter.
 */
@Composable
fun PlSearchInput(
    state: TextFieldState,
    hint: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val colors = PartloreTheme.colors
    val spacing = PartloreTheme.spacing
    val focus = LocalFocusManager.current
    val shape = PartloreTheme.shapes.full
    BasicTextField(
        state = state,
        modifier =
        modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .semantics { contentDescription = hint },
        textStyle = PartloreTheme.typography.bodyM.copy(color = colors.textPrimary),
        lineLimits = TextFieldLineLimits.SingleLine,
        inputTransformation = CutLongPaste,
        // Part and pin names aren't words: no autocorrect, and no capital letter forced at the start.
        keyboardOptions =
        KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Search,
        ),
        onKeyboardAction = { focus.clearFocus() },
        cursorBrush = SolidColor(colors.primary),
        decorator = { field ->
            Row(
                Modifier
                    .searchBox(colors.surfaceSunken, colors.outline, shape)
                    .padding(start = spacing.space16, end = spacing.space4),
                horizontalArrangement = Arrangement.spacedBy(spacing.space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(PlIcons.Search), contentDescription = null, tint = colors.textSecondary)
                Box(Modifier.weight(1f)) {
                    if (state.text.isEmpty()) Hint(hint)
                    field()
                }
                if (state.text.isNotEmpty()) {
                    IconButton(onClick = { state.clearText() }) {
                        Icon(
                            painterResource(PlIcons.Close),
                            contentDescription = stringResource(R.string.pl_clear_search),
                            tint = colors.textSecondary,
                        )
                    }
                }
            }
        },
    )
}

// A search reads at most 6 words of 64 letters. A long paste is cut here, so it isn't read again on every
// letter. Cut, not refused: Compose's maxLength drops the whole paste, which looks like nothing happened.
private const val MAX_SEARCH_LENGTH = 400

private object CutLongPaste : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        if (length > MAX_SEARCH_LENGTH) delete(MAX_SEARCH_LENGTH, length)
    }
}

// In the Bench theme the sunken fill is almost the page colour; the outline keeps the box visible.
private fun Modifier.searchBox(fill: Color, outline: Color, shape: Shape): Modifier = this
    .heightIn(min = PartloreLayout.touchTarget)
    .clip(shape)
    .background(fill)
    .border(PartloreStroke.hairline, outline, shape)

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        style = PartloreTheme.typography.bodyM,
        color = PartloreTheme.colors.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
