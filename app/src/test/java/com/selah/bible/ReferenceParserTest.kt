package com.selah.bible

import com.selah.bible.domain.model.Book
import com.selah.bible.domain.model.Testament
import com.selah.bible.domain.util.ReferenceParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ReferenceParserTest {

    private val sampleBooks = listOf(
        Book(1, 1, 1, "Genesis", "Gen", Testament.OLD, 50),
        Book(2, 1, 19, "Psalms", "Ps", Testament.OLD, 150),
        Book(3, 1, 43, "John", "Jn", Testament.NEW, 21),
        Book(4, 1, 46, "1 Corinthians", "1Cor", Testament.NEW, 16)
    )

    @Test
    fun parsesBookChapterVerse() {
        val parsed = ReferenceParser.parse("John 3:16")
        assertNotNull(parsed)
        assertEquals("john", parsed!!.canonicalBookName)
        assertEquals(3, parsed.chapter)
        assertEquals(16, parsed.verseStart)
        assertNull(parsed.verseEnd)
        assertEquals("John", ReferenceParser.matchBook(parsed, sampleBooks)?.name)
    }

    @Test
    fun parsesAbbreviatedRange() {
        val parsed = ReferenceParser.parse("1Cor 13:4-7")
        assertNotNull(parsed)
        assertEquals("1 corinthians", parsed!!.canonicalBookName)
        assertEquals(13, parsed.chapter)
        assertEquals(4, parsed.verseStart)
        assertEquals(7, parsed.verseEnd)
        assertEquals("1 Corinthians", ReferenceParser.matchBook(parsed, sampleBooks)?.name)
    }

    @Test
    fun parsesChapterOnlyReference() {
        val parsed = ReferenceParser.parse("Ps 23")
        assertNotNull(parsed)
        assertEquals("psalms", parsed!!.canonicalBookName)
        assertEquals(23, parsed.chapter)
        assertNull(parsed.verseStart)
        assertEquals("Psalms", ReferenceParser.matchBook(parsed, sampleBooks)?.name)
    }

    @Test
    fun returnsNullForRegularSearchPhrase() {
        assertNull(ReferenceParser.parse("peace and stillness"))
        assertNull(ReferenceParser.parse("quiet"))
        assertNull(ReferenceParser.parse(""))
    }
}
