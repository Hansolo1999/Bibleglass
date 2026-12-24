package com.selah.bible.data.local.db

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "translations",
    indices = [Index(value = ["code"], unique = true)]
)
data class TranslationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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

@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = TranslationEntity::class,
            parentColumns = ["id"],
            childColumns = ["translationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("translationId"),
        Index(value = ["translationId", "bookNumber"], unique = true)
    ]
)
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val translationId: Long,
    val bookNumber: Int,
    val name: String,
    val shortName: String,
    val testament: String,
    val chapterCount: Int
)

@Entity(
    tableName = "verses",
    foreignKeys = [
        ForeignKey(
            entity = TranslationEntity::class,
            parentColumns = ["id"],
            childColumns = ["translationId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("translationId"),
        Index("bookId"),
        Index(value = ["translationId", "bookNumber", "chapter", "verse"], unique = true)
    ]
)
data class VerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val translationId: Long,
    val bookId: Long,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val heading: String? = null
)

@Fts4(contentEntity = VerseEntity::class)
@Entity(tableName = "verse_fts")
data class VerseFtsEntity(
    val text: String
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val translationCode: String,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val verseEnd: Int? = null,
    val versePreview: String?,
    val colorTag: String = "gold",
    val createdAt: Long
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val translationCode: String,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val verseEnd: Int? = null,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val translationId: Long,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val openedAt: Long
)

@Entity(
    tableName = "recent_searches",
    indices = [Index(value = ["query"], unique = true)]
)
data class RecentSearchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val query: String,
    val searchedAt: Long
)

data class SearchVerseRow(
    val id: Long,
    val translationId: Long,
    val bookId: Long,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val heading: String?,
    val bookName: String,
    val testament: String
)

@Dao
interface TranslationDao {
    @Query("SELECT * FROM translations ORDER BY name")
    fun observeAll(): Flow<List<TranslationEntity>>

    @Query("SELECT COUNT(*) FROM translations")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM translations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TranslationEntity?

    @Query("SELECT * FROM translations WHERE code = :code LIMIT 1")
    suspend fun getByCode(code: String): TranslationEntity?

    @Query("SELECT * FROM translations ORDER BY isDefault DESC, name LIMIT 1")
    suspend fun getPreferredTranslation(): TranslationEntity?

    @Query("SELECT * FROM translations")
    suspend fun getAll(): List<TranslationEntity>

    @Insert
    suspend fun insert(entity: TranslationEntity): Long

    @Query("UPDATE translations SET isDefault = 0")
    suspend fun clearDefaultFlags()

    @Query("UPDATE translations SET isDefault = 1 WHERE id = :id")
    suspend fun setDefault(id: Long)

