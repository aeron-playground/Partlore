package dev.partlore.core.designsystem.components

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlChoiceTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    @Test
    fun aChoiceIsARadioButton() {
        compose.setContent { PartloreTheme { PlChoiceRow("Wi-Fi", selected = true, onClick = {}) } }
        compose.onNodeWithText("Wi-Fi")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertIsSelected()
    }

    @Test
    fun tappingAChoiceReportsIt() {
        var taps = 0
        compose.setContent { PartloreTheme { PlChoiceRow("Wi-Fi", selected = false, onClick = { taps++ }) } }
        compose.onNodeWithText("Wi-Fi").performClick()
        assertEquals(1, taps)
    }

    @Test
    fun aChoiceIsATouchTargetTall() {
        compose.setContent { PartloreTheme { PlChoiceRow("Wi-Fi", selected = false, onClick = {}) } }
        compose.onNodeWithText("Wi-Fi").assertHeightIsAtLeast(PartloreLayout.touchTarget)
    }

    @Test
    fun progressDotsSayTheStep() {
        compose.setContent { PartloreTheme { PlProgressDots(count = 4, current = 1) } }
        compose.onNodeWithContentDescription("Step 2 of 4").assertExists()
    }
}
