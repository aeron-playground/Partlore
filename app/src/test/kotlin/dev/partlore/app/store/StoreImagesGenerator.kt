package dev.partlore.app.store

import android.content.Context
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import dev.partlore.app.MainActivity
import dev.partlore.app.PartloreApplication
import dev.partlore.app.R
import dev.partlore.core.content.BundledPack
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.content.PackContentRepository
import dev.partlore.core.content.PackInstaller
import dev.partlore.core.designsystem.theme.PartloreTheme
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.loadKoinModules
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

private const val LOAD_TIMEOUT_MS = 10_000L
private const val ICON_PX = 512
private const val ICON_CROP = 108f / 72f // Launchers show the middle 72 of 108 dp.
private const val BANNER_WIDTH_PX = 1024
private const val BANNER_HEIGHT_PX = 500
private val IMAGES = File("../fastlane/metadata/android/en-US/images")

/** Draws the store images. Runs only with STORE_IMAGES=1, inside :app:testFossDebugUnitTest. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = PartloreApplication::class, qualifiers = "w411dp-h731dp-xxhdpi") // 1233×2193 px, close to 9:16.
class StoreImagesGenerator {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    // Onboarding shows first and the Library loads after it, so this swap is in place in time.
    @Before
    fun useTheReleasePack() {
        loadKoinModules(module { single<ContentRepository> { releasePack() } })
    }

    @After
    fun tearDown() {
        stopKoin()
        File(context.filesDir, "datastore/user_settings.preferences_pb").delete()
    }

    @Test
    fun shot1Library() {
        startApp()
        compose.onRoot().save("phoneScreenshots/1.png")
    }

    @Test
    fun shot2Part() {
        openDevKitC()
        compose.onRoot().save("phoneScreenshots/2.png")
    }

    @Test
    fun shot3Pinout() {
        openDevKitC()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Open pinout"))
        compose.onNodeWithText("Open pinout").performClick()
        waitFor("Strapping") // The pinout legend, so the board has loaded.
        compose.onRoot().save("phoneScreenshots/3.png")
    }

    @Test
    fun shot4Search() {
        search("D13", until = "Arduino UNO R3")
        compose.onRoot().save("phoneScreenshots/4.png")
    }

    @Test
    fun shot5PinSheet() {
        search("D13", until = "Arduino UNO R3")
        compose.onAllNodesWithText("Arduino UNO R3", substring = true)[0].performClick() // The D13 result, first.
        compose.waitForIdle()
        compose.onRoot().save("phoneScreenshots/5.png")
    }

    // 2 V is what a person types for their LED, as in the calculator's own screenshots.
    @Test
    fun shot6LedResistor() {
        startApp()
        compose.onNodeWithText("Tools").performClick()
        waitFor("LED resistor")
        compose.onNodeWithText("LED resistor").performClick()
        val fields = compose.onAllNodes(hasSetTextAction())
        fields[0].performTextInput("3.3")
        fields[1].performTextInput("2")
        // The result is one TalkBack node, so its value is in the description, not the text.
        compose.waitUntil(LOAD_TIMEOUT_MS) {
            compose.onAllNodesWithContentDescription("150", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithContentDescription("150", substring = true)[0].performScrollTo()
        compose.onRoot().save("phoneScreenshots/6.png")
    }

    @Test
    fun icon() {
        show { AppIcon(Modifier.requiredSize(px(ICON_PX), px(ICON_PX)).testTag("image")) }
        compose.onNodeWithTag("image").save("icon.png", keepAlpha = true)
    }

    // At xxhdpi the 40 sp name doesn't fit beside the icon on a 1024 px banner.
    @Test
    @Config(qualifiers = "w600dp-h900dp-xhdpi")
    fun featureGraphic() {
        show {
            PartloreTheme { Banner(Modifier.requiredSize(px(BANNER_WIDTH_PX), px(BANNER_HEIGHT_PX)).testTag("image")) }
        }
        compose.onNodeWithTag("image").save("featureGraphic.png")
    }

    // Swaps the real app's content for one image. setContent reuses the activity's ComposeView.
    private fun show(content: @Composable () -> Unit) {
        compose.runOnUiThread { compose.activity.setContent(content = content) }
        compose.waitForIdle()
    }

    private fun startApp() {
        waitFor("Skip")
        compose.onNodeWithText("Skip").performClick() // Onboarding, as on a first launch.
        waitFor("Starter boards")
    }

    private fun search(text: String, until: String) {
        startApp()
        compose.onNodeWithText("Search").performClick()
        compose.onNode(hasSetTextAction()).performTextInput(text)
        waitFor(until)
    }

    private fun openDevKitC() {
        search("DevKitC V4", until = "ESP32-DevKitC V4")
        compose.onAllNodesWithText("ESP32-DevKitC V4", substring = true)[0].performClick() // The part, first.
        waitFor("Built on ESP32-WROOM-32E") // Only the part page says this.
    }

    private fun waitFor(text: String) = compose.waitUntil(LOAD_TIMEOUT_MS) {
        compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    // The pack a release build ships, so the shots show what people get, not the debug drafts.
    private fun releasePack(): ContentRepository {
        val dir = File(checkNotNull(System.getProperty("partlore.releasePack")))
        val pack =
            BundledPack(readManifest = {
                dir.resolve("manifest.json").readText()
            }, open = { dir.resolve(it).inputStream() })
        val installer = PackInstaller(File(context.filesDir, "store-content"))
        return PackContentRepository(install = { force -> installer.install(pack, force) })
    }

    companion object {
        // A generator, not a check: StoreListingTest checks the files.
        @BeforeClass // Skipping before the compose rule means no activity starts.
        @JvmStatic
        fun onlyWhenAsked() = assumeTrue(System.getenv("STORE_IMAGES") == "1")
    }
}

@Composable
private fun px(pixels: Int) = with(LocalDensity.current) { pixels.toDp() }

/** Saves a node's pixels. Play wants screenshots and the banner without an alpha channel. */
private fun SemanticsNodeInteraction.save(name: String, keepAlpha: Boolean = false) {
    val bitmap = captureToImage().asAndroidBitmap()
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    val type = if (keepAlpha) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB
    val image = BufferedImage(bitmap.width, bitmap.height, type)
    image.setRGB(0, 0, bitmap.width, bitmap.height, pixels, 0, bitmap.width)
    val file = IMAGES.resolve(name)
    file.parentFile?.mkdirs()
    ImageIO.write(image, "png", file)
}

