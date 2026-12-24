package dev.partlore.core.content

import dev.partlore.core.model.Cite
import dev.partlore.core.model.ContentResult
import dev.partlore.tools.content.testing.ContentFixture
import dev.partlore.tools.content.testing.ContentFixture.Companion.BOARD
import dev.partlore.tools.content.testing.ContentFixture.Companion.BOARD_DIR
import dev.partlore.tools.content.testing.ContentFixture.Companion.GLOSSARY_SOURCES
import dev.partlore.tools.content.testing.ContentFixture.Companion.GLOSSARY_TERMS
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GlossaryQueriesTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun glossary(setup: ContentFixture.() -> Unit) = openPack(buildPack(tmp, setup = setup)).use {
        it.glossary()
    }

    private fun ContentFixture.withGlossary() {
        addBoard()
        addGlossary()
    }

    @Test
    fun theGlossaryListsTermsAToZ() {
        val terms =
            glossary {
                withGlossary()
                edit(GLOSSARY_TERMS) { it.replace("term: GPIO", "term: gpio") + VIN }
            }
        assertEquals(listOf("ADC", "gpio", "VIN"), terms.map { it.name })
    }

    @Test
    fun aTermCarriesItsAliasesCitesAndOnlyItsSources() {
        val terms =
            glossary {
                withGlossary()
                edit(GLOSSARY_SOURCES) { it + SECOND_SOURCE }
                edit(GLOSSARY_TERMS) {
                    it.replace("{ source: s1, section: Analog }", "{ source: s2, section: Analog }")
                        .replace("against: [s1]", "against: [s1, s2]")
                }
            }
        val gpio = terms.single { it.id == "gpio" }
        assertEquals(listOf("GPIO pins"), gpio.aliases)
        assertEquals("A pin the program can read or drive.", gpio.definition)
        assertEquals(listOf(Cite("s1", null, "Pins", null)), gpio.cites)
        assertEquals(listOf("s1"), gpio.sources.map { it.id })
        assertEquals(listOf("s2"), terms.single { it.id == "adc" }.sources.map { it.id })
    }

    @Test
    fun aPartPageCarriesTheTermsItsGotchasLinkTo() {
        val pack =
            buildPack(tmp) {
                withGlossary()
                edit("$BOARD_DIR/gotchas.yaml") { it.replace("Pulling it low", "Pulling [[GPIO pins]] low") }
            }
        val page = openPack(pack).use { checkNotNull(it.part(BOARD)) }
        assertEquals(listOf("gpio"), page.terms.map { it.id })
    }

    @Test
    fun aPackWithoutTermsGivesAnEmptyGlossary() {
        assertEquals(emptyList<Any>(), glossary { addBoard() })
    }

    @Test
    fun theRepositoryGivesTheGlossary() = runTest {
        val pack = buildPack(tmp) { withGlossary() }
        val repo =
            PackContentRepository({
                InstallResult.Ready(pack, replaced = false)
            }, StandardTestDispatcher(testScheduler))
        val result = repo.glossary()
        assertEquals(listOf("adc", "gpio"), (result as ContentResult.Ok).value.map { it.id })
    }

    private companion object {
        val VIN =
            """
            |  - id: vin
            |    term: VIN
            |    definition: The pin that takes the board's input supply.
            |    cites:
            |      - { source: s1, section: Power }
            |
            """.trimMargin()

        val SECOND_SOURCE =
            """
            |  - id: s2
            |    type: web-doc
            |    title: Second Test Guide
            |    publisher: TestMaker
            |    url: https://example.com/second
            |    retrieved: 2026-01-01
            |    license: link-only
            |
            """.trimMargin()
    }
}
