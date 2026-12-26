package dev.partlore.feature.glossary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import dev.partlore.core.designsystem.components.PlTermDefinition
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.designsystem.theme.PartloreThemeMode
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Dark
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Light
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.GlossaryTerm
import dev.partlore.core.testing.SampleContent
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val PHONE = "w411dp-h891dp-xhdpi"
private const val TABLET = "w840dp-h1200dp-mdpi"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = PHONE)
class GlossaryScreenshotTest {
    @Test fun glossaryLight() = shot("glossary_light", Light) { Glossary() }

    @Test fun glossaryDark() = shot("glossary_dark", Dark) { Glossary() }

    @Test fun glossaryLightFont200() = shot("glossary_200_light", Light, fontScale = 2f) { Glossary() }

    @Test
    @Config(qualifiers = TABLET)
    fun glossaryTabletLight() = shot("glossary_tablet_light", Light) { Glossary() }

    @Test fun glossarySheetLight() = shot("glossary_sheet_light", Light) { Sheet() }

    @Test fun glossarySheetDark() = shot("glossary_sheet_dark", Dark) { Sheet() }

    @Test fun glossaryEmptyLight() = shot("glossary_empty_light", Light) { Glossary(emptyList()) }

    @Composable
    private fun Glossary(terms: List<GlossaryTerm> = SampleContent.glossary) =
        GlossaryScreen(ContentResult.Ok(terms), onClose = {})

    // A sheet opens in its own window, which a screenshot can't capture; draw its content on the sheet colour.
    @Composable
    private fun Sheet() = Box(
        Modifier
            .fillMaxWidth()
            .background(PartloreTheme.colors.surfaceRaised)
            .padding(PartloreTheme.spacing.space16),
    ) {
        PlTermDefinition(SampleContent.strappingPin, onOpenSource = {})
    }

    private fun shot(name: String, mode: PartloreThemeMode, fontScale: Float = 1f, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                PartloreTheme(mode = mode, content = content)
            }
        }
}
