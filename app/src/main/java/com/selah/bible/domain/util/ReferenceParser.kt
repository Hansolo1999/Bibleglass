package com.selah.bible.domain.util

import com.selah.bible.domain.model.Book
import com.selah.bible.domain.model.ParsedReference

/**
 * Parses offline Bible references such as:
 * - "John 3:16"
 * - "Jn 3:16-18"
 * - "1 Corinthians 13:4"
 * - "1Cor 13"
 * - "Psalm 23"
 * - "Ps 23:1–6"
 *
 * Uses only canonical book metadata/abbreviations — never scripture text.
 */
object ReferenceParser {

    private val referenceRegex = Regex(
        pattern = """^\s*((?:[1-3]\s*)?[A-Za-z][A-Za-z.\s]{0,30}?)\s+(\d{1,3})(?:\s*[:.\s]\s*(\d{1,3})(?:\s*[-–—]\s*(\d{1,3}))?)?\s*$"""
    )

    private val aliasMap: Map<String, String> = mapOf(
        "gen" to "genesis", "ge" to "genesis", "gn" to "genesis",
        "exod" to "exodus", "exo" to "exodus", "ex" to "exodus",
        "lev" to "leviticus", "le" to "leviticus", "lv" to "leviticus",
        "num" to "numbers", "nu" to "numbers", "nm" to "numbers",
        "deut" to "deuteronomy", "deu" to "deuteronomy", "dt" to "deuteronomy",
        "josh" to "joshua", "jos" to "joshua",
        "judg" to "judges", "jdg" to "judges", "jg" to "judges",
        "ruth" to "ruth", "ru" to "ruth",
        "1sam" to "1 samuel", "1sa" to "1 samuel", "1sm" to "1 samuel",
        "2sam" to "2 samuel", "2sa" to "2 samuel", "2sm" to "2 samuel",
        "1kgs" to "1 kings", "1ki" to "1 kings", "1kg" to "1 kings",
        "2kgs" to "2 kings", "2ki" to "2 kings", "2kg" to "2 kings",
        "1chr" to "1 chronicles", "1ch" to "1 chronicles",
        "2chr" to "2 chronicles", "2ch" to "2 chronicles",
        "ezr" to "ezra",
        "neh" to "nehemiah", "ne" to "nehemiah",
        "esth" to "esther", "est" to "esther", "es" to "esther",
        "jb" to "job",
        "ps" to "psalms", "psa" to "psalms", "psm" to "psalms", "psalm" to "psalms", "psalms" to "psalms",
        "prov" to "proverbs", "pro" to "proverbs", "prv" to "proverbs", "pr" to "proverbs",
        "eccl" to "ecclesiastes", "ecc" to "ecclesiastes", "ec" to "ecclesiastes",
        "song" to "song of solomon", "sos" to "song of solomon", "sg" to "song of solomon",
        "isa" to "isaiah", "is" to "isaiah",
        "jer" to "jeremiah", "je" to "jeremiah", "jr" to "jeremiah",
        "lam" to "lamentations", "la" to "lamentations",
        "ezek" to "ezekiel", "eze" to "ezekiel", "ezk" to "ezekiel",
        "dan" to "daniel", "da" to "daniel", "dn" to "daniel",
        "hos" to "hosea", "ho" to "hosea",
        "joel" to "joel", "jl" to "joel",
        "amos" to "amos", "am" to "amos",
        "obad" to "obadiah", "ob" to "obadiah",
        "jon" to "jonah", "jnh" to "jonah",
        "mic" to "micah", "mi" to "micah",
        "nah" to "nahum", "na" to "nahum",
        "hab" to "habakkuk",
        "zeph" to "zephaniah", "zep" to "zephaniah",
        "hag" to "haggai", "hg" to "haggai",
        "zech" to "zechariah", "zec" to "zechariah",
        "mal" to "malachi",
        "matt" to "matthew", "mat" to "matthew", "mt" to "matthew",
        "mark" to "mark", "mrk" to "mark", "mk" to "mark",
        "luke" to "luke", "luk" to "luke", "lk" to "luke",
        "john" to "john", "jhn" to "john", "jn" to "john",
        "acts" to "acts", "act" to "acts", "ac" to "acts",
        "rom" to "romans", "ro" to "romans", "rm" to "romans",
        "1cor" to "1 corinthians", "1co" to "1 corinthians",
        "2cor" to "2 corinthians", "2co" to "2 corinthians",
        "gal" to "galatians", "ga" to "galatians",
        "eph" to "ephesians",
        "phil" to "philippians", "php" to "philippians", "pp" to "philippians",
        "col" to "colossians",
        "1thess" to "1 thessalonians", "1th" to "1 thessalonians",
        "2thess" to "2 thessalonians", "2th" to "2 thessalonians",
        "1tim" to "1 timothy", "1ti" to "1 timothy",
        "2tim" to "2 timothy", "2ti" to "2 timothy",
        "tit" to "titus", "ti" to "titus",
        "phlm" to "philemon", "phm" to "philemon",
        "heb" to "hebrews",
        "jas" to "james", "jm" to "james",
        "1pet" to "1 peter", "1pe" to "1 peter", "1pt" to "1 peter",
        "2pet" to "2 peter", "2pe" to "2 peter", "2pt" to "2 peter",
        "1jn" to "1 john", "1jhn" to "1 john", "1jo" to "1 john",
        "2jn" to "2 john", "2jhn" to "2 john", "2jo" to "2 john",
        "3jn" to "3 john", "3jhn" to "3 john", "3jo" to "3 john",
        "jude" to "jude", "jud" to "jude",
        "rev" to "revelation", "re" to "revelation"
    )

