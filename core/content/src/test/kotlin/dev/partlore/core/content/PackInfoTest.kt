package dev.partlore.core.content

import dev.partlore.core.model.PackInfo
import dev.partlore.tools.content.ship.Mode
import dev.partlore.tools.content.testing.ContentFixture
import dev.partlore.tools.content.testing.ContentFixture.Companion.BOARD_DIR
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PackInfoTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun info(mode: Mode = Mode.RELEASE, change: ContentFixture.() -> Unit = {}): PackInfo {
        val pack =
            buildPack(tmp, mode) {
                addBoard()
                addGlossary()
                change()
            }
        return openPack(pack).use { it.packInfo() }
    }

    @Test
    fun packInfoSaysWhatThePackHolds() {
        val info = info()
        assertEquals("0.0.1", info.version)
        assertEquals(1, info.partCount)
        assertEquals(2, info.termCount)
        assertTrue(info.fingerprint, Regex("[0-9a-f]{7}").matches(info.fingerprint))
    }

    @Test
    fun aPackWithoutAGlossaryHasNoTerms() =
        assertEquals(0, openPack(buildPack(tmp) { addBoard() }).use { it.packInfo() }.termCount)

    @Test
    fun onlyAPreviewPackIsAPreview() {
        assertFalse(info(Mode.RELEASE).isPreview)
        assertTrue(info(Mode.PREVIEW).isPreview)
    }

    @Test
    fun theFingerprintChangesWithTheContent() {
        val before = info().fingerprint
        assertEquals("the same content gives the same fingerprint", before, info().fingerprint)
        val after = info { edit("$BOARD_DIR/part.yaml") { it.replace("name: Test Board", "name: Test Bord") } }
        assertNotEquals(before, after.fingerprint)
    }
}
