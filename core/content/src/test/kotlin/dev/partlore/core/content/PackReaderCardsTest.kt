package dev.partlore.core.content

import dev.partlore.core.model.VerificationLevel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PackReaderCardsTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun twoBoards() = buildPack(tmp) {
        write("categories.yaml", TREE)
        write("tags.yaml", TAGS)
        board("testmaker/zeta-board", "Zeta Board", "esp32-boards", tags = "[wifi]")
        board("testmaker/alpha-board", "Alpha Board", "arduino-boards", tags = "[usb-b, test-tag]")
    }

    @Test
    fun cardsKeepTheAskedOrder() {
        openPack(twoBoards()).use { reader ->
            val cards = reader.cards(listOf("testmaker/zeta-board", "testmaker/alpha-board"))
            assertEquals(listOf("Zeta Board", "Alpha Board"), cards.map { it.name })
        }
    }

    @Test
    fun unknownIdsAreSkipped() {
        openPack(twoBoards()).use { reader ->
            val cards = reader.cards(listOf("testmaker/alpha-board", "gone/part", "testmaker/zeta-board"))
            assertEquals(listOf("Alpha Board", "Zeta Board"), cards.map { it.name })
        }
    }

    @Test
    fun noIdsGiveNoCards() {
        openPack(twoBoards()).use { assertEquals(emptyList<Any>(), it.cards(emptyList())) }
    }

    @Test
    fun cardsCarryLevelAndTags() {
        openPack(twoBoards()).use { reader ->
            val alpha = reader.cards(listOf("testmaker/alpha-board")).single()
            assertEquals(VerificationLevel.Checked, alpha.level)
            assertEquals(listOf("Test tag", "USB-B"), alpha.tags.map { it.label })
        }
    }
}
