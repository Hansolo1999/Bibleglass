package com.selah.bible.data.repository

import com.selah.bible.data.local.datastore.UserPreferencesDataStore
import com.selah.bible.domain.model.AppThemeMode
import com.selah.bible.domain.model.ReadingFont
import com.selah.bible.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

class PreferencesRepository(
    private val dataStore: UserPreferencesDataStore
) {
    val preferencesFlow: Flow<UserPreferences> = dataStore.preferencesFlow

    suspend fun setThemeMode(mode: AppThemeMode) = dataStore.setThemeMode(mode)
    suspend fun setReadingFont(font: ReadingFont) = dataStore.setReadingFont(font)
    suspend fun setFontSize(sizeSp: Float) = dataStore.setFontSize(sizeSp)
    suspend fun setLineSpacing(multiplier: Float) = dataStore.setLineSpacing(multiplier)
    suspend fun setShowVerseNumbers(show: Boolean) = dataStore.setShowVerseNumbers(show)
    suspend fun setKeepScreenOn(keepOn: Boolean) = dataStore.setKeepScreenOn(keepOn)
    suspend fun setSmoothGlassAnimations(enabled: Boolean) = dataStore.setSmoothGlassAnimations(enabled)
    suspend fun setActiveTranslationId(id: Long?) = dataStore.setActiveTranslationId(id)

    suspend fun setLastRead(
        translationId: Long,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int
    ) = dataStore.setLastRead(translationId, bookNumber, bookName, chapter, verse)

    suspend fun clearLastRead() = dataStore.clearLastRead()
    suspend fun resetDisplayPreferences() = dataStore.resetDisplayPreferences()
}
