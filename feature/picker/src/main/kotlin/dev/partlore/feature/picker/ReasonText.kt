package dev.partlore.feature.picker

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.partlore.core.model.FiveVoltTolerance
import dev.partlore.core.model.plainNumber

/** The line a reason shows on a result card, like "26 GPIO pins" or "No Wi-Fi listed". */
@Composable
internal fun reasonText(reason: Reason): String = when (reason) {
    is HasWifi -> radioText(reason.detail, R.string.picker_wifi, R.string.picker_wifi_detail)

    is HasBluetooth -> radioText(reason.detail, R.string.picker_bluetooth, R.string.picker_bluetooth_detail)

    is LogicLevel -> stringResource(R.string.picker_logic_level, plainNumber(reason.volts))

    is LogicMismatch -> stringResource(
        R.string.picker_logic_mismatch,
        plainNumber(reason.volts),
        plainNumber(reason.wanted),
    )

    is NotTolerant -> stringResource(toleranceText(reason.tolerance))

    is GpioPins -> count(R.plurals.picker_gpio_pins, reason.count)

    is AnalogInputs -> count(R.plurals.picker_analog_inputs, reason.count)

    is FewGpio -> count(R.plurals.picker_few_gpio, reason.count)

    is FewAnalog -> count(R.plurals.picker_few_analog, reason.count)

    is DangerNotes -> count(R.plurals.picker_danger_notes, reason.count)

    NoWifi, NoBluetooth, LogicNotListed, GpioNotListed, AnalogNotListed -> stringResource(FIXED_TEXT.getValue(reason))
}

// Reasons with no value in them. One shared branch keeps reasonText under detekt's complexity limit.
private val FIXED_TEXT =
    mapOf(
        NoWifi to R.string.picker_no_wifi,
        NoBluetooth to R.string.picker_no_bluetooth,
        LogicNotListed to R.string.picker_logic_not_listed,
        GpioNotListed to R.string.picker_gpio_not_listed,
        AnalogNotListed to R.string.picker_analog_not_listed,
    )

// Content often names the radio already, like "Bluetooth LE (Bluetooth 5.0)": then the detail stands alone.
@Composable
private fun radioText(detail: String?, @StringRes name: Int, @StringRes withDetail: Int): String {
    val label = stringResource(name)
    return when {
        detail == null -> label
        detail.contains(label, ignoreCase = true) -> detail
        else -> stringResource(withDetail, detail)
    }
}

// NotTolerant only ever holds Some or None: All is tolerant, so it is never a watch-out.
@StringRes
private fun toleranceText(tolerance: FiveVoltTolerance): Int =
    if (tolerance == FiveVoltTolerance.Some) R.string.picker_some_tolerant else R.string.picker_not_tolerant

@Composable
private fun count(@PluralsRes id: Int, count: Int): String = pluralStringResource(id, count, count)
