package com.selah.bible.domain.model

enum class Testament(val code: String, val displayName: String) {
    OLD("OT", "Old Testament"),
    NEW("NT", "New Testament"),
    OTHER("OTHER", "Additional");

    companion object {
        fun fromCode(code: String): Testament = when (code.trim().uppercase()) {
            "OT", "OLD", "OLD TESTAMENT" -> OLD
            "NT", "NEW", "NEW TESTAMENT" -> NEW
            else -> OTHER
        }
    }
}

enum class AppThemeMode(val displayName: String, val subtitle: String) {
    DARK("Obsidian Dark", "Deep midnight glass with warm gold light"),
    LIGHT("Alabaster Light", "Soft pearl glass with gentle sunlight"),
    SYSTEM("System Default", "Follow your device appearance")
}

enum class ReadingFont(val displayName: String, val subtitle: String) {
    SERIF("Literary Serif", "Timeless book typography for deep reading"),
    SANS("Clean Sans", "Crisp modern sans-serif for effortless clarity"),
    CURSIVE_CLASSIC("Warm Italic", "Graceful editorial cadence"),
    MONO("Balanced Mono", "Structured even-width study view")
}

data class Translation(
    val id: Long,
    val code: String,
    val name: String,
    val language: String,
    val copyright: String?,
    val license: String?,
    val description: String?,
    val importedAt: Long,
    val isDefault: Boolean,
    val bookCount: Int,
    val verseCount: Int
)

data class Book(
    val id: Long,
    val translationId: Long,
    val bookNumber: Int,
    val name: String,
    val shortName: String,
    val testament: Testament,
    val chapterCount: Int
)

data class Verse(
    val id: Long,
    val translationId: Long,
    val bookId: Long,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val heading: String? = null
)

data class VerseReference(
    val translationId: Long,
    val translationCode: String,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val verseEnd: Int? = null
) {
    fun formatReference(): String {
        val versePart = if (verseEnd != null && verseEnd > verse) {
            "$verse–$verseEnd"
        } else {
            "$verse"
        }
        return "$bookName $chapter:$versePart"
    }
}

data class DailyVerse(
    val verse: Verse,
    val bookName: String,
    val translationCode: String,
    val dateKey: String
)

data class ChapterContent(
    val translation: Translation,
    val book: Book,
    val chapter: Int,
    val verses: List<Verse>,
    val bookmarkedVerses: Set<Int>,
    val notedVerses: Set<Int>,
    val hasPreviousChapter: Boolean,
    val hasNextChapter: Boolean,
    val previousTarget: ChapterTarget?,
    val nextTarget: ChapterTarget?
)

data class ChapterTarget(
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int? = null
)

data class ReadingHistoryItem(
    val id: Long,
    val translationId: Long,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val openedAt: Long
)

data class BookmarkItem(
    val id: Long,
    val translationCode: String,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val verseEnd: Int?,
    val versePreview: String?,
    val colorTag: String,
    val createdAt: Long
) {
    val referenceLabel: String
        get() = if (verseEnd != null && verseEnd > verse) {
            "$bookName $chapter:$verse–$verseEnd"
        } else {
            "$bookName $chapter:$verse"
        }
}

data class NoteItem(
    val id: Long,
    val translationCode: String,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val verseEnd: Int?,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    val referenceLabel: String
        get() = if (verseEnd != null && verseEnd > verse) {
            "$bookName $chapter:$verse–$verseEnd"
        } else {
            "$bookName $chapter:$verse"
        }
}

data class SearchResultItem(
    val verseId: Long,
    val translationId: Long,
    val translationCode: String,
    val bookNumber: Int,
    val bookName: String,
    val testament: Testament,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val isReferenceMatch: Boolean = false
) {
    val referenceLabel: String get() = "$bookName $chapter:$verse"
}

data class ParsedReference(
    val bookQuery: String,
    val canonicalBookName: String?,
    val chapter: Int,
    val verseStart: Int? = null,
    val verseEnd: Int? = null
)

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val readingFont: ReadingFont = ReadingFont.SERIF,
    val fontSizeSp: Float = 19f,
    val lineSpacingMultiplier: Float = 1.62f,
    val showVerseNumbers: Boolean = true,
    val keepScreenOn: Boolean = false,
    val smoothGlassAnimations: Boolean = true,
    val activeTranslationId: Long? = null,
    val lastBookNumber: Int? = null,
    val lastBookName: String? = null,
    val lastChapter: Int? = null,
    val lastVerse: Int? = null
)

sealed interface ImportResult {
    data class Success(
        val translationId: Long,
        val name: String,
        val code: String,
        val bookCount: Int,
        val verseCount: Int
    ) : ImportResult

    data class Failure(val message: String) : ImportResult
}
