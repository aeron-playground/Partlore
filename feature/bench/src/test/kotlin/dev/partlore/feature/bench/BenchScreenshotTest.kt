package dev.partlore.feature.bench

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
class BenchScreenshotTest {
    private val filled =
        BenchState(
            saved = listOf(SampleContent.devCard),
            recent = listOf(SampleContent.classicCard, SampleContent.devCard),
        )
    private val empty = BenchState(emptyList(), emptyList())

    @Test fun benchLight() = shot("bench_light", Light) { Bench(filled) }

    @Test fun benchDark() = shot("bench_dark", Dark) { Bench(filled) }

    @Test
    @Config(qualifiers = PHONE_TALL)
    fun benchLightFont200() = shot("bench_light_font200", Light, fontScale = 2f) { Bench(filled) }

    @Test
    @Config(qualifiers = TABLET)
    fun benchTabletLight() = shot("bench_tablet_light", Light) { Bench(filled) }

    @Test fun benchEmptyLight() = shot("bench_empty_light", Light) { Bench(empty) }

    @Test fun benchEmptyDark() = shot("bench_empty_dark", Dark) { Bench(empty) }

    @Composable
    private fun Bench(state: BenchState) = BenchHomeScreen(ContentResult.Ok(state), {}, {})

    private fun shot(name: String, mode: PartloreThemeMode, fontScale: Float = 1f, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                PartloreTheme(mode = mode, content = content)
            }
        }
}
