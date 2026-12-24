package dev.partlore.core.userdata

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import dev.partlore.core.model.ThemeSetting
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreBenchRepositoryTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun storeFile() = File(tmp.root, "user_settings.preferences_pb")

    private fun newStore(scope: CoroutineScope): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = scope, produceFile = ::storeFile)

    @Test
    fun nothingIsSavedOnAFreshInstall() = runTest(UnconfinedTestDispatcher()) {
        val repo = DataStoreBenchRepository(newStore(backgroundScope))
        assertEquals(emptyList<String>(), repo.saved.first())
        assertEquals(emptyList<String>(), repo.recent.first())
    }

    @Test
    fun savedPartsAreNewestFirstWithoutDuplicates() = runTest(UnconfinedTestDispatcher()) {
        val repo = DataStoreBenchRepository(newStore(backgroundScope))
        repo.setSaved("a/one", true)
        repo.setSaved("b/two", true)
        repo.setSaved("a/one", true)
        assertEquals(listOf("b/two", "a/one"), repo.saved.first())
    }

    @Test
    fun unsavingRemovesOnlyThatPart() = runTest(UnconfinedTestDispatcher()) {
        val repo = DataStoreBenchRepository(newStore(backgroundScope))
        repo.setSaved("a/one", true)
        repo.setSaved("b/two", true)
        repo.setSaved("a/one", false)
        assertEquals(listOf("b/two"), repo.saved.first())
    }

    @Test
    fun theLastChoiceWins() = runTest(UnconfinedTestDispatcher()) {
        val repo = DataStoreBenchRepository(newStore(backgroundScope))
        repo.setSaved("a/one", true)
        repo.setSaved("a/one", false)
        repo.setSaved("a/one", true)
        assertEquals(listOf("a/one"), repo.saved.first())
    }

    @Test
    fun eachToggleFlipsOnce() = runTest(UnconfinedTestDispatcher()) {
        val repo = DataStoreBenchRepository(newStore(backgroundScope))
        repeat(3) { repo.toggleSaved("a/one") }
        assertEquals(listOf("a/one"), repo.saved.first())
        repo.toggleSaved("a/one")
        assertEquals(emptyList<String>(), repo.saved.first())
    }

    @Test
    fun openingAPartAgainMovesItToTheFront() = runTest(UnconfinedTestDispatcher()) {
        val repo = DataStoreBenchRepository(newStore(backgroundScope))
        repo.markOpened("a/one")
        repo.markOpened("b/two")
        repo.markOpened("a/one")
        assertEquals(listOf("a/one", "b/two"), repo.recent.first())
    }

    @Test
    fun recentStopsAtTen() = runTest(UnconfinedTestDispatcher()) {
        val repo = DataStoreBenchRepository(newStore(backgroundScope))
        repeat(12) { repo.markOpened("p/$it") }
        val recent = repo.recent.first()
        assertEquals(RECENT_LIMIT, recent.size)
        assertEquals("p/11", recent.first())
        assertEquals("p/2", recent.last())
    }

    @Test
    fun savedAndRecentSurviveARestart() = runTest(UnconfinedTestDispatcher()) {
        val firstScope = CoroutineScope(Job() + UnconfinedTestDispatcher(testScheduler))
        val first = DataStoreBenchRepository(newStore(firstScope))
        first.setSaved("a/one", true)
        first.markOpened("b/two")
        firstScope.cancel() // only one DataStore may own a file at a time

        val reopened = DataStoreBenchRepository(newStore(backgroundScope))
        assertEquals(listOf("a/one"), reopened.saved.first())
        assertEquals(listOf("b/two"), reopened.recent.first())
    }

    @Test
    fun aDamagedFileGivesEmptyListsAndSavingStillWorks() = runTest(UnconfinedTestDispatcher()) {
        // Not a valid settings file: a field that claims 127 bytes, followed by 2.
        storeFile().writeBytes(byteArrayOf(0x0A, 0x7F, 0x13, 0x00))
        val repo = DataStoreBenchRepository(userSettingsDataStore(backgroundScope, ::storeFile))
        assertEquals(emptyList<String>(), repo.saved.first())
        repo.setSaved("a/one", true)
        assertEquals(listOf("a/one"), repo.saved.first())
    }

    @Test
    fun benchDataLeavesTheSettingsAlone() = runTest(UnconfinedTestDispatcher()) {
        val store = newStore(backgroundScope)
        val settings = DataStoreUserSettingsRepository(store)
        settings.setTheme(ThemeSetting.Bench)
        DataStoreBenchRepository(store).setSaved("a/one", true)
        assertEquals(ThemeSetting.Bench, settings.settings.first().theme)
    }
}
