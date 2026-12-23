package com.selah.bible.domain.util

data class HighlightRange(val start: Int, val endExclusive: Int)

/**
 * Computes case-insensitive match ranges for highlighting offline search results.
 */
object SearchTextFormatter {
    fun findHighlightRanges(text: String, query: String): List<HighlightRange> {
        val cleaned = query.trim()
        if (cleaned.isEmpty() || text.isEmpty()) return emptyList()

        val lowerText = text.lowercase()
        val exactLowerQuery = cleaned.lowercase()

        // First try full phrase matches
        val phraseRanges = findAllOccurrences(lowerText, exactLowerQuery)
        if (phraseRanges.isNotEmpty()) return mergeRanges(phraseRanges)

        // Otherwise highlight individual terms (2+ chars to avoid visual noise)
        val terms = exactLowerQuery
            .split(Regex("\\s+"))
            .map { it.trim { ch -> !ch.isLetterOrDigit() } }
            .filter { it.length >= 2 }
            .distinct()

        if (terms.isEmpty()) return emptyList()

        val all = buildList {
            for (term in terms) {
                addAll(findAllOccurrences(lowerText, term))
            }
        }
        return mergeRanges(all)
    }

    private fun findAllOccurrences(haystack: String, needle: String): List<HighlightRange> {
        if (needle.isEmpty()) return emptyList()
        val results = mutableListOf<HighlightRange>()
        var index = haystack.indexOf(needle, startIndex = 0)
        while (index >= 0) {
            results.add(HighlightRange(index, index + needle.length))
            index = haystack.indexOf(needle, startIndex = index + needle.length)
        }
        return results
    }

    private fun mergeRanges(ranges: List<HighlightRange>): List<HighlightRange> {
        if (ranges.size <= 1) return ranges
        val sorted = ranges.sortedBy { it.start }
        val merged = mutableListOf<HighlightRange>()
        var current = sorted.first()
        for (i in 1 until sorted.size) {
            val next = sorted[i]
            if (next.start <= current.endExclusive) {
                current = HighlightRange(
                    current.start,
                    maxOf(current.endExclusive, next.endExclusive)
                )
            } else {
                merged.add(current)
                current = next
            }
        }
        merged.add(current)
        return merged
    }

    /**
     * Escapes a user query into a safe SQLite FTS4 MATCH expression.
     */
    fun buildFtsQuery(rawQuery: String): String {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return ""
        val tokens = trimmed
            .replace(Regex("""["'*^:()\-]"""), " ")
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (tokens.isEmpty()) return ""
        return tokens.joinToString(" ") { "$it*" }
    }
}
