package dev.partlore.feature.calculators

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LedResistorScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private var removed = false

    private fun show(state: LedState) = compose.setContent {
        PartloreTheme { LedResistorScreen(state, LedActions({}, {}, {}, { removed = true }), onBack = {}) }
    }

    @Test
    fun showsResultAndDetails() {
        show(LedState(supply = "5", led = "2"))
        compose.onNodeWithContentDescription("Resistor (E12): 330 ohms").assertExists()
        compose.onNodeWithText("Exact: 300 Ω").assertExists()
        compose.onNodeWithText("Current: 9.09 mA").assertExists()
        compose.onNodeWithText("Power in the resistor: 27.3 mW").assertExists()
    }

    @Test
    fun invalidShowsMessageNotResult() {
        show(LedState(supply = "3.3", led = "3.3"))
        compose.onNodeWithText("The LED voltage must be lower than the supply.").assertExists()
        compose.onNode(hasContentDescription("Resistor (E12)", substring = true)).assertDoesNotExist()
    }

    @Test
    fun prefillChipNamesThePartAndRemoves() {
        show(LedState(supply = "3.3", prefilledFrom = "Example DevBoard V1"))
        compose.onNodeWithText("Prefilled from Example DevBoard V1").assertExists()
        compose.onNodeWithContentDescription("Remove prefill").performClick()
        assertTrue(removed)
    }
}
