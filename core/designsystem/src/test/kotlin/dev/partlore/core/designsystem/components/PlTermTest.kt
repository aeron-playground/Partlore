package dev.partlore.core.designsystem.components

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.Cite
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.model.SourceItem
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlTermTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private val wire = "https://example.com/wire"
    private val i2c =
        GlossaryTerm(
            "i2c",
            "I²C",
            listOf("I2C"),
            "A two-wire bus for chips on one board.",
            listOf(Cite("g1", null, "Wire", null)),
            listOf(SourceItem("g1", "web-doc", "Example guide", "Example Labs", wire, null, "2026-10-04", "link-only")),
        )

    @Test
    fun withoutAHandlerTheBracketsAreGone() {
        compose.setContent { PartloreTheme { PlTermText("Use [[I²C]] here") } }
        compose.onNodeWithText("Use I²C here").assertExists()
    }

    @Test
    fun tappingALinkSendsItsText() {
        var tapped: String? = null
        compose.setContent { PartloreTheme { PlTermText("Use [[I²C]] here", onTerm = { tapped = it }) } }
        compose.onNodeWithText("Use I²C here").performFirstLinkClick()
        assertEquals("I²C", tapped)
    }

    @Test
    fun theTermNameIsAHeading() {
        compose.setContent { PartloreTheme { PlTermDefinition(i2c.copy(name = "strapping pin"), onOpenSource = {}) } }
        compose.onNodeWithText("Strapping pin").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun theDefinitionShowsAliasesAndOpensItsSource() {
        var opened: String? = null
        compose.setContent { PartloreTheme { PlTermDefinition(i2c, onOpenSource = { opened = it }) } }
        compose.onNodeWithText("Also called I2C").assertExists()
        compose.onNodeWithText("Web doc · section Wire").performClick()
        assertEquals(wire, opened)
    }
}
