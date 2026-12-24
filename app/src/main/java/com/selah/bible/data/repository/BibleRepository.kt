package com.selah.bible.data.repository

import android.net.Uri
import com.selah.bible.data.importer.TranslationImporter
import com.selah.bible.data.local.db.BibleDao
import com.selah.bible.data.local.db.BookEntity
import com.selah.bible.data.local.db.ReadingHistoryDao
import com.selah.bible.data.local.db.ReadingHistoryEntity
import com.selah.bible.data.local.db.RecentSearchEntity
import com.selah.bible.data.local.db.SearchVerseRow
import com.selah.bible.data.local.db.TranslationDao
import com.selah.bible.data.local.db.TranslationEntity
import com.selah.bible.data.local.db.VerseEntity
import com.selah.bible.domain.model.Book
import com.selah.bible.domain.model.ChapterContent
import com.selah.bible.domain.model.ChapterTarget
import com.selah.bible.domain.model.DailyVerse
import com.selah.bible.domain.model.ImportResult
import com.selah.bible.domain.model.ReadingHistoryItem
import com.selah.bible.domain.model.SearchResultItem
import com.selah.bible.domain.model.Testament
import com.selah.bible.domain.model.Translation
import com.selah.bible.domain.model.Verse
import com.selah.bible.domain.util.DailyVerseSelector
import com.selah.bible.domain.util.ReferenceParser
import com.selah.bible.domain.util.SearchTextFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

