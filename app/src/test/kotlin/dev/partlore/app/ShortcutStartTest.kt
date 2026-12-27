package dev.partlore.app

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import dev.partlore.app.navigation.OpenRequest
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.testing.FakeContentRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.loadKoinModules
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

private const val LOAD_TIMEOUT_MS = 5_000L
private const val NO_PINOUT = "This part has no pinout yet."

// The real app, started the way an app-icon shortcut starts it.
@RunWith(RobolectricTestRunner::class)
@Config(application = PartloreApplication::class)
class ShortcutStartTest {
    @get:Rule val compose = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val search = Intent(context, MainActivity::class.java).setAction(OpenRequest.ACTION_SEARCH)

    private fun pinout(partId: String) = Intent(context, MainActivity::class.java)
        .setAction(OpenRequest.ACTION_PINOUT)
        .putExtra(OpenRequest.EXTRA_PART_ID, partId)

    @Before
    fun useSampleContent() = loadKoinModules(module { single<ContentRepository> { FakeContentRepository() } })

    @After
    fun tearDown() {
        stopKoin()
        File(context.filesDir, "datastore/user_settings.preferences_pb").delete()
    }

    private fun start(intent: Intent): ActivityScenario<MainActivity> =
        ActivityScenario.launch<MainActivity>(intent).also {
            waitForText("Skip") // Onboarding comes first on a fresh install, and the request waits for it.
            compose.onNodeWithText("Skip").performClick()
        }

    @Test
    fun rotationDoesNotRepeatTheShortcut() {
        start(pinout("example/devboard-v1")).use { app ->
            waitForText("Example DevBoard V1")
            compose.onNodeWithContentDescription("Back").performClick()
            waitForText("Starter boards")
            app.recreate()
            waitForText("Starter boards")
            compose.onNodeWithContentDescription("Back").assertDoesNotExist()
        }
    }

    @Test
    fun aShortcutWorksWhileTheAppIsOpen() {
        start(Intent(context, MainActivity::class.java)).use { app ->
            waitForText("Starter boards")
            app.onActivity { InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(it, search) }
            compose.waitForIdle()
            compose.onNode(hasText("Search") and isSelected()).assertExists()
        }
    }

    @Test
    fun theSearchShortcutStartsANewSearch() {
        start(Intent(context, MainActivity::class.java)).use { app ->
            waitForText("Starter boards")
            compose.onNode(hasText("Search") and isSelectable()).performClick()
            compose.onNode(hasSetTextAction()).performTextInput("old words")
            compose.onNode(hasSetTextAction()).performImeAction() // Closes the keyboard.
            app.onActivity { InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(it, search) }
            compose.waitForIdle()
            compose.onNodeWithText("old words").assertDoesNotExist()
            compose.onNode(hasSetTextAction()).assertIsFocused()
        }
    }

    @Test
    fun shortcutsAppearAfterOnboarding() {
        val manager = context.getSystemService(ShortcutManager::class.java)
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use {
            waitForText("Skip")
            assertEquals(emptyList<ShortcutInfo>(), manager.dynamicShortcuts)
            compose.onNodeWithText("Skip").performClick()
            waitForText("Starter boards") // Asking the screen lets the main thread run.
            compose.waitUntil(LOAD_TIMEOUT_MS) { manager.dynamicShortcuts.map { it.id } == listOf("search") }
        }
    }

    @Test
    fun anUnknownPartShowsAnEmptyPage() {
        start(pinout("nobody/nothing")).use {
            waitForText(NO_PINOUT)
            compose.onNodeWithContentDescription("Back").performClick()
            waitForText("Starter boards")
        }
    }

    private fun waitForText(text: String) =
        compose.waitUntil(LOAD_TIMEOUT_MS) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
}
