package com.selah.bible

import com.selah.bible.domain.util.SearchTextFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTextFormatterTest {

    @Test
    fun highlightsExactPhraseCaseInsensitive() {
        val ranges = SearchTextFormatter.findHighlightRanges(
            text = "Quiet light fills the room with calm light.",
            query = "calm LIGHT"
        )
        assertEquals(1, ranges.size)
        assertEquals(32, ranges[0].start)
        assertEquals(42, ranges[0].endExclusive)
    }

    @Test
    fun highlightsMultipleTermsWhenPhraseNotContiguous() {
        val ranges = SearchTextFormatter.findHighlightRanges(
            text = "Morning stillness brings gentle rest.",
            query = "stillness rest"
        )
        assertEquals(2, ranges.size)
    }

    @Test
    fun buildsSafeFtsQuery() {
        assertEquals("quiet* morning*", SearchTextFormatter.buildFtsQuery("quiet: (morning)-"))
        assertEquals("", SearchTextFormatter.buildFtsQuery("   "))
    }
}
