package dev.partlore.feature.calculators

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.designsystem.theme.PartloreThemeMode
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Dark
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Light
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
class CalculatorsScreenshotTest {
    private val led = LedState(supply = "3.3", led = "2", prefilledFrom = "Example DevBoard V1")

    @Test fun ledResultLight() = shot("calc_led_result_light", Light) { Led(led) }

    @Test fun ledResultDark() = shot("calc_led_result_dark", Dark) { Led(led) }

    @Test
    @Config(qualifiers = PHONE_TALL)
    fun ledResultLightFont200() = shot("calc_led_result_light_font200", Light, fontScale = 2f) { Led(led) }

    @Test
    @Config(qualifiers = TABLET)
    fun ledTablet() = shot("calc_led_tablet", Light) { Led(led) }

    @Test fun ledInvalidLight() = shot("calc_led_invalid_light", Light) { Led(LedState(supply = "3.3", led = "3.4")) }

    private val find = DividerState(vin = "5", r1 = "10k", r2 = "4k7")
    private val pick = DividerState(mode = DividerMode.PickResistors, vin = "5", target = "3.3")

    @Test fun dividerFindLight() = shot("calc_divider_find_light", Light) { Divider(find) }

    @Test fun dividerFindDark() = shot("calc_divider_find_dark", Dark) { Divider(find) }

    @Test
    @Config(qualifiers = PHONE_TALL)
    fun dividerPickLightFont200() = shot("calc_divider_pick_light_font200", Light, fontScale = 2f) { Divider(pick) }

    @Test
    @Config(qualifiers = TABLET)
    fun dividerTablet() = shot("calc_divider_tablet", Light) { Divider(pick) }

    @Test fun toolsHomeLight() = shot("tools_home_light", Light) { Tools() }

    @Test fun toolsHomeDark() = shot("tools_home_dark", Dark) { Tools() }

    @Test fun toolsHomeLightFont200() = shot("tools_home_light_font200", Light, fontScale = 2f) { Tools() }

    @Test
    @Config(qualifiers = TABLET)
    fun toolsHomeTablet() = shot("tools_home_tablet", Light) { Tools() }

    @Composable
    private fun Tools() = ToolsHomeRoute(onOpenLedResistor = {
    }, onOpenDivider = {}, onOpenCompare = {}, onOpenPicker = {}, onOpenGlossary = {})

    @Composable
    private fun Divider(state: DividerState) = DividerScreen(state, DividerActions({}, {}, {}, {}, {}), onBack = {})

    @Composable
    private fun Led(state: LedState) = LedResistorScreen(state, LedActions({}, {}, {}, {}), onBack = {})

    private fun shot(name: String, mode: PartloreThemeMode, fontScale: Float = 1f, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                PartloreTheme(mode = mode, content = content)
            }
        }
}
