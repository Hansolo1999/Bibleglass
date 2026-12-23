package com.selah.bible

import com.selah.bible.domain.util.DailyVerseSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyVerseSelectorTest {

    @Test
    fun returnsNullWhenTranslationIsEmpty() {
        assertNull(DailyVerseSelector.selectOffset(0, 1L, LocalDate.of(2026, 12, 23)))
    }

    @Test
    fun returnsDeterministicIndexWithinBounds() {
        val date = LocalDate.of(2026, 12, 23)
        val first = DailyVerseSelector.selectOffset(31102, 7L, date)
        val second = DailyVerseSelector.selectOffset(31102, 7L, date)
        assertNotNull(first)
        assertEquals(first, second)
        assertTrue(first!! in 0 until 31102)
    }
}
