package com.selah.bible

import com.selah.bible.data.importer.TranslationFileParser
import com.selah.bible.data.importer.TranslationFormatException
import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationFileParserTest {

    @Test
    fun parsesValidJsonTranslationWithPlaceholderText() {
        val json = """
            {
              "code": "sample",
              "name": "Sample Translation",
              "language": "en",
              "books": [
                {
                  "number": 1,
                  "name": "Book One",
                  "shortName": "B1",
                  "testament": "OT",
                  "chapters": [
                    {
                      "number": 1,
                      "verses": [
                        { "number": 1, "text": "Placeholder line alpha.", "heading": "Opening" },
                        { "number": 2, "text": "Placeholder line beta." }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val parsed = TranslationFileParser.parse("sample.json", json)
        assertEquals("SAMPLE", parsed.code)
        assertEquals("Sample Translation", parsed.name)
        assertEquals(1, parsed.books.size)
        assertEquals(2, parsed.books.first().verses.size)
        assertEquals("Opening", parsed.books.first().verses.first().heading)
    }

    @Test
    fun parsesPipeDelimitedTranslationWithPlaceholderText() {
        val raw = """
            # comment line
            1|Book One|B1|OT|1|1|Placeholder text one|Section Header
            1|Book One|B1|OT|1|2|Placeholder text two
            40|Book Two|B2|NT|1|1|Placeholder text three
        """.trimIndent()

        val parsed = TranslationFileParser.parse("demo_text.txt", raw)
        assertEquals("DEMO_TEXT", parsed.code)
        assertEquals(2, parsed.books.size)
        assertEquals("OT", parsed.books[0].testament)
        assertEquals("NT", parsed.books[1].testament)
        assertEquals(2, parsed.books[0].verses.size)
        assertEquals("Section Header", parsed.books[0].verses[0].heading)
    }

    @Test(expected = TranslationFormatException::class)
    fun rejectsEmptyFile() {
        TranslationFileParser.parse("empty.json", "   ")
    }

    @Test(expected = TranslationFormatException::class)
    fun rejectsUnsupportedExtension() {
        TranslationFileParser.parse("notes.pdf", "not a bible")
    }
}
