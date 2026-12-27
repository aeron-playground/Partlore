package dev.partlore.app

import android.content.Context
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import androidx.test.core.app.ApplicationProvider
import dev.partlore.app.navigation.OpenRequest
import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.Pinout
import dev.partlore.core.testing.FakeBenchRepository
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.SampleContent
import dev.partlore.core.userdata.BenchRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val NANO = "arduino/nano"
private const val PICO = "raspberry-pi/pico"
private const val NO_PINOUT = "example/no-pinout"

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class) // don't start the real app's Koin here
class AppShortcutsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val shortcuts: List<ShortcutInfo>
        get() = context.getSystemService(ShortcutManager::class.java).dynamicShortcuts.sortedBy { it.rank }

    private fun pinout(id: String, name: String): Pair<String, ContentResult<Pinout>> =
        id to ContentResult.Ok(SampleContent.devBoardPinout.copy(partId = id, partName = name))

    private fun TestScope.publish(
        bench: BenchRepository,
        pinouts: Map<String, ContentResult<Pinout>> = mapOf(pinout(NANO, "Arduino Nano"), pinout(PICO, "Pico")),
    ) {
        val content = FakeContentRepository(pinouts = pinouts.toMutableMap())
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        backgroundScope.launch(dispatcher) { AppShortcuts(context, bench, content, dispatcher).keepUpdated() }
    }

    @Test
    fun withoutRecentPartsOnlySearchIsOffered() = runTest {
        publish(FakeBenchRepository())
        assertEquals(listOf("search"), shortcuts.map { it.id })
        assertEquals("Search", shortcuts.single().shortLabel)
    }

    @Test
    fun theNewestPartWithAPinoutIsOffered() = runTest {
        publish(FakeBenchRepository(recent = listOf(NO_PINOUT, NANO, PICO)))
        assertEquals(listOf("search", "last_pinout"), shortcuts.map { it.id })
        assertEquals("Last pinout", shortcuts.last().shortLabel)
        assertEquals("Pinout: Arduino Nano", shortcuts.last().longLabel)
    }

    @Test
    fun openingAnotherPartUpdatesTheShortcut() = runTest {
        val bench = FakeBenchRepository(recent = listOf(NANO))
        publish(bench)
        bench.markOpened(PICO)
        assertEquals(listOf("search", "last_pinout"), shortcuts.map { it.id })
        assertEquals("Pinout: Pico", shortcuts.last().longLabel)
    }

    // Saved parts and settings share one file with the recent list, so the list is sent again unchanged.
    @Test
    fun anUnchangedListIsNotPublishedAgain() = runTest {
        val sent = MutableSharedFlow<List<String>>()
        publish(object : BenchRepository by FakeBenchRepository() {
            override val recent = sent
        })
        sent.emit(listOf(NANO))
        context.getSystemService(ShortcutManager::class.java).removeAllDynamicShortcuts()
        sent.emit(listOf(NANO))
        assertEquals(emptyList<ShortcutInfo>(), shortcuts)
        sent.emit(listOf(PICO))
        assertEquals("Pinout: Pico", shortcuts.last().longLabel)
    }

    @Test
    fun eachShortcutOpensItsRequest() = runTest {
        publish(FakeBenchRepository(recent = listOf(NANO)))
        assertEquals(
            listOf(OpenRequest.Search, OpenRequest.PartPinout(NANO)),
            shortcuts.map { OpenRequest.of(it.intent) },
        )
        shortcuts.forEach { assertEquals(MainActivity::class.java.name, it.intent?.component?.className) }
    }

    @Test
    fun aBrokenPackStillOffersSearch() = runTest {
        val broken = ContentResult.Failed(ContentProblem.Damaged, "details")
        publish(FakeBenchRepository(recent = listOf(NANO)), mapOf(NANO to broken))
        assertEquals(listOf("search"), shortcuts.map { it.id })
    }
}
