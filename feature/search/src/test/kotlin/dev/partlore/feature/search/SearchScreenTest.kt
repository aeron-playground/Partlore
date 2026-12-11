package dev.partlore.feature.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PinHit
import dev.partlore.core.model.SearchResults
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.SampleContent
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val PART = "Example DevBoard V1"
private const val MAY_BE_MORE = "There may be more. Type more to narrow them down."

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp-xhdpi")
class SearchScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private val opened = mutableListOf<String>()
    private val links = mutableListOf<String>()
    private val filters = mutableListOf<SearchFilter>()
    private val actions =
        SearchActions(
            openPart = { opened += "part:$it" },
            openPin = { part, pin -> opened += "pin:$part:$pin" },
            openGotchas = { opened += "gotchas:$it" },
        )

    private fun show(state: SearchState, field: TextFieldState = TextFieldState(state.query)) {
        val uri = object : UriHandler {
            override fun openUri(uri: String) {
                links += uri
            }
        }
        compose.setContent {
            CompositionLocalProvider(LocalUriHandler provides uri) {
                PartloreTheme { SearchScreen(state, field, onFilter = { filters += it }, actions = actions) }
            }
        }
    }

    private fun found(results: SearchResults = SampleContent.searchResults, filter: SearchFilter = SearchFilter.All) =
        SearchState(query = "gpio", filter = filter, result = ContentResult.Ok(results))

    @Test
    fun anEmptyBoxOffersSuggestionsThatFillIt() {
        val field = TextFieldState()
        show(SearchState(), field)
        compose.onNodeWithText("Try").assertExists()
        compose.onNodeWithText("esp32 gpio 34").performClick()
        assertEquals("esp32 gpio 34", field.text.toString())
    }

    @Test
    fun aPartOpensItsPage() {
        show(found())
        compose.onNodeWithText(PART).performClick()
        assertEquals(listOf("part:example/devboard-v1"), opened)
    }

    @Test
    fun aPartHitNamesItsMakerAndHowFarItIsChecked() {
        show(found())
        compose.onNodeWithText("Example Maker").assertExists()
        compose.onNodeWithText(PART).assert(hasText("Checked"))
    }

    @Test
    fun aPinOpensThePinoutOnThatPin() {
        show(found())
        compose.onNodeWithText("GPIO21").performClick()
        assertEquals(listOf("pin:example/devboard-v1:io21"), opened)
    }

    @Test
    fun aPinHitNamesItsPartAndItsOtherNames() {
        show(found())
        compose.onNodeWithText("$PART · D21 · SDA").assertExists()
    }

    @Test
    fun aGotchaOpensThePartAtItsGotchasAndSaysHowBadItIs() {
        show(found())
        compose.onNodeWithText("Caution · $PART").assertExists()
        compose.onNodeWithText("Keep GPIO0 high at boot").performClick()
        assertEquals(listOf("gotchas:example/devboard-v1"), opened)
    }

    @Test
    fun exactPinsHaveTheirOwnSectionAndOtherPinsTheirs() {
        show(found())
        compose.onNodeWithText("Exact pin match").assertExists()
        // The chip and the section title.
        assertEquals(2, compose.onAllNodesWithText("Pins").fetchSemanticsNodes().size)
    }

    @Test
    fun exactPinsComeBeforeThePartsAndOtherPinsAfter() {
        show(found())
        fun top(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top
        assertTrue(top("GPIO21") < top(PART))
        assertTrue(top(PART) < top("GPIO2"))
        assertTrue(top("GPIO2") < top("Keep GPIO0 high at boot"))
    }

    @Test
    fun aChipAsksForItsGroup() {
        show(found())
        compose.onAllNodesWithText("Gotchas")[0].performClick()
        assertEquals(listOf(SearchFilter.Gotchas), filters)
    }

    @Test
    fun aChosenFilterHidesTheOtherGroups() {
        show(found(filter = SearchFilter.Pins))
        compose.onNodeWithText("GPIO21").assertExists()
        compose.onNodeWithText("GPIO2").assertExists()
        compose.onNodeWithText(PART).assertDoesNotExist()
        compose.onNodeWithText("Keep GPIO0 high at boot").assertDoesNotExist()
        compose.onAllNodesWithText("Pins")[0].assertIsSelected()
    }

    // Typing more must show the new best match, not keep the place in the old list.
    @Test
    fun newResultsStartAtTheTop() {
        val board = SampleContent.devBoard
        val pins = (1..100).map { PinHit(board.id, board.name, "io$it", "GPIO$it", emptyList(), exact = false) }
        val exact = PinHit(board.id, board.name, "io99", "GPIO99", emptyList(), exact = true)
        var state by mutableStateOf(SearchState("gpio", result = ContentResult.Ok(SearchResults(pins = pins))))
        compose.setContent { PartloreTheme { SearchScreen(state, TextFieldState(), onFilter = {}, actions = actions) } }
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(100)
        // The list really moved: its first title is off the screen.
        compose.onNodeWithText("Pins").assertDoesNotExist()
        state = SearchState("gpio 99", result = ContentResult.Ok(SearchResults(pins = listOf(exact) + pins)))
        compose.onNodeWithText("Exact pin match").assertIsDisplayed()
    }

    @Test
    fun aCutListSaysThereMayBeMore() {
        show(found(SampleContent.searchResults.copy(more = true)))
        compose.onNodeWithText(MAY_BE_MORE).assertExists()
    }

    @Test
    fun aFullListDoesNotMentionMore() {
        show(found())
        compose.onNodeWithText(MAY_BE_MORE).assertDoesNotExist()
    }

    // A pin past the limit must not look like a pin that doesn't exist.
    @Test
    fun anEmptyListThatWasCutNeverSaysNothingFound() {
        show(found(SearchResults(more = true)))
        compose.onNodeWithText("Nothing found for “gpio”.").assertDoesNotExist()
        compose.onNodeWithText(MAY_BE_MORE).assertExists()
    }

    @Test
    fun nothingFoundSaysWhatWasSearchedAndOffersARequest() {
        show(found(SearchResults()))
        compose.onNodeWithText("Nothing found for “gpio”.").assertExists()
        compose.onNodeWithText("Request this part").performClick()
        assertEquals(listOf("https://github.com/aeron-playground/Partlore/issues/new/choose"), links)
    }

    // Someone typing with TalkBack hears it, without losing what was being read.
    @Test
    fun nothingFoundIsReadOutPolitely() {
        show(found(SearchResults()))
        compose.onNodeWithText("Nothing found for “gpio”.")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun aDamagedPackShowsTheErrorState() {
        show(SearchState(query = "x", result = ContentResult.Failed(ContentProblem.Damaged, "bad")))
        compose.onNodeWithText("Content couldn't be loaded.").assertExists()
    }

    @Test
    fun theRouteSearchesWhatIsTypedAndOpensWithTheKeyboardUp() {
        val repository =
            FakeContentRepository(searches = mutableMapOf("gpio" to ContentResult.Ok(SampleContent.searchResults)))
        val viewModel = SearchViewModel(repository)
        compose.setContent { PartloreTheme { SearchRoute(actions, viewModel = viewModel) } }
        compose.onNode(hasSetTextAction()).assertIsFocused()
        compose.onNode(hasSetTextAction()).performTextInput("gpio")
        compose.waitForIdle()
        compose.onNodeWithText("GPIO21").assertExists()
    }
}
