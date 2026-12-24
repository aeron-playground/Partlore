package dev.partlore.feature.picker

import dev.partlore.core.model.FiveVoltTolerance
import dev.partlore.core.model.Glance
import dev.partlore.core.model.PartCard

private const val FIVE_VOLTS = 5.0
private const val THREE_VOLTS = 3.3
private const val WIFI_TAG = "wifi"
private const val BLUETOOTH_TAG = "bluetooth"
private const val FIVE_VOLT_TAG = "5v-logic"
private const val THREE_VOLT_TAG = "3v3-logic"

/** A board as the picker sees it: its card (for the tags), its at-a-glance facts and its danger notes. */
data class PickerBoard(val card: PartCard, val glance: Glance, val dangerCount: Int)

/** Why a board fits an answer, or what to watch out for. The page turns each one into a line. */
sealed interface Reason

data class HasWifi(val detail: String?) : Reason

data class HasBluetooth(val detail: String?) : Reason

data class LogicLevel(val volts: Double) : Reason

data class GpioPins(val count: Int) : Reason

data class AnalogInputs(val count: Int) : Reason

data object NoWifi : Reason

data object NoBluetooth : Reason

data class LogicMismatch(val volts: Double, val wanted: Double) : Reason

data class NotTolerant(val tolerance: FiveVoltTolerance) : Reason

data object LogicNotListed : Reason

data class FewGpio(val count: Int) : Reason

data object GpioNotListed : Reason

data class FewAnalog(val count: Int) : Reason

data object AnalogNotListed : Reason

data class DangerNotes(val count: Int) : Reason

data class BoardMatch(
    val board: PickerBoard,
    val fits: List<Reason>,
    val watchOuts: List<Reason>,
    val misses: Int,
    val unknowns: Int,
)

/** Every board, best fit first: fewest misses, then fewest "not listed", then by name. */
internal fun rankBoards(boards: List<PickerBoard>, answers: PickerAnswers): List<BoardMatch> =
    boards.map { match(it, answers) }
        .sortedWith(compareBy({ it.misses }, { it.unknowns }, { it.board.card.name.lowercase() }))

private fun match(board: PickerBoard, answers: PickerAnswers): BoardMatch {
    val glance = board.glance
    val reasons =
        wireless(board, answers.wireless) +
            logic(board, answers.logic) +
            count(glance.gpioCount, answers.gpio, ::GpioPins, ::FewGpio, GpioNotListed) +
            count(glance.adcChannels, answers.analog, ::AnalogInputs, ::FewAnalog, AnalogNotListed) +
            listOfNotNull(DangerNotes(board.dangerCount).takeIf { board.dangerCount > 0 })
    val (fits, watchOuts) = reasons.partition { it.isFit }
    return BoardMatch(board, fits, watchOuts, watchOuts.count { it.isMiss }, watchOuts.count { it.isUnknown })
}

// A radio counts if its spec row or the part's tag says so: some boards only have the tag.
private fun wireless(board: PickerBoard, need: Wireless): List<Reason> {
    val tags = board.card.tags.map { it.id }
    val wifi = if (board.glance.wifi != null || WIFI_TAG in tags) HasWifi(board.glance.wifi) else NoWifi
    val bluetooth =
        if (board.glance.bluetooth != null ||
            BLUETOOTH_TAG in tags
        ) {
            HasBluetooth(board.glance.bluetooth)
        } else {
            NoBluetooth
        }
    return when (need) {
        Wireless.None -> emptyList()
        Wireless.WiFi -> listOf(wifi)
        Wireless.Bluetooth -> listOf(bluetooth)
        Wireless.Both -> listOf(wifi, bluetooth)
    }
}

private fun logic(board: PickerBoard, need: LogicNeed): List<Reason> {
    val volts = logicVolts(board)
    return when {
        need == LogicNeed.NotSure -> emptyList()

        volts == null -> listOf(LogicNotListed)

        need == LogicNeed.FiveVolt && volts >= FIVE_VOLTS -> listOf(LogicLevel(volts))

        need == LogicNeed.FiveVolt -> listOfNotNull(LogicMismatch(volts, FIVE_VOLTS), notTolerant(board))

        // Lower is not safer: 3.3 V signals can damage a 1.8 V board.
        volts == THREE_VOLTS -> listOf(LogicLevel(volts))

        else -> listOf(LogicMismatch(volts, THREE_VOLTS))
    }
}

// The spec value wins; the logic tag stands in when a part has no io.logic_level row.
private fun logicVolts(board: PickerBoard): Double? {
    val tags = board.card.tags.map { it.id }
    return board.glance.logicLevelV ?: when {
        FIVE_VOLT_TAG in tags -> FIVE_VOLTS
        THREE_VOLT_TAG in tags -> THREE_VOLTS
        else -> null
    }
}

private fun notTolerant(board: PickerBoard): Reason? =
    board.glance.fiveVoltTolerant?.takeIf { it != FiveVoltTolerance.All }?.let(::NotTolerant)

// A need of 0 means the user didn't ask. An unknown count is "not listed", never 0.
private fun count(have: Int?, need: Int, fit: (Int) -> Reason, few: (Int) -> Reason, unknown: Reason): List<Reason> =
    when {
        need == 0 -> emptyList()
        have == null -> listOf(unknown)
        have >= need -> listOf(fit(have))
        else -> listOf(few(have))
    }

private val Reason.isFit: Boolean
    get() = this is HasWifi || this is HasBluetooth || this is LogicLevel || this is GpioPins || this is AnalogInputs

private val Reason.isMiss: Boolean
    get() = this is NoWifi || this is NoBluetooth || this is LogicMismatch || this is FewGpio || this is FewAnalog

private val Reason.isUnknown: Boolean
    get() = this == LogicNotListed || this == GpioNotListed || this == AnalogNotListed
