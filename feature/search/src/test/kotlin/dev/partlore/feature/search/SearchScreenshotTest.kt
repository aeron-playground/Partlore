package dev.partlore.feature.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.designsystem.theme.PartloreThemeMode
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Dark
import dev.partlore.core.designsystem.theme.PartloreThemeMode.Light
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.SearchResults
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
class SearchScreenshotTest {
    private val results = SearchState(query = "gpio", result = ContentResult.Ok(SampleContent.searchResults))

    @Test fun resultsLight() = shot("search_results_light", Light) { Page(results) }

    @Test fun resultsDark() = shot("search_results_dark", Dark) { Page(results) }

    @Test
    @Config(qualifiers = PHONE_TALL)
    fun resultsLightFont200() = shot("search_results_light_font200", Light, fontScale = 2f) { Page(results) }

    @Test
    @Config(qualifiers = TABLET)
    fun resultsTabletLight() = shot("search_results_tablet_light", Light) { Page(results) }

    @Test fun suggestionsLight() = shot("search_suggestions_light", Light) { Page(SearchState()) }

    @Test fun suggestionsDark() = shot("search_suggestions_dark", Dark) { Page(SearchState()) }

    @Test fun nothingFoundLight() = shot("search_nothing_light", Light) {
        Page(SearchState(query = "zzz", result = ContentResult.Ok(SearchResults())))
    }

    @Composable
    private fun Page(state: SearchState) {
        val field = remember { TextFieldState(state.query) }
        SearchScreen(state, field, onFilter = {}, actions = SearchActions({}, { _, _ -> }, {}))
    }

    private fun shot(name: String, mode: PartloreThemeMode, fontScale: Float = 1f, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                PartloreTheme(mode = mode, content = content)
            }
        }
}