    fun parse(rawQuery: String): ParsedReference? {
        val match = referenceRegex.matchEntire(rawQuery.trim()) ?: return null
        val rawBook = match.groupValues[1].trim().trimEnd('.')
        val chapter = match.groupValues[2].toIntOrNull() ?: return null
        if (chapter <= 0) return null

        val verseStart = match.groupValues[3].takeIf { it.isNotBlank() }?.toIntOrNull()
        val verseEnd = match.groupValues[4].takeIf { it.isNotBlank() }?.toIntOrNull()

        if (verseStart != null && verseStart <= 0) return null
        val normalizedEnd = when {
            verseEnd == null || verseStart == null -> null
            verseEnd < verseStart -> verseStart
            else -> verseEnd
        }

        val compact = normalizeKey(rawBook)
        val canonical = aliasMap[compact] ?: normalizeDisplay(rawBook)

        return ParsedReference(
            bookQuery = rawBook,
            canonicalBookName = canonical,
            chapter = chapter,
            verseStart = verseStart,
            verseEnd = normalizedEnd
        )
    }

    fun matchBook(parsed: ParsedReference, installedBooks: List<Book>): Book? {
        if (installedBooks.isEmpty()) return null
        val targetCanonical = parsed.canonicalBookName?.let(::normalizeKey) ?: ""
        val targetRaw = normalizeKey(parsed.bookQuery)

        // Exact normalized name or shortName match first
        installedBooks.firstOrNull { book ->
            val nameKey = normalizeKey(book.name)
            val shortKey = normalizeKey(book.shortName)
            nameKey == targetCanonical || nameKey == targetRaw || shortKey == targetRaw
        }?.let { return it }

        // Prefix match for partial typed book names (e.g., "Cor", "Rom", "Phil")
        if (targetRaw.length >= 2) {
            installedBooks.firstOrNull { book ->
                val nameKey = normalizeKey(book.name)
                nameKey.startsWith(targetCanonical) || nameKey.startsWith(targetRaw)
            }?.let { return it }
        }

        return null
    }

    private fun normalizeKey(input: String): String =
        input.lowercase().replace(".", "").replace(" ", "").trim()

    private fun normalizeDisplay(input: String): String =
        input.lowercase().replace(".", "").replace(Regex("\\s+"), " ").trim()
}
