package dev.partlore.tools.packer

import dev.partlore.tools.content.Validator
import dev.partlore.tools.content.ship.Mode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The real content/ folder: valid, every part packs with every pin, and release packs ship what ADR 0010 says. */
class RealContentTest {
    @get:Rule val tmp = TemporaryFolder()

    private val content = File(System.getProperty("partlore.contentDir"))

    @Test
    fun theRealContentIsValid() {
        val problems = Validator(content).validate(Mode.RELEASE).diagnostics
        assertEquals("", problems.joinToString("\n") { it.plain("content/") })
    }

    @Test
    fun everyPartPacksWithEveryPinInPreview() {
        val result = Packer(content, tmp.root).pack(Mode.PREVIEW) as Packer.Result.Packed
        Validator(content).validate(Mode.PREVIEW).content.parts.forEach { part ->
            val positions = part.pins?.headers?.sumOf { it.rows * it.pinsPerRow } ?: 0
            val pins = single(result.file, "SELECT count(*) FROM pin WHERE part_id = ?", part.id)
            assertEquals(part.id, positions.toString(), pins)
        }
        val ids = query(result.file, "SELECT id FROM part ORDER BY id").map { it.single() }
        assertEquals(CHECKED.sorted(), ids)
    }

    // Checked parts ship in full: the release pack (what release builds bundle) carries all of each part.
    @Test
    fun theCheckedPartsShipInFullInReleasePacks() {
        val release = (Packer(content, tmp.newFolder()).pack(Mode.RELEASE) as Packer.Result.Packed).file
        val preview = (Packer(content, tmp.newFolder()).pack(Mode.PREVIEW) as Packer.Result.Packed).file
        assertEquals(CHECKED.size.toString(), single(release, "SELECT count(*) FROM part"))
        for (part in CHECKED) {
            listOf("pin", "gotcha", "spec", "source").forEach { table ->
                val sql = "SELECT count(*) FROM $table WHERE part_id = ?"
                assertEquals("$part $table", single(preview, sql, part), single(release, sql, part))
            }
        }
    }

    private companion object {
        val CHECKED = listOf(
            "arduino/uno-r3",
            "espressif/esp32-c3-devkitm-1",
            "espressif/esp32-devkitc-v4-wroom-32e",
            "espressif/esp32-s3-devkitc-1",
            "espressif/esp32-wroom-32e",
            "raspberry-pi/pico",
            "raspberry-pi/pico-2",
            "raspberry-pi/pico-w",
        )
    }
}
