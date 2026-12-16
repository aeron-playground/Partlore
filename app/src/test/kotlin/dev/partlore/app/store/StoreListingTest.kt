package dev.partlore.app.store

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

/** The listing F-Droid reads now and Play may read later. Play's limits are the stricter ones. */
class StoreListingTest {
    private val listing = File("../fastlane/metadata/android/en-US")

    @Test
    fun storeTextFitsTheLimits() {
        mapOf("title.txt" to 30, "short_description.txt" to 80, "full_description.txt" to 4000).forEach { (name, max) ->
            val text = listing.resolve(name).readText().trimEnd('\n')
            val length = text.codePointCount(0, text.length) // Play counts characters, not bytes.
            assertTrue("$name is $length characters, the limit is $max", length in 1..max)
        }
    }

    @Test
    fun storeImagesMeetTheSpecs() {
        val images = listing.resolve("images")
        val icon = ImageIO.read(images.resolve("icon.png"))
        assertEquals(512 to 512, icon.width to icon.height)
        assertTrue("icon.png is over 1 MB", images.resolve("icon.png").length() <= 1024 * 1024)
        val banner = ImageIO.read(images.resolve("featureGraphic.png"))
        assertEquals(1024 to 500, banner.width to banner.height)
        assertFalse("featureGraphic.png has an alpha channel", banner.colorModel.hasAlpha())
        val shots = images.resolve("phoneScreenshots").listFiles().orEmpty().filter { it.extension == "png" }
        assertTrue("${shots.size} phone screenshots, Play wants 2 to 8", shots.size in 2..8)
        shots.forEach { file ->
            val shot = ImageIO.read(file)
            val (short, long) = minOf(shot.width, shot.height) to maxOf(shot.width, shot.height)
            assertFalse("${file.name} has an alpha channel", shot.colorModel.hasAlpha())
            assertTrue("${file.name} is ${shot.width}×${shot.height}", short >= 320 && long <= 3840)
            assertTrue("${file.name} is longer than 2.3 × its width", long * 10 <= short * 23)
        }
    }
}
