package dev.partlore.feature.bench

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.SampleContent
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp-xhdpi")
class BenchHomeScreenTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private val opened = mutableListOf<String>()
    private var settings = 0

    private fun show(state: ContentResult<BenchState>) = compose.setContent {
        PartloreTheme { BenchHomeScreen(state, onOpenPart = { opened += it }, onOpenSettings = { settings++ }) }
    }

    @Test
    fun emptyBenchExplainsTheStar() {
        show(ContentResult.Ok(BenchState(emptyList(), emptyList())))
        compose.onNodeWithText("Nothing saved yet. Tap ★ on any part.").assertExists()
        compose.onNodeWithText("Parts you open show up here.").assertExists()
    }

    @Test
    fun tappingACardOpensThePart() {
        show(ContentResult.Ok(BenchState(listOf(SampleContent.devCard), emptyList())))
        compose.onNodeWithText(SampleContent.devCard.name).performClick()
        assertEquals(listOf(SampleContent.devCard.id), opened)
    }

    @Test
    fun settingsStayReachable() {
        show(ContentResult.Ok(BenchState(emptyList(), emptyList())))
        compose.onNodeWithContentDescription("Settings").performClick()
        assertEquals(1, settings)
    }

    @Test
    fun aFailureIsNotShownAsAnEmptyBench() {
        show(ContentResult.Failed(ContentProblem.Damaged, "bad pack"))
        compose.onNodeWithText("Nothing saved yet. Tap ★ on any part.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Settings").assertExists()
    }
}
