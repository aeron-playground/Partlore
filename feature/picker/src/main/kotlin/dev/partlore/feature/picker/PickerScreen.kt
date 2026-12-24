package dev.partlore.feature.picker

import androidx.activity.compose.BackHandler
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.partlore.core.designsystem.components.PlButton
import dev.partlore.core.designsystem.components.PlChoiceRow
import dev.partlore.core.designsystem.components.PlEmptyState
import dev.partlore.core.designsystem.components.PlErrorState
import dev.partlore.core.designsystem.components.PlProgressDots
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PickerRoute(
    onClose: () -> Unit,
    onOpenPart: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PickerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pastFirst = ((state as? ContentResult.Ok)?.value?.step ?: 0) > 0
    // Back steps through the questions. It closes the picker only from the first one.
    BackHandler(enabled = pastFirst) { viewModel.back() }
    val actions =
        remember(viewModel, onClose, onOpenPart, pastFirst) {
            PickerActions(
                onBack = if (pastFirst) viewModel::back else onClose,
                onOpenPart = onOpenPart,
                onAnswer = viewModel::answer,
                onNext = viewModel::next,
                onStartOver = viewModel::startOver,
            )
        }
    PickerScreen(state, actions, modifier)
}

@Composable
fun PickerScreen(state: ContentResult<PickerState>?, actions: PickerActions, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(PartloreTheme.colors.bg)) {
        PlTopBar(title = stringResource(R.string.picker_title), onBack = actions.onBack)
        when (state) {
            // Reading takes milliseconds: no spinner, the page draws when the data is there.
            null -> Unit

            is ContentResult.Ok -> PickerBody(state.value, actions)

            is ContentResult.Failed -> PlErrorState(state)

            ContentResult.NotFound -> PlErrorState(ContentResult.Failed(ContentProblem.Missing, BOARDS_CATEGORY))
        }
    }
}

@Composable
private fun PickerBody(state: PickerState, actions: PickerActions) {
    // Every board is always listed, so no matches means the pack has no boards: skip the questions.
    if (state.matches.isEmpty()) {
        PlEmptyState(stringResource(R.string.picker_none))
        return
    }
    // A tablet gets one centred column instead of rows stretched across the screen.
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val body = Modifier.widthIn(max = PartloreLayout.expandedWidth).fillMaxWidth()
        if (state.step < QUESTION_COUNT) {
            // A new key per step, so each question starts scrolled to the top.
            key(state.step) { QuestionPage(state, actions, body) }
        } else {
            PickerResults(state.matches, actions, body)
        }
    }
}

@Composable
private fun QuestionPage(state: PickerState, actions: PickerActions, modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    val question = question(state.step, state.answers)
    val last = state.step == QUESTION_COUNT - 1
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(spacing.space16),
        verticalArrangement = Arrangement.spacedBy(spacing.space16),
    ) {
        PlProgressDots(QUESTION_COUNT, state.step)
        Text(
            stringResource(question.title),
            modifier = Modifier.semantics { heading() },
            style = PartloreTheme.typography.headline,
            color = PartloreTheme.colors.textPrimary,
        )
        Column(Modifier.selectableGroup()) {
            stringArrayResource(question.options).forEachIndexed { index, label ->
                PlChoiceRow(label, selected = index == question.selected, onClick = {
                    actions.onAnswer(question.answer(index))
                })
            }
        }
        PlButton(
            stringResource(if (last) R.string.picker_show else R.string.picker_next),
            actions.onNext,
            Modifier.fillMaxWidth(),
        )
    }
}

/** One question: its title, its options (a string array in answer order) and how a choice changes the answers. */
private class Question(
    @StringRes val title: Int,
    @ArrayRes val options: Int,
    val selected: Int,
    val answer: (Int) -> PickerAnswers,
)

private fun question(step: Int, answers: PickerAnswers): Question = when (step) {
    0 -> Question(R.string.picker_q_wireless, R.array.picker_wireless, answers.wireless.ordinal) {
        answers.copy(wireless = Wireless.entries[it])
    }

    1 -> Question(R.string.picker_q_logic, R.array.picker_logic, answers.logic.ordinal) {
        answers.copy(logic = LogicNeed.entries[it])
    }

    2 -> Question(R.string.picker_q_gpio, R.array.picker_gpio, PickerAnswers.GPIO_NEEDS.indexOf(answers.gpio)) {
        answers.copy(gpio = PickerAnswers.GPIO_NEEDS[it])
    }

    else -> Question(
        R.string.picker_q_analog,
        R.array.picker_analog,
        PickerAnswers.ANALOG_NEEDS.indexOf(answers.analog),
    ) {
        answers.copy(analog = PickerAnswers.ANALOG_NEEDS[it])
    }
}
