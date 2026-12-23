package com.selah.bible.data.importer

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.room.withTransaction
import com.selah.bible.data.local.db.BookEntity
import com.selah.bible.data.local.db.SelahDatabase
import com.selah.bible.data.local.db.TranslationEntity
import com.selah.bible.data.local.db.VerseEntity
import com.selah.bible.domain.model.ImportResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TranslationImporter(
    private val context: Context,
    private val database: SelahDatabase
) {
    suspend fun importFromUri(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        try {
            val fileName = resolveDisplayName(uri) ?: "translation.json"
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                ?: return@withContext ImportResult.Failure("Unable to open the selected file.")

            importRawContent(fileName, content)
        } catch (e: TranslationFormatException) {
            ImportResult.Failure(e.message ?: "Invalid translation file format.")
        } catch (e: Exception) {
            ImportResult.Failure(e.message ?: "An unexpected error occurred while importing.")
        }
    }

    suspend fun importRawContent(fileName: String, rawContent: String): ImportResult =
        withContext(Dispatchers.IO) {
            try {
                val parsed = TranslationFileParser.parse(fileName, rawContent)
                val totalVerses = parsed.books.sumOf { it.verses.size }

                val translationId = database.withTransaction {
                    val translationDao = database.translationDao()
                    val bibleDao = database.bibleDao()

                    // Replace cleanly if the same translation code already exists
                    translationDao.getByCode(parsed.code)?.let { existing ->
                        translationDao.deleteById(existing.id)
                    }

                    val isFirstTranslation = translationDao.getAll().isEmpty()
                    val newId = translationDao.insert(
                        TranslationEntity(
                            code = parsed.code,
                            name = parsed.name,
                            language = parsed.language,
                            copyright = parsed.copyright,
                            license = parsed.license,
                            description = parsed.description,
                            importedAt = System.currentTimeMillis(),
                            isDefault = isFirstTranslation,
                            bookCount = parsed.books.size,
                            verseCount = totalVerses
                        )
                    )

                    for (book in parsed.books) {
                        val chapterCount = book.verses.maxOfOrNull { it.chapter } ?: 0
                        val bookId = bibleDao.insertBook(
                            BookEntity(
                                translationId = newId,
                                bookNumber = book.bookNumber,
                                name = book.name,
                                shortName = book.shortName,
                                testament = book.testament,
                                chapterCount = chapterCount
                            )
                        )

                        book.verses
                            .sortedWith(compareBy({ it.chapter }, { it.verse }))
                            .distinctBy { it.chapter to it.verse }
                            .chunked(BATCH_SIZE)
                            .forEach { batch ->
                                bibleDao.insertVerses(
                                    batch.map { verse ->
                                        VerseEntity(
                                            translationId = newId,
                                            bookId = bookId,
                                            bookNumber = book.bookNumber,
                                            chapter = verse.chapter,
                                            verse = verse.verse,
                                            text = verse.text,
                                            heading = verse.heading
                                        )
                                    }
                                )
                            }
                    }

                    newId
                }

                ImportResult.Success(
                    translationId = translationId,
                    name = parsed.name,
                    code = parsed.code,
                    bookCount = parsed.books.size,
                    verseCount = totalVerses
                )
            } catch (e: TranslationFormatException) {
                ImportResult.Failure(e.message ?: "Invalid translation file format.")
            } catch (e: Exception) {
                ImportResult.Failure(e.message ?: "Failed to save imported translation.")
            }
        }

    private fun resolveDisplayName(uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx)
                }
            }
        return uri.lastPathSegment
    }

    private companion object {
        const val BATCH_SIZE = 500
    }
}
