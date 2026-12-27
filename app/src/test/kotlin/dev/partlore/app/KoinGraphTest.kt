package dev.partlore.app

import androidx.test.core.app.ApplicationProvider
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.content.PackContentRepository
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.userdata.BenchRepository
import dev.partlore.core.userdata.UserSettingsRepository
import dev.partlore.feature.bench.BenchViewModel
import dev.partlore.feature.calculators.DividerViewModel
import dev.partlore.feature.calculators.LedResistorViewModel
import dev.partlore.feature.compare.CompareViewModel
import dev.partlore.feature.glossary.GlossaryViewModel
import dev.partlore.feature.library.CategoryViewModel
import dev.partlore.feature.library.LibraryHomeViewModel
import dev.partlore.feature.onboarding.OnboardingViewModel
import dev.partlore.feature.part.PartViewModel
import dev.partlore.feature.picker.PickerViewModel
import dev.partlore.feature.pinout.PinoutViewModel
import dev.partlore.feature.search.SearchViewModel
import dev.partlore.feature.settings.SettingsViewModel
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class) // don't start the real app's Koin here
class KoinGraphTest {
    // Each test builds its own Koin; closing it closes the settings file, so the next test starts clean.
    private val apps = mutableListOf<KoinApplication>()

    @After
    fun tearDown() {
        apps.forEach { it.close() }
        stopKoin()
    }

    @Test
    fun everyScreenDependencyResolves() {
        // The fake keeps the ViewModels from opening the real pack, which Robolectric can't load.
        val koin =
            koinApplication {
                androidContext(ApplicationProvider.getApplicationContext())
                modules(appModules + module { single<ContentRepository> { FakeContentRepository() } })
            }.also { apps += it }.koin
        assertNotNull(koin.get<UserSettingsRepository>())
        assertNotNull(koin.get<MainViewModel>())
        assertNotNull(koin.get<SettingsViewModel>())
        assertNotNull(koin.get<OnboardingViewModel>())
        assertNotNull(koin.get<LibraryHomeViewModel>())
        assertNotNull(koin.get<CategoryViewModel> { parametersOf("boards") })
        assertNotNull(koin.get<PartViewModel> { parametersOf("example/devboard-v1") })
        assertNotNull(koin.get<PinoutViewModel> { parametersOf("example/devboard-v1", null) })
        assertNotNull(koin.get<PinoutViewModel> { parametersOf("example/devboard-v1", "io21") })
        assertNotNull(koin.get<SearchViewModel>())
        assertNotNull(koin.get<LedResistorViewModel> { parametersOf(null) })
        assertNotNull(koin.get<LedResistorViewModel> { parametersOf("example/devboard-v1") })
        assertNotNull(koin.get<DividerViewModel>())
        assertNotNull(koin.get<BenchRepository>())
        assertNotNull(koin.get<BenchViewModel>())
        assertNotNull(koin.get<CompareViewModel> { parametersOf(null) })
        assertNotNull(koin.get<CompareViewModel> { parametersOf("example/devboard-v1") })
        assertNotNull(koin.get<PickerViewModel>())
        assertNotNull(koin.get<GlossaryViewModel>())
        assertNotNull(koin.get<AppShortcuts>())
    }

    @Test
    fun theAppReadsTheBundledPack() {
        val koin =
            koinApplication {
                androidContext(ApplicationProvider.getApplicationContext())
                modules(appModules)
            }.also { apps += it }.koin
        assertTrue(koin.get<ContentRepository>() is PackContentRepository)
    }
}
