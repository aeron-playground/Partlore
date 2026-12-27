package dev.partlore.app.navigation

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OpenRequestTest {
    private val search = Intent(OpenRequest.ACTION_SEARCH)
    private val pinout = Intent(OpenRequest.ACTION_PINOUT).putExtra(OpenRequest.EXTRA_PART_ID, "arduino/nano")

    @Test
    fun eachActionBecomesItsRequest() {
        assertEquals(OpenRequest.Search, OpenRequest.of(search))
        assertEquals(OpenRequest.PartPinout("arduino/nano"), OpenRequest.of(pinout))
    }

    @Test
    fun aNormalStartAsksForNothing() {
        assertNull(OpenRequest.of(null))
        assertNull(OpenRequest.of(Intent(Intent.ACTION_MAIN)))
    }

    @Test
    fun aPinoutWithoutAPartAsksForNothing() {
        assertNull(OpenRequest.of(Intent(OpenRequest.ACTION_PINOUT)))
        assertNull(OpenRequest.of(Intent(OpenRequest.ACTION_PINOUT).putExtra(OpenRequest.EXTRA_PART_ID, " ")))
    }

    // Reopening the app from Recents sends the old intent again.
    @Test
    fun anIntentRepeatedByRecentsAsksForNothing() {
        assertNull(OpenRequest.of(search.addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)))
        assertNull(OpenRequest.of(pinout.addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)))
    }
}
