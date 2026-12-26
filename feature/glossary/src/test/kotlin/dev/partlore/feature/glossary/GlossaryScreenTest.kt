package dev.partlore.feature.glossary

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.testing.SampleContent
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// Only the sheet shows other names; the row already shows the definition.
private const val IN_SHEET = "Also called strapping pins"

@RunWith(RobolectricTestRunner::class)
class GlossaryScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private fun show(terms: List<GlossaryTerm> = SampleContent.glossary, onClose: () -> Unit = {}) =
        compose.setContent { PartloreTheme { GlossaryScreen(ContentResult.Ok(terms), onClose) } }

    @Test
    fun listsEveryTerm() {
        show()
        listOf("ADC", "GPIO", "Strapping pin").forEach { compose.onNodeWithText(it).assertExists() }
        compose.onNodeWithText(SampleContent.strappingPin.definition).assertExists()
    }

    @Test
    fun tappingATermOpensItsDefinition() {
        show()
        compose.onNodeWithText(IN_SHEET).assertDoesNotExist()
        compose.onNodeWithText("Strapping pin").performClick()
        compose.onNodeWithText(IN_SHEET).assertExists()
    }

    @Test
    fun anOpenDefinitionSurvivesRotation() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { PartloreTheme { GlossaryScreen(ContentResult.Ok(SampleContent.glossary), {}) } }
        compose.onNodeWithText("Strapping pin").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText(IN_SHEET).assertExists()
    }

    @Test
    fun anEmptyPackShowsTheEmptyState() {
        show(emptyList())
        compose.onNodeWithText("No terms in this pack yet.").assertExists()
    }

    @Test
    fun backCloses() {
        var closed = 0
        show(onClose = { closed++ })
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(1, closed)
    }
}
