package dev.partlore.feature.picker

import dev.partlore.core.model.FiveVoltTolerance
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Test

class RankBoardsTest {
    private val dev = PickerBoard(SampleContent.devCard, SampleContent.devBoard.glance, 0)
    private val classic = PickerBoard(SampleContent.classicCard, SampleContent.classicBoard.glance, 0)

    private fun rank(answers: PickerAnswers, vararg boards: PickerBoard = arrayOf(classic, dev)) =
        rankBoards(boards.toList(), answers)

    private fun List<BoardMatch>.ids() = map { it.board.card.id }

    private fun List<BoardMatch>.of(board: PickerBoard) = single { it.board.card.id == board.card.id }

    @Test
    fun wifiPutsTheWifiBoardFirst() {
        val matches = rank(PickerAnswers(wireless = Wireless.WiFi))
        assertEquals(listOf(dev.card.id, classic.card.id), matches.ids())
        assertEquals(listOf(HasWifi("802.11 b/g/n")), matches.of(dev).fits)
        assertEquals(listOf(NoWifi), matches.of(classic).watchOuts)
        assertEquals(1, matches.of(classic).misses)
    }

    @Test
    fun aWifiTagCountsWithoutTheSpec() {
        val tagOnly = dev.copy(glance = dev.glance.copy(wifi = null))
        assertEquals(listOf(HasWifi(null)), rank(PickerAnswers(wireless = Wireless.WiFi), tagOnly).single().fits)
    }

    @Test
    fun fiveVoltFlagsThreeVoltBoards() {
        val matches = rank(PickerAnswers(logic = LogicNeed.FiveVolt))
        assertEquals(listOf(classic.card.id, dev.card.id), matches.ids())
        assertEquals(listOf(LogicLevel(5.0)), matches.of(classic).fits)
        assertEquals(listOf(LogicMismatch(3.3, 5.0), NotTolerant(FiveVoltTolerance.None)), matches.of(dev).watchOuts)
    }

    @Test
    fun aLogicTagStandsInForAMissingLevel() {
        val noLevel = classic.copy(glance = classic.glance.copy(logicLevelV = null))
        assertEquals(listOf(LogicLevel(5.0)), rank(PickerAnswers(logic = LogicNeed.FiveVolt), noLevel).single().fits)
    }

    @Test
    fun noLevelAndNoTagIsNotListed() {
        val bare =
            dev.copy(
                card = dev.card.copy(tags = dev.card.tags.filterNot { it.id.endsWith("-logic") }),
                glance = dev.glance.copy(logicLevelV = null),
            )
        val match = rank(PickerAnswers(logic = LogicNeed.ThreeVolt), bare).single()
        assertEquals(listOf(LogicNotListed), match.watchOuts)
        assertEquals(0, match.misses)
        assertEquals(1, match.unknowns)
    }

    @Test
    fun onlyThreeVoltBoardsFitThreeVoltParts() {
        val lowVolt = dev.copy(glance = dev.glance.copy(logicLevelV = 1.8))
        val matches = rank(PickerAnswers(logic = LogicNeed.ThreeVolt), lowVolt, classic)
        assertEquals(listOf(LogicMismatch(1.8, 3.3)), matches.of(lowVolt).watchOuts)
        assertEquals(listOf(LogicMismatch(5.0, 3.3)), matches.of(classic).watchOuts)
    }

    @Test
    fun bothRadiosAreChecked() {
        val matches = rank(PickerAnswers(wireless = Wireless.Both))
        assertEquals(listOf(HasWifi("802.11 b/g/n"), HasBluetooth("5.0")), matches.of(dev).fits)
        assertEquals(listOf(NoWifi, NoBluetooth), matches.of(classic).watchOuts)
        assertEquals(2, matches.of(classic).misses)
    }

    @Test
    fun tooFewPinsIsAMiss() {
        assertEquals(
            listOf(listOf(FewGpio(26)), listOf(FewGpio(26))),
            rank(PickerAnswers(gpio = 30)).map {
                it.watchOuts
            },
        )
        assertEquals(listOf(listOf(GpioPins(26)), listOf(GpioPins(26))), rank(PickerAnswers(gpio = 20)).map { it.fits })
    }

    @Test
    fun anUnknownCountRanksAboveAMiss() {
        val unknown = dev.copy(glance = dev.glance.copy(gpioCount = null))
        val few = classic.copy(glance = classic.glance.copy(gpioCount = 5))
        val matches = rank(PickerAnswers(gpio = 10), few, unknown)
        assertEquals(listOf(unknown.card.id, few.card.id), matches.ids())
        assertEquals(listOf(GpioNotListed), matches.of(unknown).watchOuts)
    }

    @Test
    fun fewAnalogInputsIsAMiss() {
        val one = classic.copy(glance = classic.glance.copy(adcChannels = 1))
        val matches = rank(PickerAnswers(analog = 4), one, dev)
        assertEquals(listOf(FewAnalog(1)), matches.of(one).watchOuts)
        assertEquals(listOf(AnalogInputs(16)), matches.of(dev).fits)
    }

    @Test
    fun neutralAnswersAddNoReasons() {
        rank(PickerAnswers()).forEach {
            assertEquals(emptyList<Reason>(), it.fits)
            assertEquals(emptyList<Reason>(), it.watchOuts)
        }
    }

    @Test
    fun dangerNotesAreAlwaysLast() {
        val risky = dev.copy(dangerCount = 2)
        val match = rank(PickerAnswers(wireless = Wireless.Bluetooth, logic = LogicNeed.ThreeVolt), risky).single()
        assertEquals(listOf(DangerNotes(2)), match.watchOuts)
        assertEquals(listOf(HasBluetooth("5.0"), LogicLevel(3.3)), match.fits)
    }

    @Test
    fun tiesFollowTheName() {
        assertEquals(listOf(classic.card.id, dev.card.id), rank(PickerAnswers(), dev, classic).ids())
    }
}
