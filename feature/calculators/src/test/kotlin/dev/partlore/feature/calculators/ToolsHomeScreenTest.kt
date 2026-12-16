package dev.partlore.feature.calculators

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ToolsHomeScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    @Test
    fun toolsHomeOpensEachCalculator() {
        val opened = mutableListOf<String>()
        compose.setContent {
            PartloreTheme {
                ToolsHomeRoute(onOpenLedResistor = { opened += "led" }, onOpenDivider = { opened += "divider" })
            }
        }
        compose.onNodeWithText("Calculators").assert(isHeading())
        compose.onNodeWithText("LED resistor").performClick()
        compose.onNodeWithText("Voltage divider").performClick()
        assertEquals(listOf("led", "divider"), opened)
    }
}
