package dev.partlore.feature.calculators

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DividerScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private fun show(state: DividerState) = compose.setContent {
        PartloreTheme { DividerScreen(state, DividerActions({}, {}, {}, {}, {}), onBack = {}) }
    }

    @Test
    fun findShowsVoutAndCurrent() {
        show(DividerState(vin = "5", r1 = "10k", r2 = "10k"))
        compose.onNodeWithContentDescription("V out: 2.5 volts").assertExists()
        compose.onNodeWithText("Current through the divider: 250 µA").assertExists()
    }

    @Test
    fun pickShowsPairAndCurrent() {
        show(DividerState(mode = DividerMode.PickResistors, vin = "5", target = "3.3"))
        compose.onNodeWithContentDescription("R1: 4.7 kilohms").assertExists()
        compose.onNodeWithContentDescription("R2: 9.1 kilohms").assertExists()
        compose.onNodeWithContentDescription("V out: 3.297 volts").assertExists()
        compose.onNodeWithText("Current through the divider: 362 µA").assertExists()
    }

    @Test
    fun badResistanceShowsTheResistanceHint() {
        show(DividerState(vin = "5", r1 = "4m7", r2 = "10k"))
        compose.onNodeWithText("Enter a resistance, like 4.7k or 4k7.").assertExists()
    }

    // "Without going over" holds for exact values only: 5% parts can land above the target.
    @Test
    fun explainerWarnsAboutTolerance() {
        show(DividerState())
        compose.onNodeWithText("Real resistors are off by their tolerance", substring = true).assertExists()
    }
}
