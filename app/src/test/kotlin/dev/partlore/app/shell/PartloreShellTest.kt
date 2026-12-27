package dev.partlore.app.shell

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.partlore.app.navigation.OpenRequest
import dev.partlore.core.designsystem.components.PlButton
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PartloreShellTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    @Test
    fun benchGearOpensSettingsAndReselectingBenchGoesBack() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Bench").performClick()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Settings page").assertExists()
        compose.onNodeWithText("Bench").performClick()
        compose.onNodeWithText("Nothing saved yet. Tap ★ on any part.").assertExists()
    }

    @Test
    fun toolsTabShowsCalculators() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Tools").performClick()
        compose.onNodeWithText("Open LED resistor").performClick()
        compose.onNodeWithText("LED resistor").assertExists()
        compose.onNodeWithText("Close calculator").performClick()
        compose.onNodeWithText("Open divider").performClick()
        compose.onNodeWithText("Divider page").assertExists()
        compose.onNodeWithText("Close calculator").performClick()
        compose.onNodeWithText("Tools page").assertExists()
    }

    @Test
    fun compareOpensFromTools() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Tools").performClick()
        compose.onNodeWithText("Open compare").performClick()
        compose.onNodeWithText("Compare page").assertExists()
        compose.onNodeWithText("Close compare").performClick()
        compose.onNodeWithText("Tools page").assertExists()
    }

    @Test
    fun pickerOpensFromTools() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Tools").performClick()
        compose.onNodeWithText("Open picker").performClick()
        compose.onNodeWithText("Picker page").assertExists()
        compose.onNodeWithText("Close picker").performClick()
        compose.onNodeWithText("Tools page").assertExists()
    }

    @Test
    fun glossaryOpensFromTools() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Tools").performClick()
        compose.onNodeWithText("Open glossary").performClick()
        compose.onNodeWithText("Glossary page").assertExists()
        compose.onNodeWithText("Close glossary").performClick()
        compose.onNodeWithText("Tools page").assertExists()
    }

    @Test
    fun aPartOpenedFromCompareKeepsCompareBelowIt() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Open boards").performClick()
        compose.onNodeWithText("Open the dev board").performClick()
        compose.onNodeWithText("Compare this part").performClick()
        compose.onNodeWithText("Open example/devboard-v1 from compare").performClick()
        compose.onNodeWithText("Go back").performClick()
        compose.onNodeWithText("Compare page with example/devboard-v1").assertExists()
    }

    @Test
    fun aHiddenTabKeepsItsPageAndItsState() {
        val counterPage: @androidx.compose.runtime.Composable (ShellNav) -> Unit = {
            var taps by rememberSaveable { mutableIntStateOf(0) }
            PlButton("Tapped $taps", onClick = { taps++ })
        }
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens(settings = counterPage)) } }
        compose.onNodeWithText("Bench").performClick()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Tapped 0").performClick()
        compose.onNodeWithText("Library").performClick()
        compose.onNodeWithText("Bench").performClick()
        compose.onNodeWithText("Tapped 1").assertExists()
    }

    @Test
    fun theOpenPageSurvivesRecreation() {
        val restore = StateRestorationTester(compose)
        restore.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Bench").performClick()
        compose.onNodeWithContentDescription("Settings").performClick()
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Settings page").assertExists()
    }

    @Test
    fun libraryPagesStackUpAndBackClosesTheTopOne() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Open boards").performClick()
        compose.onNodeWithText("Open the dev board").performClick()
        compose.onNodeWithText("Part example/devboard-v1").assertExists()
        compose.onNodeWithText("Go back").performClick()
        compose.onNodeWithText("Category boards").assertExists()
    }

    @Test
    fun aPartOpensItsPinoutAndBackReturns() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Open boards").performClick()
        compose.onNodeWithText("Open the dev board").performClick()
        compose.onNodeWithText("Open pinout").performClick()
        compose.onNodeWithText("Pinout example/devboard-v1").assertExists()
        compose.onNodeWithText("Close pinout").performClick()
        compose.onNodeWithText("Part example/devboard-v1").assertExists()
    }

    // The viewer gets the whole screen, and red light can't leave a bright tab bar under it.
    @Test
    fun thePinoutViewerHidesTheTabs() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Open boards").performClick()
        compose.onNodeWithText("Open the dev board").performClick()
        compose.onNodeWithText("Bench").assertExists()
        compose.onNodeWithText("Open pinout").performClick()
        compose.onNodeWithText("Bench").assertDoesNotExist()
        compose.onNodeWithText("Close pinout").performClick()
        compose.onNodeWithText("Bench").assertExists()
    }

    @Test
    fun aFoundPinOpensItsPinoutAndBackReturnsToSearch() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Search").performClick()
        compose.onNodeWithText("Open a found pin").performClick()
        compose.onNodeWithText("Pinout example/devboard-v1 on io21").assertExists()
        compose.onNodeWithText("Close pinout").performClick()
        compose.onNodeWithText("Search page").assertExists()
    }

    @Test
    fun aFoundGotchaOpensItsPartAtTheGotchasAndBackReturnsToSearch() {
        compose.setContent { PartloreTheme { PartloreShell(screens = fakeScreens()) } }
        compose.onNodeWithText("Search").performClick()
        compose.onNodeWithText("Open a found gotcha").performClick()
        compose.onNodeWithText("Part example/devboard-v1 at its gotchas").assertExists()
        compose.onNodeWithText("Go back").performClick()
        compose.onNodeWithText("Search page").assertExists()
    }

    @Test
    fun aRequestOpensItsPageOnce() {
        var request by mutableStateOf<OpenRequest?>(OpenRequest.PartPinout("example/devboard-v1"))
        var opened = 0
        compose.setContent {
            PartloreTheme {
                PartloreShell(screens = fakeScreens(), request = request, onOpen = {
                    opened++
                    request = null
                })
            }
        }
        compose.onNodeWithText("Pinout example/devboard-v1").assertExists()
        assertEquals(1, opened)
        compose.onNodeWithText("Close pinout").performClick()
        compose.onNodeWithText("Open boards").assertExists()

        request = OpenRequest.Search
        compose.onNodeWithText("Search page").assertExists()
        assertEquals(2, opened)
    }
}
