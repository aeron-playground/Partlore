package dev.partlore.core.content

import dev.partlore.core.model.PinDirection
import dev.partlore.core.model.PinInfo
import dev.partlore.core.model.PinSafety
import dev.partlore.core.model.Pinout
import dev.partlore.core.model.PinoutLayout
import dev.partlore.core.model.PlacedBoard
import dev.partlore.core.model.Rotation
import dev.partlore.tools.content.ship.Mode
import dev.partlore.tools.packer.Packer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

// Real content carries real checked_on dates, so this packs with the real date, not the test TODAY.
// Pin 1 of every real header sits where the cited figure shows it (see the plan's verified layout table).
class RealPinoutTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun pinout(id: String): Pinout {
        val content = File(System.getProperty("partlore.contentDir"))
        val result = Packer(content, tmp.newFolder()).pack(Mode.PREVIEW)
        check(result is Packer.Result.Packed) { result.diagnostics.take(5).joinToString("\n") { it.plain("") } }
        return openPack(result.file).use { checkNotNull(it.pinout(id)) }
    }

    private fun PlacedBoard.cellOf(pin: PinInfo): Pair<Int, Int> = pins.single {
        it.pinId == pin.id
    }.let { it.x to it.y }

    // S3 and C3: J1 down the left, J3 down the right, from the antenna end, as each drawing shows.
    @Test
    fun espBoardsHaveTheirHeadersWhereTheDrawingShowsThem() {
        for ((id, count, firstLeft) in listOf(
            Triple("espressif/esp32-s3-devkitc-1", 22, "3V3"),
            Triple("espressif/esp32-c3-devkitm-1", 15, "GND"),
        )) {
            val p = pinout(id)
            val board = PinoutLayout.place(p, Rotation.R0)
            fun pin(header: String, index: Int) = p.pins.single { it.headerId == header && it.index == index }
            assertEquals(id, 0 to 1, board.cellOf(pin("j1", 1)))
            assertEquals(id, firstLeft, pin("j1", 1).boardLabel)
            assertEquals(id, board.columns - 1 to 1, board.cellOf(pin("j3", 1)))
            for (index in 1..count) {
                assertEquals(
                    "$id row $index",
                    board.cellOf(pin("j1", index)).second,
                    board.cellOf(pin("j3", index)).second,
                )
            }
            assertEquals(id, emptyList<String>(), board.unplacedHeaders)
            assertEquals(id, 2 * count, board.pins.size)
        }
        // The C3 board prints 2 where its guide writes IO2.
        assertEquals(
            "2",
            pinout("espressif/esp32-c3-devkitm-1").pins.single {
                it.headerId == "j1" && it.index == 4
            }.boardLabel,
        )
    }

    // Pico family: J0 runs down the left from the USB end, then back up the right, as Figure 4 shows.
    @Test
    fun picoBoardsHavePin1TopLeftAndPin40TopRight() {
        for (id in PICOS) {
            val p = pinout(id)
            val board = PinoutLayout.place(p, Rotation.R0)
            fun pad(index: Int) = p.pins.single { it.headerId == "j0" && it.index == index }
            assertEquals(id, 0 to 1, board.cellOf(pad(1)))
            assertEquals(id, board.columns - 1 to 1, board.cellOf(pad(40)))
            assertEquals(id, "VBUS", pad(40).modulePad)
            for (n in 1..20) {
                assertEquals("$id pads $n and ${41 - n}", board.cellOf(pad(n)).second, board.cellOf(pad(41 - n)).second)
            }
            assertEquals(id, emptyList<String>(), board.unplacedHeaders)
            assertEquals(id, 43, board.pins.size)
        }
    }

    // GPIO23, 24, 25 and 29 serve the board itself (on the Pico W, its wireless chip), so no pad has them.
    @Test
    fun picoPadsCarryGpio0To22And26To28() {
        val expected = ((0..22) + (26..28)).map { "GPIO$it" }
        for (id in PICOS) {
            val gpios = pinout(id).pins.mapNotNull { it.chipName }.filter { it.startsWith("GPIO") }
            assertEquals(id, expected, gpios.sortedBy { it.removePrefix("GPIO").toInt() })
        }
    }

    @Test
    fun devKitCHas3v3TopLeftAndGndTopRight() {
        val p = pinout("espressif/esp32-devkitc-v4-wroom-32e")
        val board = PinoutLayout.place(p, Rotation.R0)
        assertEquals(0 to 1, board.cellOf(p.pins.single { it.headerId == "j2" && it.index == 1 }))
        assertEquals("3V3", p.pins.single { it.headerId == "j2" && it.index == 1 }.boardLabel)
        assertEquals(board.columns - 1 to 1, board.cellOf(p.pins.single { it.headerId == "j3" && it.index == 1 }))
        assertEquals("GND", p.pins.single { it.headerId == "j3" && it.index == 1 }.boardLabel)
        assertEquals(emptyList<String>(), board.unplacedHeaders)
        assertEquals(38, board.pins.size)
    }

    @Test
    fun wroomPad25IsAtTheBottomOfTheRightEdge() {
        val p = pinout("espressif/esp32-wroom-32e")
        val board = PinoutLayout.place(p, Rotation.R0)
        assertEquals(board.columns - 1 to 14, board.cellOf(p.pins.single { it.index == 25 }))
        assertEquals(38, board.pins.size)
    }

    @Test
    fun unoD0IsTheRightmostTopPinAndA0TheLeftmostAnalogPin() {
        val p = pinout("arduino/uno-r3")
        val board = PinoutLayout.place(p, Rotation.R0)
        val top = board.pins.filter { it.y == 0 }
        val d0 = p.pins.single { it.headerId == "digital-low" && it.index == 1 }
        assertEquals(top.maxOf { it.x }, board.cellOf(d0).first)
        val a0 = p.pins.single { it.headerId == "analog" && it.index == 1 }
        val analog = p.pins.filter { it.headerId == "analog" }.map { board.cellOf(it).first }
        assertEquals(analog.min(), board.cellOf(a0).first)
        assertEquals(38, board.pins.size)
    }

    // Every run's pin 1, so a flipped `first` or `row1` on any real run fails here.
    @Test
    fun wroomPads1And15And38StartTheirRuns() {
        val p = pinout("espressif/esp32-wroom-32e")
        val board = PinoutLayout.place(p, Rotation.R0)
        assertEquals(0 to 1, board.cellOf(p.pins.single { it.index == 1 }))
        assertEquals(1 to board.rows - 1, board.cellOf(p.pins.single { it.index == 15 }))
        assertEquals(board.columns - 1 to 1, board.cellOf(p.pins.single { it.index == 38 }))
    }

    @Test
    fun unoHeadersStartWhereTheBoardShowsThem() {
        val p = pinout("arduino/uno-r3")
        val board = PinoutLayout.place(p, Rotation.R0)
        fun xs(header: String) = p.pins.filter { it.headerId == header }.map { board.cellOf(it).first }
        fun pin1(header: String, row: Int = 1) =
            board.cellOf(p.pins.single { it.headerId == header && it.index == 1 && it.row == row })
        // IOH starts with D8 at its right end and sits left of IOL on the top edge.
        assertEquals(xs("digital-high").max() to 0, pin1("digital-high"))
        assertTrue(xs("digital-high").max() < xs("digital-low").min())
        // POWER starts with NC at its left end and sits left of AD on the bottom edge.
        assertEquals(xs("power").min() to board.rows - 1, pin1("power"))
        assertTrue(xs("power").max() < xs("analog").min())
        // ICSP: pin 1 (CIPO) at the top of the left line, row 2 beside it on the right.
        val icsp = p.pins.filter { it.headerId == "icsp" }.map { board.cellOf(it) }
        val cipo = pin1("icsp")
        assertEquals(icsp.minOf { it.first } to icsp.minOf { it.second }, cipo)
        assertEquals(cipo.first + 1 to cipo.second, pin1("icsp", row = 2))
    }

    // Both headers top to bottom, antenna up: the NodeMCU PCB view and the D1 mini photos.
    @Test
    fun esp8266HeadersReadAsPrinted() {
        val nodemcuLeft = "A0 RSV RSV SD3 SD2 SD1 CMD SD0 CLK GND 3V3 EN RST GND Vin"
        val nodemcuRight = "D0 D1 D2 D3 D4 3V3 GND D5 D6 D7 D8 RX TX GND 3V3"
        val sides = mapOf(
            NODEMCU to listOf("j1" to nodemcuLeft, "j2" to nodemcuRight),
            D1_MINI to listOf("j2" to "RST A0 D0 D5 D6 D7 D8 3V3", "j3" to "TX RX D1 D2 D3 D4 GND 5V"),
        )
        for ((id, headers) in sides) {
            val p = pinout(id)
            val board = PinoutLayout.place(p, Rotation.R0)
            for ((side, header) in headers.withIndex()) {
                val (headerId, labels) = header
                val column = p.pins.filter { it.headerId == headerId }.sortedBy { board.cellOf(it).second }
                assertEquals("$id $headerId", labels.split(" "), column.map { it.boardLabel })
                val x = if (side == 0) 0 else board.columns - 1
                column.forEach { assertEquals("$id ${it.id}", x, board.cellOf(it).first) }
            }
            assertEquals(id, emptyList<String>(), board.unplacedHeaders)
        }
    }

    @Test
    fun dLabelsMapToTheArduinoCoreGpios() {
        val gpios = mapOf("D0" to 16, "D1" to 5, "D2" to 4, "D3" to 0, "D4" to 2, "D5" to 14, "D6" to 12) +
            mapOf("D7" to 13, "D8" to 15, "RX" to 3, "TX" to 1)
        for (id in ESP8266_BOARDS) {
            val pins = pinout(id).pins
            for ((label, n) in gpios) {
                val pin = pins.single { it.boardLabel == label }
                assertEquals("$id $label", "GPIO$n", pin.chipName)
                assertEquals("$id $label", "$n", pin.arduino)
            }
        }
    }

    // GPIO0 and GPIO2 high, GPIO15 low start the program in flash.
    @Test
    fun onlyD3D4AndD8AreStrappingPins() {
        for (id in ESP8266_BOARDS) {
            val strapping = pinout(id).pins.filter { it.strapping != null }.sortedBy { it.boardLabel }
            assertEquals(id, listOf("D3", "D4", "D8"), strapping.map { it.boardLabel })
            assertEquals(id, listOf("high", "high", "low"), strapping.map { it.strapping?.mustBe })
        }
    }

    @Test
    fun flashPinsAreAvoid() {
        val flash = (6..11).map { "GPIO$it" }
        for (id in ESP8266_BOARDS) {
            pinout(id).pins.filter { it.chipName in flash }.forEach {
                assertEquals("$id ${it.id}", PinSafety.Avoid, it.safe)
            }
        }
        val nodemcuFlash = pinout(NODEMCU).pins.mapNotNull { it.chipName }.filter { it in flash }
        assertEquals(flash, nodemcuFlash.sortedBy { it.removePrefix("GPIO").toInt() })
    }

    // The RSV under A0 is the chip's own ADC input, after the divider: it takes only 1.0 V.
    @Test
    fun nodemcuRsvUnderA0IsTheBareAdcPin() {
        val pin = pinout(NODEMCU).pins.single { it.headerId == "j1" && it.index == 2 }
        assertEquals("RSV", pin.boardLabel)
        assertEquals("TOUT", pin.chipName)
        assertEquals(PinSafety.Avoid, pin.safe)
    }

    // Pad order from the Eagle files and the Nano ESP32 schematic, with "-" where nothing is printed.
    @Test
    fun arduinoHeadersFollowTheCadFiles() {
        fun names(p: Pinout, header: String, name: (PinInfo) -> String?) =
            p.pins.filter { it.headerId == header }.sortedBy { (it.index - 1) * 2 + it.row }.joinToString(" ") {
                name(it) ?: "-"
            }
        val nano = pinout(NANO)
        assertEquals("TX1 RX0 RST GND D2 D3 D4 D5 D6 D7 D8 D9 D10 D11 D12", names(nano, "j1") { it.boardLabel })
        assertEquals("VIN GND RST 5V A7 A6 A5 A4 A3 A2 A1 A0 REF 3V3 D13", names(nano, "j2") { it.boardLabel })
        val esp = pinout(NANO_ESP32)
        assertEquals("D13 3.3V B0 A0 A1 A2 A3 A4 A5 A6 A7 VBUS B1 - VIN", names(esp, "jp1") { it.boardLabel })
        assertEquals("TX1 RX0 RST - D2 D3 D4 D5 D6 D7 D8 D9 D10 D11 D12", names(esp, "jp2") { it.boardLabel })
        val mega = pinout(MEGA)
        val ids = mapOf(
            "power" to "nc ioref reset 3v3 5v gnd-power-6 gnd-power-7 vin",
            "adcl" to (0..7).joinToString(" ") { "a$it" },
            "adch" to (8..15).joinToString(" ") { "a$it" },
            "jp6" to "scl sda aref gnd-jp6-4 d13 d12 d11 d10 d9 d8",
            "pwml" to (0..7).joinToString(" ") { "d$it" },
            "communication" to (21 downTo 14).joinToString(" ") { "d$it" },
            "xio" to "5v-xio-1 5v-xio-2 ${(22..53).joinToString(" ") { "d$it" }} gnd-xio-35 gnd-xio-36",
        )
        for ((header, want) in ids) assertEquals(header, want, names(mega, header) { it.id })
    }

    // USB end on the left for all three, as the Eagle boards and the Nano ESP32 manual cover show it.
    @Test
    fun arduinoRunsStartWhereTheBoardsShowThem() {
        val runs = listOf(
            Triple(NANO, "j1", "top right"), Triple(NANO, "j2", "bottom right"), Triple(NANO, "icsp", "right bottom"),
            Triple(NANO_ESP32, "jp2", "top right"), Triple(NANO_ESP32, "jp1", "bottom left"),
            Triple(MEGA, "power", "bottom left"), Triple(MEGA, "adch", "bottom left"), Triple(MEGA, "jp6", "top left"),
            Triple(MEGA, "communication", "top right"), Triple(MEGA, "xio", "right top"),
        )
        for ((id, rows) in runs.groupBy({ it.first }, { it.second to it.third })) {
            val p = pinout(id)
            val board = PinoutLayout.place(p, Rotation.R0)
            assertEquals(id, emptyList<String>(), board.unplacedHeaders)
            for ((header, where) in rows) {
                val (edge, first) = where.split(" ")
                val cells = p.pins.filter { it.headerId == header && it.row == 1 }.sortedBy { it.index }.map {
                    board.cellOf(it)
                }
                val all = p.pins.filter { it.headerId == header }.map { board.cellOf(it) }
                val onEdge = when (edge) {
                    "top" -> all.minOf { it.second } == 0
                    "bottom" -> all.maxOf { it.second } == board.rows - 1
                    else -> all.maxOf { it.first } == board.columns - 1
                }
                assertTrue("$id $header on the $edge edge", onEdge)
                val start = when (first) {
                    "left" -> cells.minOf { it.first } == cells.first().first
                    "right" -> cells.maxOf { it.first } == cells.first().first
                    "top" -> cells.minOf { it.second } == cells.first().second
                    else -> cells.maxOf { it.second } == cells.first().second
                }
                assertTrue("$id $header starts at the $first", start)
            }
        }
    }

    // The default "By Arduino pin" number and the GPIO behind each name, from the arduino_nano_nora variant.
    @Test
    fun nanoEsp32LabelsMapToTheVariantGpios() {
        val gpios = listOf(44, 43, 5, 6, 7, 8, 9, 10, 17, 18, 21, 38, 47, 48).mapIndexed { n, g -> "D$n" to g } +
            listOf(1, 2, 3, 4, 11, 12, 13, 14).mapIndexed { n, g -> "A$n" to g }
        val pins = pinout(NANO_ESP32).pins
        for ((name, gpio) in gpios) {
            val pin = pins.single { it.boardLabel == name || name in it.aliases }
            assertEquals(name, "GPIO$gpio", pin.chipName)
            assertEquals(name, name.removePrefix("D"), pin.arduino)
        }
    }

    // B0 and B1 carry the chip's boot pins GPIO46 and GPIO0, as the schematic shows.
    @Test
    fun nanoEsp32BootPinsAreStrappingPins() {
        val pins = pinout(NANO_ESP32).pins
        val roles = pins.filter { it.strapping != null }.associate { it.id to it.strapping?.role }
        assertEquals(mapOf("a2" to "jtag-source", "b0" to "boot-mode", "b1" to "boot-mode"), roles)
        assertEquals("GPIO46", pins.single { it.id == "b0" }.chipName)
        assertEquals("GPIO0", pins.single { it.id == "b1" }.chipName)
    }

    // The Mega has I2C on D20/D21 and SPI on D50-D53, not where a UNO shield expects them.
    @Test
    fun megaI2cAndSpiAreNotWhereTheUnoHasThem() {
        val pins = pinout(MEGA).pins.associateBy { it.id }
        for ((ids, chip) in listOf(listOf("sda", "d20") to "PD1", listOf("scl", "d21") to "PD0")) {
            ids.forEach { assertEquals(it, chip, pins.getValue(it).chipName) }
        }
        val spi = listOf("d50" to "PB3 CIPO", "d51" to "PB2 COPI", "d52" to "PB1 SCK", "d53" to "PB0 SS")
        for ((id, want) in spi) {
            val (chip, signal) = want.split(" ")
            val pin = pins.getValue(id)
            assertEquals(id, chip, pin.chipName)
            assertTrue(id, pin.functions.any { it.type == "spi" && it.signal == signal && it.isDefault })
        }
        listOf("a4", "a5").forEach { id -> assertTrue(id, pins.getValue(id).functions.none { it.type == "i2c" }) }
    }

    // ADC6 and ADC7 have no port on the ATmega328P, so they cannot be digital pins.
    @Test
    fun nanoA6AndA7AreAnalogInputsOnly() {
        val pins = pinout(NANO).pins.associateBy { it.id }
        for (n in 6..7) {
            val pin = pins.getValue("a$n")
            assertEquals("ADC$n", pin.chipName)
            assertEquals(PinDirection.In, pin.direction)
            assertEquals(listOf("adc"), pin.functions.map { it.type })
        }
    }

    private companion object {
        val PICOS = listOf("raspberry-pi/pico", "raspberry-pi/pico-w", "raspberry-pi/pico-2")
        const val NODEMCU = "nodemcu/devkit-v1-0"
        const val D1_MINI = "lolin/d1-mini"
        val ESP8266_BOARDS = listOf(NODEMCU, D1_MINI)
        const val NANO = "arduino/nano"
        const val MEGA = "arduino/mega-2560-r3"
        const val NANO_ESP32 = "arduino/nano-esp32"
    }
}
