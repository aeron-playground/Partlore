package dev.partlore.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

// Native graphics measure real text. The default mode counts each letter as one pixel wide.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CalculatorComponentsTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private fun field(error: String? = null, onValueChange: (String) -> Unit = {}) = compose.setContent {
        PartloreTheme {
            PlCalculatorField(
                label = "Supply voltage",
                value = "3.3",
                onValueChange = onValueChange,
                unit = "V",
                spokenUnit = "volts",
                error = error,
            )
        }
    }

    // TalkBack hears the label and the unit once, on the field itself.
    @Test
    fun fieldReadsLabelAndUnit() {
        var typed = ""
        field(onValueChange = { typed = it })
        compose.onNode(hasContentDescription("Supply voltage, volts") and hasSetTextAction()).assert(hasText("3.3"))
        compose.onNodeWithText("Supply voltage").assertDoesNotExist()
        compose.onNodeWithContentDescription("Supply voltage, volts").performTextReplacement("5")
        assertEquals("5", typed)
    }

    @Test
    fun fieldShowsErrorText() {
        field(error = "Enter a number, like 3.3.")
        compose.onNodeWithText("Enter a number, like 3.3.").assertExists()
        compose.onNodeWithContentDescription("Supply voltage, volts")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter a number, like 3.3."))
    }

    // One node, so TalkBack never reads the rolling digits one by one.
    @Test
    fun resultIsOneNodeReadPolitely() {
        compose.setContent { PartloreTheme { PlResult(value = "330 Ω", label = "R", spoken = "330 ohms") } }
        compose.onNodeWithContentDescription("R: 330 ohms")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        compose.onNodeWithText("3").assertDoesNotExist() // The merged tree drops cleared children, like TalkBack.
    }

    @Test
    fun prefillChipRemoveIsBigEnoughAndLabelled() {
        var removed = false
        compose.setContent {
            PartloreTheme {
                PlPrefillChip("Prefilled from Uno", removeLabel = "Remove prefill", onRemove = {
                    removed =
                        true
                })
            }
        }
        compose.onNodeWithText("Prefilled from Uno").assertExists()
        compose.onNodeWithContentDescription("Remove prefill")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        assertTrue(removed)
    }

    // At 200% text a long label pushed the ✕ past the chip's edge, where the clip cut it to a sliver.
    @Test
    fun theRemoveButtonStaysInsideTheChipAtLargeText() {
        val widths = (200..600 step 10).toList() // Many widths, so one hits that case.
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                PartloreTheme {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        widths.forEach { width ->
                            // requiredWidth ignores the test screen's own width.
                            Box(Modifier.requiredWidth(width.dp).testTag("box $width")) {
                                PlPrefillChip("Prefilled from Arduino Uno R3", "Remove $width", onRemove = {})
                            }
                        }
                    }
                }
            }
        }
        widths.forEach {
            val button = compose.onNodeWithContentDescription("Remove $it")
            button.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
            val inside = compose.onNodeWithTag("box $it").getUnclippedBoundsInRoot().right
            assertTrue("✕ crosses the edge at $it dp", button.getUnclippedBoundsInRoot().right <= inside)
        }
    }
}
