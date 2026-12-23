package dev.partlore.core.content

import dev.partlore.core.model.SearchQuery
import dev.partlore.tools.content.ship.Mode
import dev.partlore.tools.packer.Packer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.ClassRule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

// Searches on the real content in a release pack, as a person gets them.
class RealSearchTest {
    private fun search(text: String) = openPack(pack).use { it.search(text) }

    private fun assertPin(text: String, part: String, pin: String) {
        val hit = search(text).pins.firstOrNull { it.partId == part && it.pinId == pin }
        assertTrue("\"$text\" should find $pin on $part, got ${search(text).pins}", hit != null)
    }

    @Test
    fun eachPicoFindsItsOwnPin() {
        assertPin("pico gp15", "raspberry-pi/pico", "gp15")
        assertPin("pico w gp15", "raspberry-pi/pico-w", "gp15")
        assertPin("pico 2 gp15", "raspberry-pi/pico-2", "gp15")
    }

    // "D4" is GPIO2 on both ESP8266 boards and a plain pin on the Uno: the board name picks one.
    @Test
    fun d4FindsGpio2OnTheNamedBoard() {
        for ((text, part) in listOf("d4 nodemcu" to "nodemcu/devkit-v1-0", "d1 mini d4" to "lolin/d1-mini")) {
            val pins = search(text).pins
            assertEquals(text, part to "d4", pins.firstOrNull()?.let { it.partId to it.pinId })
            assertEquals(text, setOf(part), pins.map { it.partId }.toSet())
        }
    }

    // "Nano" names two boards: the word "esp32" keeps only the Nano ESP32.
    @Test
    fun nanoNamesTwoBoards() {
        fun pins(text: String) = search(text).pins.map { "${it.partId} ${it.pinId}" }
        assertEquals(listOf("arduino/nano d4", "arduino/nano-esp32 d4"), pins("nano d4"))
        assertEquals(listOf("arduino/nano-esp32 d4"), pins("nano esp32 d4"))
        assertEquals("arduino/mega-2560-r3 d20", pins("mega d20").firstOrNull())
    }

    @Test
    fun aPartAndAPinTogetherFindThatPin() {
        assertPin("esp32 gpio 34", "espressif/esp32-devkitc-v4-wroom-32e", "gpio34")
        assertPin("devkitc gpio34", "espressif/esp32-devkitc-v4-wroom-32e", "gpio34")
        assertPin("esp32 34", "espressif/esp32-devkitc-v4-wroom-32e", "gpio34")
    }

    @Test
    fun aBoardLabelOfTwoLettersIsFound() {
        assertPin("uno d4", "arduino/uno-r3", "d4")
        assertPin("d4", "arduino/uno-r3", "d4")
    }

    @Test
    fun wordsPeopleAddFromWebSearchStillFindThePin() {
        assertPin("uno pin d4", "arduino/uno-r3", "d4")
        assertPin("esp32 pin gpio 34", "espressif/esp32-devkitc-v4-wroom-32e", "gpio34")
        assertTrue(search("esp32 pinout").parts.any { it.id == "espressif/esp32-devkitc-v4-wroom-32e" })
    }

    @Test
    fun theAppsSuggestionsAllFindSomething() {
        SearchQuery.SUGGESTIONS.forEach { assertTrue("\"$it\" finds nothing", !search(it).isEmpty) }
    }

    @Test
    fun theCheckedS3AndC3BoardsShowTheirPins() {
        assertPin("esp32-s3-devkitc gpio4", "espressif/esp32-s3-devkitc-1", "gpio4")
        assertPin("esp32-c3-devkitm gpio9", "espressif/esp32-c3-devkitm-1", "gpio9")
    }

    companion object {
        @get:ClassRule
        @JvmStatic
        val tmp = TemporaryFolder()

        private val pack: File by lazy {
            val content = File(System.getProperty("partlore.contentDir"))
            val result = Packer(content, tmp.newFolder()).pack(Mode.RELEASE)
            check(result is Packer.Result.Packed) { result.diagnostics.take(5).joinToString("\n") { it.plain("") } }
            result.file
        }
    }
}
