package com.selah.bible.domain.util

import java.time.LocalDate
import kotlin.math.abs

/**
 * Deterministically picks a verse index for a given calendar day from whatever
 * translation is currently installed in the local database.
 */
object DailyVerseSelector {
    fun dateKey(date: LocalDate = LocalDate.now()): String = date.toString()

    fun selectOffset(totalVerses: Int, translationId: Long, date: LocalDate = LocalDate.now()): Int? {
        if (totalVerses <= 0) return null
        val seed = "${dateKey(date)}:$translationId"
        // Stable FNV-1a-like positive hash so the same day always selects the same verse
        var hash = -0x7ee3623bL
        for (ch in seed) {
            hash = hash xor ch.code.toLong()
            hash *= 0x01000193L
        }
        return (abs(hash) % totalVerses.toLong()).toInt()
    }
}
