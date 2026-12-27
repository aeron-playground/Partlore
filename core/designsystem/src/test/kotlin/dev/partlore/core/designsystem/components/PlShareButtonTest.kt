package dev.partlore.core.designsystem.components

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class PlShareButtonTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    @Test
    fun tappingTellsTheCaller() {
        var taps = 0
        compose.setContent { PartloreTheme { PlShareButton(onClick = { taps++ }) } }
        val button = compose.onNodeWithContentDescription("Share part")
        button.assertTouchWidthIsEqualTo(48.dp).assertTouchHeightIsEqualTo(48.dp)
        button.performClick()
        assertEquals(1, taps)
    }

    @Test
    fun sharingOpensTheShareSheet() {
        compose.setContent {
            PartloreTheme {
                val share = rememberTextSharer()
                PlShareButton(onClick = { share("Nano", "text") })
            }
        }
        compose.onNodeWithContentDescription("Share part").performClick()

        val sheet = shadowOf(ApplicationProvider.getApplicationContext<Application>()).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, sheet.action)
        val send = checkNotNull(sheet.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java))
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals("text/plain", send.type)
        assertEquals("text", send.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("Nano", send.getStringExtra(Intent.EXTRA_SUBJECT))
    }
}
