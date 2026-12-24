package dev.partlore.feature.picker

/** How many questions the picker asks. Step QUESTION_COUNT is the results page. */
const val QUESTION_COUNT = 4

enum class Wireless { None, WiFi, Bluetooth, Both }

enum class LogicNeed { NotSure, FiveVolt, ThreeVolt }

/** What the user answered. Every default is the neutral answer, so it adds no reasons. */
data class PickerAnswers(
    val wireless: Wireless = Wireless.None,
    val logic: LogicNeed = LogicNeed.NotSure,
    val gpio: Int = 0,
    val analog: Int = 0,
) {
    companion object {
        /** GPIO needs in option order: 0 is "not sure", 31 is "more than 30". */
        val GPIO_NEEDS = listOf(0, 10, 20, 30, 31)

        /** Analog input needs in option order: 0 is "none", 9 is "more than 8". */
        val ANALOG_NEEDS = listOf(0, 1, 4, 8, 9)
    }
}
