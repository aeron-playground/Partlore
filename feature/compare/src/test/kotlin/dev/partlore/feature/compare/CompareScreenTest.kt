package dev.partlore.feature.compare

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.VerificationLevel
import dev.partlore.core.testing.SampleContent
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CompareScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private val dev = SampleContent.devBoard
    private val classic = SampleContent.classicBoard
    private val devColumn = CompareColumn(dev.id, dev.name, dev.partStatus.level)
    private val classicColumn = CompareColumn(classic.id, classic.name, classic.partStatus.level)

    private fun chosen(vararg columns: CompareColumn) =
        ContentResult.Ok(CompareState(columns.toList(), emptyList(), emptyList(), onlyDifferences = false))

    private fun show(
        state: ContentResult<CompareState>?,
        picks: List<ComparePick> = emptyList(),
        actions: CompareActions = CompareActions(),
    ) = compose.setContent { PartloreTheme { CompareScreen(state, picks, actions) } }

    @Test
    fun emptyCompareOffersToAddAPart() {
        show(chosen())
        compose.onNodeWithText("Add a part").performClick()
        compose.onNodeWithText("Search parts").assertExists()
    }

    @Test
    fun removeButtonSaysWhichPart() {
        var removed: String? = null
        show(chosen(devColumn, classicColumn), actions = CompareActions(onRemove = { removed = it }))
        compose.onNodeWithContentDescription("Remove Example DevBoard V1").performClick()
        assertEquals(dev.id, removed)
    }

    @Test
    fun tappingAPartOpensIt() {
        var opened: String? = null
        show(chosen(devColumn, classicColumn), actions = CompareActions(onOpenPart = { opened = it }))
        compose.onNode(hasText(classic.name) and hasClickAction()).performClick()
        assertEquals(classic.id, opened)
    }

    @Test
    fun pickingAPartAddsIt() {
        var added: String? = null
        val pick = ComparePick(classic.id, classic.name, VerificationLevel.Checked)
        show(chosen(devColumn), listOf(pick), CompareActions(onAdd = { added = it }))
        compose.onNodeWithText("Add a part").performClick()
        compose.onNode(hasText(classic.name) and hasClickAction()).performClick()
        assertEquals(classic.id, added)
    }

    @Test
    fun addIsHiddenAtFourParts() {
        val four = (1..4).map { CompareColumn("example/p$it", "Part $it", VerificationLevel.Checked) }
        show(chosen(*four.toTypedArray()))
        compose.onNode(hasText("Part 4") and hasClickAction()).assertExists()
        compose.onNodeWithText("Add a part").assertDoesNotExist()
    }

    @Test
    fun aPackFailureShowsTheErrorState() {
        show(ContentResult.Failed(ContentProblem.Damaged, "bad pack"))
        compose.onNodeWithText("Copy details").assertExists()
        compose.onNodeWithText("Add a part").assertDoesNotExist()
    }

    @Test
    fun onlyDifferencesSwitchReportsIt() {
        var only: Boolean? = null
        show(chosen(devColumn, classicColumn), actions = CompareActions(onOnlyDifferences = { only = it }))
        compose.onNodeWithText("Show only differences").performClick()
        assertEquals(true, only)
    }
}
