package dev.partlore.feature.part

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.Severity
import dev.partlore.core.model.VerificationLevel
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShareTextTest {
    private val resources = ApplicationProvider.getApplicationContext<Context>().resources
    private val part = SampleContent.devBoard.withLevel(VerificationLevel.Checked)

    private fun PartPage.withLevel(level: VerificationLevel) = copy(
        partStatus = partStatus.copy(level = level),
        pinsStatus = pinsStatus?.copy(level = level),
        gotchasStatus = gotchasStatus?.copy(level = level),
    )

    @Test
    fun theWholeTextInOrder() = assertEquals(
        """
        Example DevBoard V1
        Example Labs · Board

        DANGER: Power the board from one source only
        USB, the 5V pin or the 3V3 pin: never two at once.

        Cautions
        - Keep IO0 high at reset

        Key specs
        Input voltage: 5 V (USB or the 5V pin)

        Absolute maximum
        Supply voltage: -0.3 – 3.6 V
        Going past these values can damage the part.

        Status: Checked
        Details and sources: https://github.com/aeron-playground/Partlore/tree/main/content/parts/${part.id}
        From Partlore, CC BY-SA 4.0
        """.trimIndent(),
        shareText(resources, part.copy(specs = part.specs.take(1))),
    )

    @Test
    fun emptySectionsAreLeftOut() {
        val text =
            shareText(resources, part.copy(specs = emptyList(), absoluteMax = emptyList(), gotchas = emptyList()))
        listOf("Key specs", "Absolute maximum", "DANGER", "Cautions", "\n\n\n").forEach { assertFalse(it, it in text) }
        assertEquals(2, text.split("\n\n").size) // Only the name and the status blocks are left.
    }

    @Test
    fun everyDangerIsInTheText() {
        val text = shareText(resources, part.copy(gotchas = part.gotchas.map { it.copy(severity = Severity.Danger) }))
        part.gotchas.forEach { assertTrue(it.title, "DANGER: ${it.title}" in text) }
    }

    @Test
    fun linkMarksAreRemoved() {
        val danger = part.gotchas.first().copy(body = "Keep [[GPIO]] low")
        assertTrue("\nKeep GPIO low\n" in shareText(resources, part.copy(gotchas = listOf(danger))))
    }

    @Test
    fun anUncheckedPartSaysSo() {
        val text =
            shareText(resources, part.copy(partStatus = part.partStatus.copy(level = VerificationLevel.Disputed)))
        assertTrue(
            "Status: Sources disagree\nThe sources disagree. Check the datasheet before you rely on this.\n" in text,
        )
    }
}
