package dev.partlore.core.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumbersTest {
    @Test
    fun parsesCommaDecimals() {
        assertEquals(3.3, parseNumber("3,3")!!, 0.0)
        assertEquals(5.0, parseNumber(" 5 ")!!, 0.0)
        assertEquals(3.0, parseNumber("3.")!!, 0.0)
    }

    @Test
    fun halfTypedNumbersAreNotNumbers() {
        listOf("", " ", "-", ".", ",", "1e400", "NaN", "3..3", "abc", "3f", "0x1p3").forEach {
            assertNull(it, parseNumber(it))
        }
    }

    @Test
    fun parsesResistorShorthand() {
        assertEquals(4_700.0, parseOhms("4k7")!!, 1e-9)
        assertEquals(4_700.0, parseOhms("4.7k")!!, 1e-9)
        assertEquals(4_700.0, parseOhms("4,7K")!!, 1e-9)
        assertEquals(1_000_000.0, parseOhms("1M")!!, 1e-9)
        assertEquals(470.0, parseOhms("470R")!!, 1e-9)
        assertEquals(470.0, parseOhms("470")!!, 1e-9)
        assertEquals(2_200.0, parseOhms("2.2 kΩ")!!, 1e-9)
        assertEquals(10_000.0, parseOhms("10k ohm")!!, 1e-9)
    }

    // "1m" could mean milliohms or megohms, so it is refused, not guessed.
    @Test
    fun rejectsLowercaseM() {
        assertNull(parseOhms("1m"))
    }

    @Test
    fun rejectsBrokenResistances() {
        listOf("", "k", "4k7k", "4.7k7", "-", "abc").forEach { assertNull(it, parseOhms(it)) }
    }

    @Test
    fun scalesToPrefix() {
        val ohms = listOf(SiPrefix.None, SiPrefix.Kilo, SiPrefix.Mega)
        val amps = listOf(SiPrefix.Micro, SiPrefix.Milli, SiPrefix.None)
        assertEquals(Scaled("4.7", SiPrefix.Kilo), scale(4_700.0, ohms, 3))
        assertEquals(Scaled("1", SiPrefix.Mega), scale(1_000_000.0, ohms, 3))
        assertEquals(Scaled("330", SiPrefix.None), scale(330.0, ohms, 3))
        assertEquals(Scaled("9.09", SiPrefix.Milli), scale(0.0090909, amps, 3))
        assertEquals(Scaled("76.7", SiPrefix.Micro), scale(0.00007674, amps, 3))
        assertEquals(Scaled("3.297", SiPrefix.None), scale(3.2971, listOf(SiPrefix.None), 4))
    }

    // 999.6 Ω rounds to 1000 Ω at 3 digits, so it must read "1 kΩ", not "1000 Ω".
    @Test
    fun roundingUpMovesToTheNextPrefix() {
        assertEquals(Scaled("1", SiPrefix.Kilo), scale(999.6, listOf(SiPrefix.None, SiPrefix.Kilo), 3))
    }

    // "4,700" could be 4.7 or 4700, and a wrong guess is a wrong resistor.
    @Test
    fun refusesThousandsSeparators() {
        listOf("1,000", "3,300", "-1,000", "100,000").forEach { assertNull(it, parseNumber(it)) }
        listOf("4,700", "10,000", "4,700k", "4,700 Ω", "1,000,000").forEach { assertNull(it, parseOhms(it)) }
        assertEquals(0.125, parseNumber("0,125")!!, 0.0)
        assertEquals(3.3, parseNumber("3,3")!!, 0.0)
        assertEquals(1.0, parseNumber("1,0000")!!, 0.0)
        assertEquals(4700.0, parseOhms("4,7k")!!, 1e-9)
    }
}
