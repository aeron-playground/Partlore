package dev.partlore.feature.compare

import dev.partlore.core.model.Cite
import dev.partlore.core.model.SpecRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompareRowsTest {
    private fun spec(
        key: String,
        label: String,
        number: Double? = null,
        typ: Double? = null,
        text: String? = null,
        condition: String? = null,
        unit: String? = "V",
    ) = SpecRow(key, label, unit, null, typ, null, number, text, condition, Cite("s1", 1, null, null))

    private val logic33 = spec("io.logic_level", "Logic level", number = 3.3)
    private val logic5 = spec("io.logic_level", "Logic level", number = 5.0)
    private val wifi = spec("radio.wifi", "Wi-Fi", text = "802.11 b/g/n", unit = null)
    private val usb = spec("usb.connector", "USB connector", text = "USB-B", unit = null)

    @Test
    fun rowsLineUpByKey() {
        val rows = compareRows(listOf(listOf(logic33, wifi), listOf(wifi, logic5)))
        assertEquals(listOf("io.logic_level", "radio.wifi"), rows.map { it.key })
        assertEquals("Logic level", rows[0].label)
        assertEquals(listOf("3.3 V", "5 V"), rows[0].values)
        assertEquals(listOf("802.11 b/g/n", "802.11 b/g/n"), rows[1].values)
    }

    @Test
    fun rowsFollowTheFirstPartThenNewKeys() {
        val rows = compareRows(listOf(listOf(wifi, logic33), listOf(usb, logic5)))
        assertEquals(listOf("radio.wifi", "io.logic_level", "usb.connector"), rows.map { it.key })
    }

    @Test
    fun aMissingKeyIsNotListedAndDiffers() {
        val row = compareRows(listOf(listOf(logic33), emptyList())).single()
        assertEquals(listOf("3.3 V", null), row.values)
        assertTrue(row.differs)
    }

    @Test
    fun aRepeatedKeyKeepsEveryValueWithItsCondition() {
        val usb5 = spec("input.voltage", "Input voltage", typ = 5.0, condition = "USB")
        val pin33 = spec("input.voltage", "Input voltage", typ = 3.3, condition = "3V3 pin")
        assertEquals(listOf("5 V (USB)\n3.3 V (3V3 pin)"), compareRows(listOf(listOf(usb5, pin33))).single().values)
    }

    @Test
    fun sameValuesDoNotDiffer() = assertFalse(compareRows(listOf(listOf(wifi), listOf(wifi))).single().differs)

    @Test
    fun onePartNeverDiffers() = assertFalse(compareRows(listOf(listOf(logic33, wifi))).any { it.differs })
}