    @Query("DELETE FROM translations WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BibleDao {
    @Insert
    suspend fun insertBook(book: BookEntity): Long

    @Insert
    suspend fun insertVerses(verses: List<VerseEntity>): List<Long>

    @Query("""
        SELECT * FROM books
        WHERE translationId = :translationId
        ORDER BY bookNumber
    """)
    fun observeBooks(translationId: Long): Flow<List<BookEntity>>

    @Query("""
        SELECT * FROM books
        WHERE translationId = :translationId
        ORDER BY bookNumber
    """)
    suspend fun getBooks(translationId: Long): List<BookEntity>

    @Query("""
        SELECT * FROM verses
        WHERE translationId = :translationId
        AND bookNumber = :bookNumber
        AND chapter = :chapter
        ORDER BY verse
    """)
    fun observeChapterVerses(
        translationId: Long,
        bookNumber: Int,
        chapter: Int
    ): Flow<List<VerseEntity>>

    @Query("SELECT COUNT(*) FROM verses WHERE translationId = :translationId")
    suspend fun getVerseCount(translationId: Long): Int

    @Query("""
        SELECT v.id AS id,
               v.translationId AS translationId,
               v.bookId AS bookId,
               v.bookNumber AS bookNumber,
               v.chapter AS chapter,
               v.verse AS verse,
               v.text AS text,
               v.heading AS heading,
               b.name AS bookName,
               b.testament AS testament
        FROM verses v
        INNER JOIN books b ON b.id = v.bookId
        WHERE v.translationId = :translationId
        ORDER BY v.bookNumber, v.chapter, v.verse
        LIMIT 1 OFFSET :offset
    """)
    suspend fun getVerseAtOffset(
        translationId: Long,
        offset: Int
    ): SearchVerseRow?

    @Query("""
        SELECT v.id AS id,
               v.translationId AS translationId,
               v.bookId AS bookId,
               v.bookNumber AS bookNumber,
               v.chapter AS chapter,
               v.verse AS verse,
               v.text AS text,
               v.heading AS heading,
               b.name AS bookName,
               b.testament AS testament
        FROM verses v
        INNER JOIN books b ON b.id = v.bookId
        WHERE v.translationId = :translationId
        AND v.bookNumber = :bookNumber
        AND v.chapter = :chapter
        AND v.verse BETWEEN :verseStart AND :verseEnd
        ORDER BY v.verse
    """)
    suspend fun getByReference(
        translationId: Long,
        bookNumber: Int,
        chapter: Int,
        verseStart: Int,
        verseEnd: Int
    ): List<SearchVerseRow>

    @Query("""
        SELECT v.id AS id,
               v.translationId AS translationId,
               v.bookId AS bookId,
               v.bookNumber AS bookNumber,
               v.chapter AS chapter,
               v.verse AS verse,
               v.text AS text,
               v.heading AS heading,
               b.name AS bookName,
               b.testament AS testament
        FROM verse_fts f
        INNER JOIN verses v ON v.id = f.rowid
        INNER JOIN books b ON b.id = v.bookId
        WHERE verse_fts MATCH :query
        AND v.translationId = :translationId
        AND (:testamentCode IS NULL OR b.testament = :testamentCode)
        ORDER BY v.bookNumber, v.chapter, v.verse
        LIMIT 200
    """)
    suspend fun searchFts(
        translationId: Long,
        query: String,
        testamentCode: String?
    ): List<SearchVerseRow>

    @Query("""
        SELECT v.id AS id,
               v.translationId AS translationId,
               v.bookId AS bookId,
               v.bookNumber AS bookNumber,
               v.chapter AS chapter,
               v.verse AS verse,
               v.text AS text,
               v.heading AS heading,
               b.name AS bookName,
               b.testament AS testament
        FROM verses v
        INNER JOIN books b ON b.id = v.bookId
        WHERE v.translationId = :translationId
        AND v.text LIKE '%' || :query || '%'
        AND (:testamentCode IS NULL OR b.testament = :testamentCode)
        ORDER BY v.bookNumber, v.chapter, v.verse
        LIMIT 200
    """)
    suspend fun searchPhrase(
        translationId: Long,
        query: String,
        testamentCode: String?
    ): List<SearchVerseRow>
}

@Dao
interface LibraryDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("""
        SELECT verse FROM bookmarks
        WHERE bookNumber = :bookNumber AND chapter = :chapter
    """)
    fun observeBookmarkedVersesInChapter(
        bookNumber: Int,
        chapter: Int
    ): Flow<List<Int>>

    @Query("""
        SELECT verse FROM notes
        WHERE bookNumber = :bookNumber AND chapter = :chapter
    """)
    fun observeNotedVersesInChapter(
        bookNumber: Int,
        chapter: Int
    ): Flow<List<Int>>

    @Query("""
        SELECT * FROM bookmarks
        WHERE bookNumber = :bookNumber
        AND chapter = :chapter
        AND verse = :verse
        LIMIT 1
    """)
    suspend fun findBookmark(
        bookNumber: Int,
        chapter: Int,
        verse: Int
    ): BookmarkEntity?

    @Insert
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Insert
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
}

@Dao
interface ReadingHistoryDao {
    @Query("""
        SELECT * FROM reading_history
        ORDER BY openedAt DESC LIMIT :limit
    """)
    fun observeRecent(limit: Int): Flow<List<ReadingHistoryEntity>>

    @Query("""
        SELECT * FROM reading_history
        ORDER BY openedAt DESC LIMIT 1
    """)
    fun observeLatest(): Flow<ReadingHistoryEntity?>

    @Upsert
    suspend fun upsert(item: ReadingHistoryEntity)

    @Query("DELETE FROM reading_history")
    suspend fun clearAll()

    @Query("""
        SELECT * FROM recent_searches
        ORDER BY searchedAt DESC LIMIT :limit
    """)
    fun observeRecentSearches(limit: Int): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearch(item: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun deleteSearch(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearSearches()
}

@Database(
    entities = [
        TranslationEntity::class,
        BookEntity::class,
        VerseEntity::class,
        VerseFtsEntity::class,
        BookmarkEntity::class,
        NoteEntity::class,
        ReadingHistoryEntity::class,
        RecentSearchEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SelahDatabase : RoomDatabase() {
    abstract fun translationDao(): TranslationDao
    abstract fun bibleDao(): BibleDao
    abstract fun libraryDao(): LibraryDao
    abstract fun readingHistoryDao(): ReadingHistoryDao

    companion object {
        fun create(context: Context): SelahDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                SelahDatabase::class.java,
                "selah_bible.db"
            ).build()
    }
}
