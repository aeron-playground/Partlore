package dev.partlore.core.designsystem.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlSaveButtonTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    @Test
    fun tappingTellsTheCaller() {
        var taps = 0
        compose.setContent { PartloreTheme { PlSaveButton(saved = false, onToggle = { taps++ }) } }
        compose.onNodeWithContentDescription("Save part").performClick()
        assertEquals(1, taps)
    }

    @Test
    fun theStateIsReadOut() {
        var saved by mutableStateOf(false)
        compose.setContent { PartloreTheme { PlSaveButton(saved = saved, onToggle = { saved = !saved }) } }
        val star = compose.onNodeWithContentDescription("Save part")
        star.assertIsOff()
        star.performClick()
        star.assertIsOn()
    }

    // The icon is drawn 40 dp wide, but Compose widens the area a finger can hit to 48 dp.
    @Test
    fun theTargetIsBigEnoughToTap() {
        compose.setContent { PartloreTheme { PlSaveButton(saved = false, onToggle = {}) } }
        compose.onNodeWithContentDescription(
            "Save part",
        ).assertTouchWidthIsEqualTo(48.dp).assertTouchHeightIsEqualTo(48.dp)
    }
}