/** The launcher icon's two layers, cropped as launchers crop them. Play rounds the corners itself. */
@Composable
private fun AppIcon(modifier: Modifier = Modifier) = BoxWithConstraints(modifier.clipToBounds(), Alignment.Center) {
    val layer = Modifier.requiredSize(maxWidth * ICON_CROP) // Scaling a smaller drawing would blur its edges.
    Image(painterResource(R.drawable.ic_launcher_background), contentDescription = null, layer)
    Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, layer)
}

@Composable
private fun Banner(modifier: Modifier = Modifier) = Row(
    modifier.background(PartloreTheme.colors.surface).padding(PartloreTheme.spacing.space24),
    horizontalArrangement = Arrangement.spacedBy(PartloreTheme.spacing.space24),
    verticalAlignment = Alignment.CenterVertically,
) {
    AppIcon(Modifier.fillMaxHeight().aspectRatio(1f).clip(PartloreTheme.shapes.lg))
    Column(verticalArrangement = Arrangement.spacedBy(PartloreTheme.spacing.space8)) {
        Text("Partlore", style = PartloreTheme.typography.displayL, color = PartloreTheme.colors.textPrimary)
        Text(
            "Pinouts, specs and gotchas for dev boards. Works offline.",
            style = PartloreTheme.typography.title,
            color = PartloreTheme.colors.textSecondary,
        )
    }
}
