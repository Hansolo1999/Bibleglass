package com.selah.bible.di

import android.content.Context
import com.selah.bible.data.importer.TranslationImporter
import com.selah.bible.data.local.datastore.UserPreferencesDataStore
import com.selah.bible.data.local.db.SelahDatabase
import com.selah.bible.data.repository.BibleRepository
import com.selah.bible.data.repository.LibraryRepository
import com.selah.bible.data.repository.PreferencesRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: SelahDatabase by lazy {
        SelahDatabase.create(appContext)
    }

    private val preferencesDataStore: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(appContext)
    }

    private val translationImporter: TranslationImporter by lazy {
        TranslationImporter(appContext, database)
    }

    val bibleRepository: BibleRepository by lazy {
        BibleRepository(
            translationDao = database.translationDao(),
            bibleDao = database.bibleDao(),
            libraryDao = database.libraryDao(),
            readingHistoryDao = database.readingHistoryDao(),
            translationImporter = translationImporter
        )
    }

    val libraryRepository: LibraryRepository by lazy {
        LibraryRepository(database.libraryDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(preferencesDataStore)
    }
}
