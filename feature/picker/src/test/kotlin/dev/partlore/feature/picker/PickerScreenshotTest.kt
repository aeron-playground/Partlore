package dev.partlore.feature.picker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.designsystem.theme.PartloreThemeMode
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Dark
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Light
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.PartCard
import dev.partlore.core.model.PartPage
import dev.partlore.core.testing.SampleContent
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val PHONE = "w411dp-h891dp-xhdpi"
private const val PHONE_TALL = "w411dp-h2400dp-xhdpi"
private const val TABLET = "w840dp-h1200dp-mdpi"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = PHONE)
class PickerScreenshotTest {
    private val boards =
        listOf(
            board(SampleContent.classicCard, SampleContent.classicBoard),
            board(SampleContent.devCard, SampleContent.devBoard),
        )
    private val wifi = PickerAnswers(wireless = Wireless.WiFi)
    private val question = PickerState(0, wifi, rankBoards(boards, wifi))
    private val fiveVoltWifi = PickerAnswers(wireless = Wireless.WiFi, logic = LogicNeed.FiveVolt)
    private val results = PickerState(QUESTION_COUNT, fiveVoltWifi, rankBoards(boards, fiveVoltWifi))

    @Test fun questionLight() = shot("picker_question_light", Light) { Picker(question) }

    @Test fun questionDark() = shot("picker_question_dark", Dark) { Picker(question) }

    @Test
    @Config(qualifiers = PHONE_TALL)
    fun questionLightFont200() = shot("picker_question_light_font200", Light, fontScale = 2f) { Picker(question) }

    @Test
    @Config(qualifiers = TABLET)
    fun questionTabletLight() = shot("picker_question_tablet_light", Light) { Picker(question) }

    @Test fun resultsLight() = shot("picker_results_light", Light) { Picker(results) }

    @Test fun resultsDark() = shot("picker_results_dark", Dark) { Picker(results) }

    @Test
    @Config(qualifiers = PHONE_TALL)
    fun resultsLightFont200() = shot("picker_results_light_font200", Light, fontScale = 2f) { Picker(results) }

    @Test
    @Config(qualifiers = TABLET)
    fun resultsTabletLight() = shot("picker_results_tablet_light", Light) { Picker(results) }

    private fun board(card: PartCard, page: PartPage) = PickerBoard(card, page.glance, page.dangerCount)

    @Composable
    private fun Picker(state: PickerState) = PickerScreen(ContentResult.Ok(state), PickerActions())

    private fun shot(name: String, mode: PartloreThemeMode, fontScale: Float = 1f, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                PartloreTheme(mode = mode, content = content)
            }
        }
}