class BibleRepository(
    private val translationDao: TranslationDao,
    private val bibleDao: BibleDao,
    private val libraryDao: com.selah.bible.data.local.db.LibraryDao,
    private val readingHistoryDao: ReadingHistoryDao,
    private val translationImporter: TranslationImporter
) {
    fun observeTranslations(): Flow<List<Translation>> =
        translationDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeHasTranslations(): Flow<Boolean> =
        translationDao.observeCount().map { it > 0 }

    suspend fun getTranslation(id: Long?): Translation? = withContext(Dispatchers.IO) {
        if (id != null) {
            translationDao.getById(id)?.toDomain()
                ?: translationDao.getPreferredTranslation()?.toDomain()
        } else {
            translationDao.getPreferredTranslation()?.toDomain()
        }
    }

    fun observeBooks(translationId: Long): Flow<List<Book>> =
        bibleDao.observeBooks(translationId).map { list -> list.map { it.toDomain() } }

    suspend fun getBooks(translationId: Long): List<Book> = withContext(Dispatchers.IO) {
        bibleDao.getBooks(translationId).map { it.toDomain() }
    }

    fun observeChapterContent(
        translation: Translation,
        bookNumber: Int,
        chapter: Int
    ): Flow<ChapterContent?> {
        val booksFlow = bibleDao.observeBooks(translation.id)
        val versesFlow = bibleDao.observeChapterVerses(translation.id, bookNumber, chapter)
        val bookmarksFlow = libraryDao.observeBookmarkedVersesInChapter(bookNumber, chapter)
        val notesFlow = libraryDao.observeNotedVersesInChapter(bookNumber, chapter)

        return combine(booksFlow, versesFlow, bookmarksFlow, notesFlow) { books, verses, bookmarked, noted ->
            val currentBook = books.firstOrNull { it.bookNumber == bookNumber } ?: return@combine null
            val currentIndex = books.indexOfFirst { it.bookNumber == bookNumber }

            val prevTarget = when {
                chapter > 1 -> ChapterTarget(currentBook.bookNumber, currentBook.name, chapter - 1)
                currentIndex > 0 -> {
                    val prevBook = books[currentIndex - 1]
                    ChapterTarget(prevBook.bookNumber, prevBook.name, prevBook.chapterCount.coerceAtLeast(1))
                }
                else -> null
            }

            val nextTarget = when {
                chapter < currentBook.chapterCount -> ChapterTarget(currentBook.bookNumber, currentBook.name, chapter + 1)
                currentIndex in 0 until books.lastIndex -> {
                    val nextBook = books[currentIndex + 1]
                    ChapterTarget(nextBook.bookNumber, nextBook.name, 1)
                }
                else -> null
            }

            ChapterContent(
                translation = translation,
                book = currentBook.toDomain(),
                chapter = chapter,
                verses = verses.map { it.toDomain() },
                bookmarkedVerses = bookmarked.toSet(),
                notedVerses = noted.toSet(),
                hasPreviousChapter = prevTarget != null,
                hasNextChapter = nextTarget != null,
                previousTarget = prevTarget,
                nextTarget = nextTarget
            )
        }
    }

    suspend fun getDailyVerse(translation: Translation, date: LocalDate = LocalDate.now()): DailyVerse? =
        withContext(Dispatchers.IO) {
            val count = bibleDao.getVerseCount(translation.id)
            val offset = DailyVerseSelector.selectOffset(count, translation.id, date) ?: return@withContext null
            val row = bibleDao.getVerseAtOffset(translation.id, offset) ?: return@withContext null
            DailyVerse(
                verse = Verse(
                    id = row.id,
                    translationId = row.translationId,
                    bookId = row.bookId,
                    bookNumber = row.bookNumber,
                    chapter = row.chapter,
                    verse = row.verse,
                    text = row.text,
                    heading = row.heading
                ),
                bookName = row.bookName,
                translationCode = translation.code,
                dateKey = DailyVerseSelector.dateKey(date)
            )
        }

    suspend fun search(
        translation: Translation,
        rawQuery: String,
        testamentFilter: Testament?
    ): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val query = rawQuery.trim()
        if (query.isEmpty()) return@withContext emptyList()

        val results = mutableListOf<SearchResultItem>()
        val books = bibleDao.getBooks(translation.id).map { it.toDomain() }

        // 1. Check for Bible reference match first (e.g., "John 3:16", "Ps 23")
        val parsedRef = ReferenceParser.parse(query)
        if (parsedRef != null) {
            val matchedBook = ReferenceParser.matchBook(parsedRef, books)
            if (matchedBook != null) {
                val refRows = bibleDao.getByReference(
                    translationId = translation.id,
                    bookNumber = matchedBook.bookNumber,
                    chapter = parsedRef.chapter,
                    verseStart = parsedRef.verseStart ?: 1,
                    verseEnd = parsedRef.verseEnd ?: parsedRef.verseStart ?: 1
                )
                results += refRows.map { it.toSearchResult(translation.code, isReferenceMatch = true) }
            }
        }

        // 2. Full-text offline search via FTS4
        val ftsQuery = SearchTextFormatter.buildFtsQuery(query)
        val testamentCode = testamentFilter?.code
        val textMatches = if (ftsQuery.isNotEmpty()) {
            try {
                bibleDao.searchFts(translation.id, ftsQuery, testamentCode)
            } catch (_: Exception) {
                bibleDao.searchPhrase(translation.id, query, testamentCode)
            }
        } else {
            emptyList()
        }

        // Fall back to LIKE phrase match if FTS returns nothing (e.g. punctuation/substring)
        val combinedTextMatches = if (textMatches.isEmpty() && query.length >= 2) {
            bibleDao.searchPhrase(translation.id, query, testamentCode)
        } else {
            textMatches
        }

        val seenIds = results.map { it.verseId }.toMutableSet()
        for (row in combinedTextMatches) {
            if (seenIds.add(row.id)) {
                results.add(row.toSearchResult(translation.code, isReferenceMatch = false))
            }
        }

        results
    }

    fun observeRecentHistory(limit: Int = 8): Flow<List<ReadingHistoryItem>> =
        readingHistoryDao.observeRecent(limit).map { list ->
            list.map {
                ReadingHistoryItem(
                    id = it.id,
                    translationId = it.translationId,
                    bookNumber = it.bookNumber,
                    bookName = it.bookName,
                    chapter = it.chapter,
                    verse = it.verse,
                    openedAt = it.openedAt
                )
            }
        }

    fun observeLatestHistory(): Flow<ReadingHistoryItem?> =
        readingHistoryDao.observeLatest().map { it?.let { item ->
            ReadingHistoryItem(
                id = item.id,
                translationId = item.translationId,
                bookNumber = item.bookNumber,
                bookName = item.bookName,
                chapter = item.chapter,
                verse = item.verse,
                openedAt = item.openedAt
            )
        } }

    suspend fun recordChapterOpen(
        translationId: Long,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int = 1
    ) = withContext(Dispatchers.IO) {
        readingHistoryDao.upsert(
            ReadingHistoryEntity(
                translationId = translationId,
                bookNumber = bookNumber,
                bookName = bookName,
                chapter = chapter,
                verse = verse,
                openedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearReadingHistory() = withContext(Dispatchers.IO) {
        readingHistoryDao.clearAll()
    }

    fun observeRecentSearches(limit: Int = 8): Flow<List<String>> =
        readingHistoryDao.observeRecentSearches(limit).map { list -> list.map { it.query } }

    suspend fun saveRecentSearch(query: String) = withContext(Dispatchers.IO) {
        val cleaned = query.trim()
        if (cleaned.length >= 2) {
            readingHistoryDao.upsertSearch(
                RecentSearchEntity(query = cleaned, searchedAt = System.currentTimeMillis())
            )
        }
    }

    suspend fun removeRecentSearch(query: String) = withContext(Dispatchers.IO) {
        readingHistoryDao.deleteSearch(query)
    }

    suspend fun clearRecentSearches() = withContext(Dispatchers.IO) {
        readingHistoryDao.clearSearches()
    }

    suspend fun importTranslation(uri: Uri): ImportResult =
        translationImporter.importFromUri(uri)

    suspend fun setDefaultTranslation(id: Long) = withContext(Dispatchers.IO) {
        translationDao.clearDefaultFlags()
        translationDao.setDefault(id)
    }

    suspend fun deleteTranslation(id: Long) = withContext(Dispatchers.IO) {
        translationDao.deleteById(id)
    }

    private fun TranslationEntity.toDomain() = Translation(
        id = id,
        code = code,
        name = name,
        language = language,
        copyright = copyright,
        license = license,
        description = description,
        importedAt = importedAt,
        isDefault = isDefault,
        bookCount = bookCount,
        verseCount = verseCount
    )

    private fun BookEntity.toDomain() = Book(
        id = id,
        translationId = translationId,
        bookNumber = bookNumber,
        name = name,
        shortName = shortName,
        testament = Testament.fromCode(testament),
        chapterCount = chapterCount
    )

    private fun VerseEntity.toDomain() = Verse(
        id = id,
        translationId = translationId,
        bookId = bookId,
        bookNumber = bookNumber,
        chapter = chapter,
        verse = verse,
        text = text,
        heading = heading
    )

    private fun SearchVerseRow.toSearchResult(
        translationCode: String,
        isReferenceMatch: Boolean
    ) = SearchResultItem(
        verseId = id,
        translationId = translationId,
        translationCode = translationCode,
        bookNumber = bookNumber,
        bookName = bookName,
        testament = Testament.fromCode(testament),
        chapter = chapter,
        verse = verse,
        text = text,
        isReferenceMatch = isReferenceMatch
    )
}
