package com.selah.bible.data.repository

import com.selah.bible.data.local.db.BookmarkEntity
import com.selah.bible.data.local.db.LibraryDao
import com.selah.bible.data.local.db.NoteEntity
import com.selah.bible.domain.model.BookmarkItem
import com.selah.bible.domain.model.NoteItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LibraryRepository(
    private val libraryDao: LibraryDao
) {
    fun observeBookmarks(): Flow<List<BookmarkItem>> =
        libraryDao.observeBookmarks().map { list -> list.map { it.toDomain() } }

    fun observeNotes(): Flow<List<NoteItem>> =
        libraryDao.observeNotes().map { list -> list.map { it.toDomain() } }

    suspend fun toggleBookmark(
        translationCode: String,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int,
        versePreview: String,
        verseEnd: Int? = null,
        colorTag: String = "gold"
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = libraryDao.findBookmark(bookNumber, chapter, verse)
        if (existing != null) {
            libraryDao.deleteBookmarkById(existing.id)
            false
        } else {
            libraryDao.insertBookmark(
                BookmarkEntity(
                    translationCode = translationCode,
                    bookNumber = bookNumber,
                    bookName = bookName,
                    chapter = chapter,
                    verse = verse,
                    verseEnd = verseEnd,
                    versePreview = versePreview.take(220),
                    colorTag = colorTag,
                    createdAt = System.currentTimeMillis()
                )
            )
            true
        }
    }

    suspend fun addBookmarkIfMissing(
        translationCode: String,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int,
        versePreview: String,
        verseEnd: Int? = null,
        colorTag: String = "gold"
    ) = withContext(Dispatchers.IO) {
        if (libraryDao.findBookmark(bookNumber, chapter, verse) == null) {
            libraryDao.insertBookmark(
                BookmarkEntity(
                    translationCode = translationCode,
                    bookNumber = bookNumber,
                    bookName = bookName,
                    chapter = chapter,
                    verse = verse,
                    verseEnd = verseEnd,
                    versePreview = versePreview.take(220),
                    colorTag = colorTag,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeBookmark(id: Long) = withContext(Dispatchers.IO) {
        libraryDao.deleteBookmarkById(id)
    }

    suspend fun saveNote(
        existingId: Long? = null,
        translationCode: String,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int,
        verseEnd: Int? = null,
        title: String,
        content: String
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = existingId?.let { libraryDao.getNoteById(it) }
        if (existing != null) {
            libraryDao.updateNote(
                existing.copy(
                    title = title.trim(),
                    content = content.trim(),
                    updatedAt = now
                )
            )
            existing.id
        } else {
            libraryDao.insertNote(
                NoteEntity(
                    translationCode = translationCode,
                    bookNumber = bookNumber,
                    bookName = bookName,
                    chapter = chapter,
                    verse = verse,
                    verseEnd = verseEnd,
                    title = title.trim(),
                    content = content.trim(),
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun deleteNote(id: Long) = withContext(Dispatchers.IO) {
        libraryDao.deleteNoteById(id)
    }

    private fun BookmarkEntity.toDomain() = BookmarkItem(
        id = id,
        translationCode = translationCode,
        bookNumber = bookNumber,
        bookName = bookName,
        chapter = chapter,
        verse = verse,
        verseEnd = verseEnd,
        versePreview = versePreview,
        colorTag = colorTag,
        createdAt = createdAt
    )

    private fun NoteEntity.toDomain() = NoteItem(
        id = id,
        translationCode = translationCode,
        bookNumber = bookNumber,
        bookName = bookName,
        chapter = chapter,
        verse = verse,
        verseEnd = verseEnd,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
