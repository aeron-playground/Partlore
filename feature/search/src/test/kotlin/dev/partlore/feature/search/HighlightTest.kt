package dev.partlore.feature.search

import org.junit.Assert.assertEquals
import org.junit.Test

class HighlightTest {
    @Test
    fun aWordIsFoundWhateverItsCase() {
        assertEquals(listOf(0..5), matchRanges("GPIO34", listOf("gpio34")))
    }

    @Test
    fun everyPlaceAWordAppearsIsPickedOut() {
        assertEquals(listOf(0..1, 4..5), matchRanges("ioX ioY", listOf("io")))
    }

    @Test
    fun rangesThatTouchOrOverlapBecomeOne() {
        assertEquals(listOf(0..5), matchRanges("abcdef", listOf("abcd", "cdef")))
        assertEquals(listOf(0..3), matchRanges("abcd", listOf("cd", "ab")))
    }

    @Test
    fun wordsThatAreNotThereChangeNothing() {
        assertEquals(emptyList<IntRange>(), matchRanges("GPIO34", listOf("uno")))
        assertEquals(emptyList<IntRange>(), matchRanges("GPIO34", emptyList()))
        assertEquals(emptyList<IntRange>(), matchRanges("", listOf("a")))
    }

    @Test
    fun aRepeatedLetterDoesNotLoopForever() {
        assertEquals(listOf(0..2), matchRanges("aaa", listOf("a")))
    }
}
