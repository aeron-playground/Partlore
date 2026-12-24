package dev.partlore.feature.compare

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
class CompareScreenshotTest {
    private val pages = listOf(SampleContent.devBoard, SampleContent.classicBoard)
    private val two =
        CompareState(
            columns = pages.map { CompareColumn(it.id, it.name, it.partStatus.level) },
            specs = compareRows(pages.map { it.specs }),
            absoluteMax = compareRows(pages.map { it.absoluteMax }),
            onlyDifferences = false,
        )
    private val empty = CompareState(emptyList(), emptyList(), emptyList(), onlyDifferences = false)

    @Test fun compareLight() = shot("compare_light", Light) { Compare(two) }

    @Test fun compareDark() = shot("compare_dark", Dark) { Compare(two) }

    @Test
    @Config(qualifiers = PHONE_TALL)
    fun compareLightFont200() = shot("compare_light_font200", Light, fontScale = 2f) { Compare(two) }

    @Test
    @Config(qualifiers = TABLET)
    fun compareTabletLight() = shot("compare_tablet_light", Light) { Compare(two) }

    @Test fun compareEmptyLight() = shot("compare_empty_light", Light) { Compare(empty) }

    @Composable
    private fun Compare(state: CompareState) =
        CompareScreen(ContentResult.Ok(state), ContentResult.Ok(emptyList()), CompareActions())

    private fun shot(name: String, mode: PartloreThemeMode, fontScale: Float = 1f, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                PartloreTheme(mode = mode, content = content)
            }
        }
}
