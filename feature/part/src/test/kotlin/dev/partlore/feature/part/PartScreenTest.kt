package dev.partlore.feature.part

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.partlore.core.content.ContentLinks
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.Cite
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.FileStatus
import dev.partlore.core.model.I2cRow
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.VerificationLevel
import dev.partlore.core.testing.SampleContent
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val SUPPLY = "Supply voltage: 3 – 3.6 V (typ 3.3). Source: Example DevBoard Datasheet, page 28"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp-xhdpi")
class PartScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private val opened = mutableListOf<String>()
    private val links = mutableListOf<String>()

    private fun show(state: ContentResult<PartPage> = ContentResult.Ok(SampleContent.devBoard)) {
        val uri = object : UriHandler {
            override fun openUri(uri: String) {
                links += uri
            }
        }
        compose.setContent {
            CompositionLocalProvider(LocalUriHandler provides uri) {
                PartloreTheme {
                    PartScreen(
                        state,
                        onBack = {},
                        onOpenPart = { opened += it },
                        onOpenPinout = { opened += "pinout:$it" },
                        onOpenLedResistor = { opened += "led:$it" },
                        onOpenCompare = { opened += "compare:$it" },
                    )
                }
            }
        }
    }

    private fun showPage(openGotchas: Boolean) = compose.setContent {
        PartloreTheme {
            PartScreen(
                ContentResult.Ok(SampleContent.devBoard),
                onBack = {},
                onOpenPart = {},
                openGotchas = openGotchas,
            )
        }
    }

    @Test
    @Config(qualifiers = "w411dp-h700dp-xhdpi")
    fun aPageCanStartAtItsGotchas() {
        showPage(openGotchas = true)
        compose.onNodeWithText("Keep IO0 high at reset").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w411dp-h700dp-xhdpi")
    fun aPageNormallyStartsAtTheTop() {
        showPage(openGotchas = false)
        compose.onNodeWithText("Keep IO0 high at reset").assertDoesNotExist()
    }

    private fun scrollTo(matcher: SemanticsMatcher) =
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(matcher)

    @Test
    fun aPartWithPinsShowsAPreviewThatOpensTheViewer() {
        show()
        scrollTo(hasText("Open pinout"))
        compose.onNodeWithText("8 pins · 2 headers").assertExists()
        compose.onNodeWithText("Open pinout").performClick()
        assertEquals(listOf("pinout:example/devboard-v1"), opened)
    }

    @Test
    fun aPartWithoutPinsHasNoPinoutSection() {
        show(ContentResult.Ok(SampleContent.devBoard.copy(pinout = null)))
        compose.onNodeWithText("Open pinout").assertDoesNotExist()
    }

    @Test
    fun theHeroLeadsWithTheLeastCheckedStatus() {
        show()
        compose.onNodeWithText("Also called EDB1").assertExists()
        compose.onNodeWithText("Example Labs · Board").assertExists()
        compose.onAllNodesWithText("Not checked yet").onFirst().assertExists()
    }

    @Test
    fun dangerGotchasAreBannersAndCounted() {
        show()
        compose.onNodeWithContentDescription("Danger: 1").assertExists()
        compose.onAllNodesWithText("Power the board from one source only").onFirst().assertExists()
    }

    @Test
    fun emptySectionsAreLeftOut() {
        show()
        scrollTo(hasText("Key specs"))
        compose.onNodeWithText("I²C addresses").assertDoesNotExist()
    }

    @Test
    fun i2cAddressesShowWhenThePartHasThem() {
        show(
            ContentResult.Ok(
                SampleContent.devBoard.copy(i2c = listOf(I2cRow(0x3C, true, null, Cite("s1", 28, null, null)))),
            ),
        )
        scrollTo(hasText("0x3C"))
    }

    @Test
    fun tappingASpecShowsItsSource() {
        show()
        scrollTo(hasContentDescription(SUPPLY))
        compose.onNodeWithContentDescription(SUPPLY).performClick()
        compose.onNodeWithText("Retrieved 2026-10-04").assertExists()
        compose.onNodeWithText("Open the source").performClick()
        // The sheet is its own window with Android's own link handler, so it starts the browser directly.
        val started = shadowOf(ApplicationProvider.getApplicationContext<Application>()).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, started?.action)
        assertEquals("https://example.com/devboard.pdf", started?.data?.toString())
    }

    @Test
    fun shareSendsThePart() {
        show()
        compose.onNodeWithContentDescription("Share part").performClick()
        val sheet = shadowOf(ApplicationProvider.getApplicationContext<Application>()).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, sheet?.action)
        val send = sheet?.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        assertEquals("Example DevBoard V1", send?.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals("Example DevBoard V1", send?.getStringExtra(Intent.EXTRA_TEXT)?.lines()?.first())
    }

    @Test
    fun longPressCopiesTheValue() {
        show()
        scrollTo(hasContentDescription(SUPPLY))
        compose.onNodeWithContentDescription(SUPPLY).performTouchInput { longClick() }
        compose.waitForIdle()
        val clipboard = ApplicationProvider.getApplicationContext<Context>().getSystemService(
            ClipboardManager::class.java,
        )
        assertEquals("3 – 3.6 V (typ 3.3)", clipboard.primaryClip?.getItemAt(0)?.text.toString())
    }

    @Test
    fun reportAProblemOpensAPrefilledIssue() {
        show()
        scrollTo(hasText("Report a problem"))
        compose.onNodeWithText("Report a problem").performClick()
        assertEquals(listOf(ContentLinks.reportProblem("example/devboard-v1", "0.1.0")), links)
    }

    @Test
    fun relatedPartsOpen() {
        show()
        scrollTo(hasText("Example Classic Board"))
        compose.onNodeWithText("Example Classic Board").performClick()
        assertEquals(listOf("example/classic-board"), opened)
    }

    @Test
    fun toolsSectionOpensLedCalculator() {
        show()
        scrollTo(hasText("LED resistor"))
        compose.onNodeWithText("Tools for this part").assertExists()
        compose.onNodeWithText("LED resistor")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .performClick()
        assertEquals(listOf("led:example/devboard-v1"), opened)
    }

    // Checked on sections(): the page builds only visible rows, so a missing row proves nothing.
    @Test
    fun noLogicLevelAndNoSpecsNoToolsSection() {
        val board = SampleContent.devBoard
        assertTrue(PartSection.Tools in board.sections())
        val bare = board.copy(
            glance = board.glance.copy(logicLevelV = null),
            specs = emptyList(),
            absoluteMax = emptyList(),
        )
        assertFalse(PartSection.Tools in bare.sections())
    }

    @Test
    fun theCompareChipOpensCompare() {
        show()
        scrollTo(hasText("Compare with other parts"))
        compose.onNodeWithText("Compare with other parts").performClick()
        assertEquals(listOf("compare:example/devboard-v1"), opened)
    }

    @Test
    fun noLogicLevelStillOffersCompare() {
        val board = SampleContent.devBoard
        show(ContentResult.Ok(board.copy(glance = board.glance.copy(logicLevelV = null))))
        scrollTo(hasText("Compare with other parts"))
        compose.onNodeWithText("LED resistor").assertDoesNotExist()
    }

    @Test
    fun aCheckedFileSaysWhenAndAgainstWhatButNotWho() {
        val checked = FileStatus(VerificationLevel.Checked, listOf("alice"), "2026-10-04", listOf("s1"), null)
        show(ContentResult.Ok(SampleContent.devBoard.copy(partStatus = checked)))
        scrollTo(hasText("Checked on 2026-10-04, against Example DevBoard Datasheet."))
        compose.onAllNodesWithText("alice", substring = true).assertCountEquals(0)
    }

    @Test
    fun aCheckWithoutANameStillSaysWhenAndAgainstWhat() {
        val checked = FileStatus(VerificationLevel.Checked, emptyList(), "2026-10-04", listOf("s1"), null)
        show(ContentResult.Ok(SampleContent.devBoard.copy(partStatus = checked)))
        scrollTo(hasText("Checked on 2026-10-04, against Example DevBoard Datasheet."))
    }

    @Test
    fun aCheckedPartSaysCheckedWithoutACount() {
        val checked = FileStatus(VerificationLevel.Checked, listOf("alice"), "2026-10-04", listOf("s1"), null)
        show(
            ContentResult.Ok(
                SampleContent.devBoard.copy(partStatus = checked, pinsStatus = checked, gotchasStatus = checked),
            ),
        )
        compose.onAllNodesWithText("Checked").onFirst().assertExists()
        compose.onNodeWithText("Checked by 1 person").assertDoesNotExist()
    }

    @Test
    fun theStatusBadgeExplainsItself() {
        show()
        compose.onAllNodesWithText("Not checked yet").onFirst().performClick()
        compose.onNodeWithText("What this status means").assertExists()
    }

    @Test
    fun anUnknownPartSaysSo() {
        show(ContentResult.NotFound)
        compose.onNodeWithText("This part isn't in your content pack.").assertExists()
    }

    @Test
    fun theStarIsInTheTopBar() {
        var toggles = 0
        compose.setContent {
            PartloreTheme {
                PartScreen(
                    ContentResult.Ok(SampleContent.devBoard),
                    onBack = {},
                    onOpenPart = {},
                    saved = true,
                    onToggleSave = { toggles++ },
                )
            }
        }
        compose.onNodeWithContentDescription("Save part").assertIsOn().performClick()
        assertEquals(1, toggles)
    }

    @Test
    fun aMissingPartHasNoStar() {
        show(ContentResult.NotFound)
        compose.onNodeWithContentDescription("Save part").assertDoesNotExist()
    }

    @Test
    fun aGotchaLinkOpensItsDefinition() {
        show()
        val body = "Low at reset starts download mode. IO0 is a strapping pin."
        scrollTo(hasText(body))
        compose.onNodeWithText(body).performFirstLinkClick()
        compose.onNodeWithText(SampleContent.strappingPin.definition).assertExists()
    }

    @Test
    fun aDangerBannerLinkOpensItsDefinition() {
        val danger = SampleContent.devBoard.gotchas.first()
        val linked = danger.copy(
            body = "USB, the 5V pin or the 3V3 pin: never two at once, and never the [[GPIO pins]].",
        )
        show(ContentResult.Ok(SampleContent.devBoard.copy(gotchas = listOf(linked), terms = SampleContent.glossary)))
        // The banner merges its text for TalkBack, so the link sits in the unmerged body text.
        val shown = "USB, the 5V pin or the 3V3 pin: never two at once, and never the GPIO pins."
        compose.onAllNodesWithText(shown, useUnmergedTree = true)
            .onFirst()
            .performFirstLinkClick()
        compose.onNodeWithText("A pin your program can read as an input or drive as an output.").assertExists()
    }

    @Test
    fun anUnknownTermOpensNoSheet() {
        val boot = SampleContent.devBoard.gotchas[1].copy(body = "Read the [[flux capacitor]] note.")
        show(ContentResult.Ok(SampleContent.devBoard.copy(gotchas = listOf(boot))))
        scrollTo(hasText("Read the flux capacitor note."))
        compose.onNodeWithText("Read the flux capacitor note.").performFirstLinkClick()
        compose.onNodeWithContentDescription("Drag handle").assertDoesNotExist()
    }
}
