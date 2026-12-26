package dev.partlore.tools.content.rules

import dev.partlore.tools.content.ship.Mode
import dev.partlore.tools.content.testing.ContentFixture
import dev.partlore.tools.content.testing.ContentFixture.Companion.BOARD_DIR
import dev.partlore.tools.content.testing.ContentFixture.Companion.GLOSSARY_SOURCES
import dev.partlore.tools.content.testing.ContentFixture.Companion.GLOSSARY_TERMS
import dev.partlore.tools.content.testing.assertNoProblems
import dev.partlore.tools.content.testing.assertProblem
import dev.partlore.tools.content.testing.problems
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GlossaryRulesTest {
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var fixture: ContentFixture
    private val gotchas = "$BOARD_DIR/gotchas.yaml"
    private val body = "Pulling it low at reset starts the bootloader."

    @Before
    fun setUp() {
        fixture = ContentFixture(tmp.newFolder("content")).apply {
            addBoard()
            addGlossary()
        }
    }

    private fun body(text: String) = fixture.edit(gotchas) { it.replace(body, text) }

    private fun gotchaLine() = fixture.lineOf(gotchas, "- id: boot-pin")

    private fun terms(change: (String) -> String) = fixture.edit(GLOSSARY_TERMS, change)

    @Test
    fun aGoodGlossaryHasNoProblems() {
        body("Pulling [[GPIO pins]] low at reset starts the bootloader.")
        assertNoProblems(fixture.problems())
    }

    @Test
    fun linksMatchAliasesIgnoringCase() {
        body("Pulling [[gpio]] low at reset starts the bootloader.")
        assertNoProblems(fixture.problems())
    }

    @Test
    fun aLinkToAnUnknownWordIsAProblem() {
        body("Pulling [[strapping pin]] low starts the bootloader.")
        assertProblem(
            fixture.problems(),
            gotchas,
            gotchaLine(),
            "gotcha boot-pin: [[strapping pin]] is not a term or alias in glossary/terms.yaml",
        )
    }

    @Test
    fun aLinkInATitleIsAProblem() {
        fixture.edit(gotchas) {
            it.replace("title: GPIO0 must be high at reset", "title: \"[[GPIO]]0 must be high at reset\"")
        }
        assertProblem(fixture.problems(), gotchas, gotchaLine(), "gotcha boot-pin: links go in the body, not the title")
    }

    @Test
    fun aLinkInPartTextIsAProblem() {
        val part = "$BOARD_DIR/part.yaml"
        fixture.edit(part) {
            it.replace("exists only in tests", "exists only in [[ADC]] tests")
                .replace("select: \"ADDR to GND\"", "select: \"[[ADC]] to GND\"")
                .replace("max: 3.9,", "max: 3.9, condition: \"[[ADC]] on\",")
                .replace("  level: checked", "  level: checked\n  note: See [[ADC]]")
        }
        val problems = fixture.problems()
        listOf("summary:", "address:", "max: 3.9", "level:").forEach {
            assertProblem(problems, part, fixture.lineOf(part, it), ONLY_IN_BODIES)
        }
    }

    @Test
    fun aLinkInAPinNoteIsAProblem() {
        val pins = "$BOARD_DIR/pins.yaml"
        fixture.edit(pins) { it.replace("    safe: caution", "    safe: caution\n    note: Shared with [[ADC]]") }
        assertProblem(fixture.problems(), pins, fixture.lineOf(pins, "- id: gpio0"), ONLY_IN_BODIES)
    }

    @Test
    fun aLinkInATermNameIsAProblem() {
        terms { it.replace("aliases: [GPIO pins]", "aliases: [\"[[GPIO pins]]\"]") }
        assertProblem(fixture.problems(), GLOSSARY_TERMS, fixture.lineOf(GLOSSARY_TERMS, "- id: gpio"), ONLY_IN_BODIES)
    }

    @Test
    fun unclosedBracketsAreAProblem() {
        body("Pulling [[GPIO low at reset starts the bootloader.")
        assertProblem(fixture.problems(), gotchas, gotchaLine(), "gotcha boot-pin: a \"[[\" or \"]]\" without its pair")
    }

    @Test
    fun aLinkMustBeAWholeWord() {
        val whole = "gotcha boot-pin: a link must be a whole word, or search can't find it"
        listOf("The USB-to-[[ADC]] chip pulls it low.", "Two [[ADC]]s pull it low.").forEach { text ->
            fixture.addBoard()
            body(text)
            assertProblem(fixture.problems(), gotchas, gotchaLine(), whole)
        }
        fixture.addBoard()
        body("The ([[ADC]]) and [[GPIO]], then [[ADC]].")
        assertNoProblems(fixture.problems())
    }

    @Test
    fun twoTermsCannotShareAWord() {
        terms { it.replace("    term: ADC\n", "    term: ADC\n    aliases: [gpio pins]\n") }
        assertProblem(
            fixture.problems(),
            GLOSSARY_TERMS,
            fixture.lineOf(GLOSSARY_TERMS, "- id: adc"),
            "\"gpio pins\" names both gpio and adc",
        )
    }

    @Test
    fun aDuplicateTermIdIsAProblem() {
        terms { it.replace("- id: adc", "- id: gpio") }
        assertProblem(
            fixture.problems(),
            GLOSSARY_TERMS,
            fixture.lineOf(GLOSSARY_TERMS, "term: ADC") - 1,
            "term \"gpio\" is listed twice",
        )
    }

    @Test
    fun aDefinitionCannotHoldLinks() {
        terms { it.replace("turns a voltage", "turns a [[GPIO]] voltage") }
        assertProblem(
            fixture.problems(),
            GLOSSARY_TERMS,
            fixture.lineOf(GLOSSARY_TERMS, "- id: adc"),
            "term adc: definitions can't hold [[links]] yet",
        )
    }

    @Test
    fun aCiteNeedsAKnownSourceAndTheRightPlace() {
        terms { it.replace("{ source: s1, section: Analog }", "{ source: s9, section: Analog }") }
        terms { it.replace("{ source: s1, section: Pins }", "{ source: s1 }") }
        val problems = fixture.problems()
        assertProblem(
            problems,
            GLOSSARY_TERMS,
            fixture.lineOf(GLOSSARY_TERMS, "source: s9"),
            "source \"s9\" is not in glossary/sources.yaml",
        )
        assertProblem(problems, GLOSSARY_TERMS, fixture.lineOf(GLOSSARY_TERMS, "{ source: s1 }"), "cite a section")
    }

    @Test
    fun anImportedGlossaryIsRefused() {
        terms { it.replace("level: checked", "level: imported") }
        assertProblem(
            fixture.problems(),
            GLOSSARY_TERMS,
            fixture.lineOf(GLOSSARY_TERMS, "level:"),
            "the glossary is written by people, so terms.yaml can't be imported",
        )
    }

    @Test
    fun releaseNeedsACheckedGlossaryForLinkedGotchas() {
        body("Pulling [[GPIO]] low at reset starts the bootloader.")
        terms { it.replace("level: checked", "level: draft") }
        assertProblem(
            fixture.problems(Mode.RELEASE),
            gotchas,
            fixture.lineOf(gotchas, "level:"),
            NOT_CHECKED,
        )
        assertNoProblems(fixture.problems(Mode.PREVIEW))
    }

    @Test
    fun releaseRefusesADisputedGlossaryForLinkedGotchas() {
        body("Pulling [[GPIO]] low at reset starts the bootloader.")
        terms { it.replace("level: checked", "level: disputed\n  note: Two guides disagree.") }
        assertProblem(fixture.problems(Mode.RELEASE), gotchas, fixture.lineOf(gotchas, "level:"), NOT_CHECKED)
        assertNoProblems(fixture.problems(Mode.PREVIEW))
    }

    @Test
    fun linksWithoutAGlossaryAreAProblem() {
        fixture.delete(GLOSSARY_TERMS)
        fixture.delete(GLOSSARY_SOURCES)
        fixture.delete("glossary")
        body("Pulling [[GPIO]] low at reset starts the bootloader.")
        assertProblem(
            fixture.problems(),
            gotchas,
            gotchaLine(),
            "gotcha boot-pin: [[GPIO]] is not a term or alias in glossary/terms.yaml",
        )
    }

    @Test
    fun aGlossarySourceNeedsAnAllowedLicence() {
        fixture.edit(GLOSSARY_SOURCES) { it.replace("license: link-only", "license: CC-BY-NC-4.0") }
        assertProblem(
            fixture.problems(),
            GLOSSARY_SOURCES,
            fixture.lineOf(GLOSSARY_SOURCES, "- id: s1"),
            "doesn't allow commercial use",
        )
    }

    @Test
    fun anUnexpectedGlossaryFileIsAProblem() {
        fixture.write("glossary/notes.txt", "draft ideas\n")
        assertProblem(
            fixture.problems(),
            "glossary/notes.txt",
            1,
            "unexpected file: glossary/ holds terms.yaml and sources.yaml",
        )
    }

    private companion object {
        const val ONLY_IN_BODIES = "[[links]] only work in a gotcha's body"
        const val NOT_CHECKED = "gotchas link to the glossary, but glossary/terms.yaml isn't checked"
    }
}
