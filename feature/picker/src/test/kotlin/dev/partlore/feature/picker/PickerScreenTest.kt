package dev.partlore.feature.picker

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.SampleContent
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PickerScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private val dev = PickerBoard(SampleContent.devCard, SampleContent.devBoard.glance, 0)
    private val classic = PickerBoard(SampleContent.classicCard, SampleContent.classicBoard.glance, 0)

    private fun show(
        step: Int,
        answers: PickerAnswers = PickerAnswers(),
        matches: List<BoardMatch> = rankBoards(listOf(classic, dev), answers),
        actions: PickerActions = PickerActions(),
    ) = compose.setContent {
        PartloreTheme { PickerScreen(ContentResult.Ok(PickerState(step, answers, matches)), actions) }
    }

    private fun scrollTo(text: String) = compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))

    private fun only(vararg fits: Reason) = listOf(BoardMatch(dev, fits.toList(), emptyList(), 0, 0))

    @Test
    fun theFirstQuestionShowsRadioChoices() {
        show(step = 0)
        compose.onNodeWithText("Does it need wireless?").assert(isHeading())
        compose.onNodeWithText("Wi-Fi").assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        compose.onNodeWithText("No").assertIsSelected()
        compose.onNodeWithContentDescription("Step 1 of 4").assertExists()
    }

    @Test
    fun choosingAnOptionAnswers() {
        var answered: PickerAnswers? = null
        show(step = 0, actions = PickerActions(onAnswer = { answered = it }))
        compose.onNodeWithText("Wi-Fi").performClick()
        assertEquals(PickerAnswers(wireless = Wireless.WiFi), answered)
    }

    @Test
    fun nextIsReported() {
        var next = 0
        show(step = 1, actions = PickerActions(onNext = { next++ }))
        compose.onNodeWithText("Next").performClick()
        assertEquals(1, next)
    }

    @Test
    fun theLastQuestionSaysShowBoards() {
        show(step = QUESTION_COUNT - 1)
        compose.onNodeWithText("Show boards").assertExists()
        compose.onNodeWithText("Next").assertDoesNotExist()
    }

    @Test
    fun topBarBackIsReported() {
        var back = 0
        show(step = 2, actions = PickerActions(onBack = { back++ }))
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(1, back)
    }

    @Test
    fun resultsShowFitsAndWatchOuts() {
        show(step = QUESTION_COUNT, answers = PickerAnswers(wireless = Wireless.WiFi))
        compose.onNodeWithText("Fits because").assertExists()
        compose.onNodeWithText("Wi-Fi: 802.11 b/g/n").assertExists()
        scrollTo("No Wi-Fi listed")
        compose.onNodeWithText("Watch out").assertExists()
    }

    @Test
    fun countsUsePlurals() {
        show(step = QUESTION_COUNT, matches = only(AnalogInputs(1), GpioPins(26)))
        compose.onNodeWithText("1 analog input").assertExists()
        compose.onNodeWithText("26 GPIO pins").assertExists()
    }

    @Test
    fun everyFixedReasonHasItsLine() {
        val fixed = listOf(NoWifi, NoBluetooth, LogicNotListed, GpioNotListed, AnalogNotListed)
        show(step = QUESTION_COUNT, matches = listOf(BoardMatch(dev, emptyList(), fixed, 2, 3)))
        listOf(
            "No Wi-Fi listed",
            "No Bluetooth listed",
            "Logic level not listed",
            "GPIO count not listed",
            "Analog input count not listed",
        ).forEach { compose.onNodeWithText(it).assertExists() }
    }

    @Test
    fun aBluetoothDetailIsNotSaidTwice() {
        show(step = QUESTION_COUNT, matches = only(HasBluetooth("Bluetooth 5.2, LE and Classic"), HasBluetooth("5.0")))
        compose.onNodeWithText("Bluetooth 5.2, LE and Classic").assertExists()
        compose.onNodeWithText("Bluetooth: 5.0").assertExists()
    }

    @Test
    fun tappingABoardOpensIt() {
        var opened: String? = null
        show(step = QUESTION_COUNT, actions = PickerActions(onOpenPart = { opened = it }))
        compose.onNodeWithText(dev.card.name).performClick()
        assertEquals(dev.card.id, opened)
    }

    @Test
    fun startOverIsReported() {
        var again = 0
        show(step = QUESTION_COUNT, actions = PickerActions(onStartOver = { again++ }))
        scrollTo("Start over")
        compose.onNodeWithText("Start over").performClick()
        assertEquals(1, again)
    }

    @Test
    fun aPackFailureShowsTheErrorState() {
        compose.setContent {
            PartloreTheme { PickerScreen(ContentResult.Failed(ContentProblem.Damaged, "bad pack"), PickerActions()) }
        }
        compose.onNodeWithText("Copy details").assertExists()
    }
}
