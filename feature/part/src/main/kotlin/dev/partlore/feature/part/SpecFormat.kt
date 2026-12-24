package dev.partlore.feature.part

import java.util.Locale

/** I²C addresses are written in hex: 60 → "0x3C". */
internal fun hexAddress(address: Int): String = String.format(Locale.ROOT, "0x%02X", address)
