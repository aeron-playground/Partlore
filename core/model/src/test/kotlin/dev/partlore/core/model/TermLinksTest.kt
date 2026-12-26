package dev.partlore.core.model

import dev.partlore.core.model.TextPiece.Link
import dev.partlore.core.model.TextPiece.Plain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class TermLinksTest {
    private val sample = "Keep [[GPIO]]0 high, see [[strapping pins]]."

    @Test
    fun piecesSplitPlainAndLinks() {
        assertEquals(
            listOf(Plain("Keep "), Link("GPIO"), Plain("0 high, see "), Link("strapping pins"), Plain(".")),
            TermLinks.pieces(sample),
        )
    }

    @Test
    fun linksAtStartAndEnd() {
        assertEquals(listOf(Link("ADC"), Plain(" reads "), Link("VIN")), TermLinks.pieces("[[ADC]] reads [[VIN]]"))
    }

    @Test
    fun unclosedBracketsStayPlain() {
        assertEquals(listOf(Plain("a [[ADC and [b]")), TermLinks.pieces("a [[ADC and [b]"))
    }

    @Test
    fun noLinksIsOnePiece() {
        assertEquals(listOf(Plain("no links")), TermLinks.pieces("no links"))
        assertEquals(emptyList<TextPiece>(), TermLinks.pieces(""))
    }

    @Test
    fun plainDropsTheBrackets() {
        assertEquals("Use I²C on A4.", TermLinks.plain("Use [[I²C]] on A4."))
        assertEquals(listOf("GPIO", "strapping pins"), TermLinks.linkTexts(sample))
    }

    @Test
    fun aliasAndCaseFindTheTerm() {
        val gpio =
            GlossaryTerm("gpio", "GPIO", listOf("GPIO pins"), "A pin the program controls.", emptyList(), emptyList())
        val terms = listOf(gpio)
        assertSame(gpio, terms.termFor("gpio pins"))
        assertNull(terms.termFor("ADC"))
    }
}
