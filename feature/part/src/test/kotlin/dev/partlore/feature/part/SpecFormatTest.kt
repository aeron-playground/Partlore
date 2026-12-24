package dev.partlore.feature.part

import org.junit.Assert.assertEquals
import org.junit.Test

class SpecFormatTest {
    @Test fun i2cAddressesAreHex() = assertEquals("0x3C", hexAddress(0x3C))
}
