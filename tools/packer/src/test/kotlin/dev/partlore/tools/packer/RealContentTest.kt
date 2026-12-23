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

    // A tolerant control pin such as the Pico's 3V3_EN must not turn an RP2040 board into "some".
    @Test
    fun fiveVoltGlanceCountsOnlyGpioPins() {
        val release = (Packer(content, tmp.root).pack(Mode.RELEASE) as Packer.Result.Packed).file
        val glance = query(release, "SELECT part_id, five_v_tolerant FROM glance").associate { it[0] to it[1] }
        val expected = mapOf(
            "arduino/uno-r3" to "all",
            "arduino/nano" to "all",
            "arduino/mega-2560-r3" to "all",
            "arduino/nano-esp32" to "none",
            "raspberry-pi/pico" to "none",
            "raspberry-pi/pico-2" to "some",
            "raspberry-pi/pico-w" to "none",
            "nodemcu/devkit-v1-0" to "none",
            "lolin/d1-mini" to "none",
        )
        assertEquals(expected, glance.filterKeys { it in expected })
    }

    private companion object {
        val CHECKED = listOf(
            "arduino/mega-2560-r3",
            "arduino/nano",
            "arduino/nano-esp32",
            "arduino/uno-r3",
            "espressif/esp32-c3-devkitm-1",
            "espressif/esp32-devkitc-v4-wroom-32e",
            "espressif/esp32-s3-devkitc-1",
            "espressif/esp32-wroom-32e",
            "lolin/d1-mini",
            "nodemcu/devkit-v1-0",
            "raspberry-pi/pico",
            "raspberry-pi/pico-2",
            "raspberry-pi/pico-w",
        )
    }
}
