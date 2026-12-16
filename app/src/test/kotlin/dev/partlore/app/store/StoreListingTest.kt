package dev.partlore.app.store

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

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
}
