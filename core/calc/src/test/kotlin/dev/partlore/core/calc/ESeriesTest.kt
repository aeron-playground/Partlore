package dev.partlore.core.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class ESeriesTest {
    @Test
    fun e12AtLeastRoundsUp() {
        assertEquals(330.0, ESeries.E12.atLeast(300.0), 0.0)
        assertEquals(1000.0, ESeries.E12.atLeast(914.2857), 0.0)
    }

    // 5 V − 2.8 V is 2.2000000000000002 in a double, so 220 Ω must not become 270.
    @Test
    fun e12AtLeastKeepsAValueAlreadyOnTheSeries() {
        assertEquals(220.0, ESeries.E12.atLeast((5.0 - 2.8) / 0.010), 0.0)
    }

    @Test
    fun theSeriesStartsAtOneOhm() {
        assertEquals(1.0, ESeries.E12.atLeast(0.5), 0.0)
    }

    @Test
    fun e24ValuesInRange() {
        val values = ESeries.E24.values(1.0, 910_000.0)
        assertEquals(144, values.size)
        assertEquals(1.0, values.first(), 0.0)
        assertEquals(910_000.0, values.last(), 0.0)
        assertEquals(9_100.0, values.first { it > 8_500.0 }, 0.0)
    }
}
