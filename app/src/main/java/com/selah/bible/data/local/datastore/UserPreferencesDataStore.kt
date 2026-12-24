package com.selah.bible.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.selah.bible.domain.model.AppThemeMode
import com.selah.bible.domain.model.ReadingFont
import com.selah.bible.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesStore by preferencesDataStore(
    name = "user_preferences"
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val readingFont = stringPreferencesKey("reading_font")
        val fontSize = floatPreferencesKey("font_size")
        val lineSpacing = floatPreferencesKey("line_spacing")
        val showVerseNumbers = booleanPreferencesKey("show_verse_numbers")
        val keepScreenOn = booleanPreferencesKey("keep_screen_on")
        val smoothGlassAnimations = booleanPreferencesKey("smooth_glass_animations")
        val activeTranslationId = longPreferencesKey("active_translation_id")
        val lastBookNumber = intPreferencesKey("last_book_number")
        val lastBookName = stringPreferencesKey("last_book_name")
        val lastChapter = intPreferencesKey("last_chapter")
        val lastVerse = intPreferencesKey("last_verse")
    }

    val preferencesFlow: Flow<UserPreferences> =
        context.userPreferencesStore.data.map { preferences ->
            UserPreferences(
                themeMode = runCatching {
                    AppThemeMode.valueOf(
                        preferences[Keys.themeMode] ?: AppThemeMode.DARK.name
                    )
                }.getOrDefault(AppThemeMode.DARK),
                readingFont = runCatching {
                    ReadingFont.valueOf(
                        preferences[Keys.readingFont] ?: ReadingFont.SERIF.name
                    )
                }.getOrDefault(ReadingFont.SERIF),
                fontSizeSp = preferences[Keys.fontSize] ?: 19f,
                lineSpacingMultiplier = preferences[Keys.lineSpacing] ?: 1.62f,
                showVerseNumbers = preferences[Keys.showVerseNumbers] ?: true,
                keepScreenOn = preferences[Keys.keepScreenOn] ?: false,
                smoothGlassAnimations = preferences[Keys.smoothGlassAnimations] ?: true,
                activeTranslationId = preferences[Keys.activeTranslationId],
                lastBookNumber = preferences[Keys.lastBookNumber],
                lastBookName = preferences[Keys.lastBookName],
                lastChapter = preferences[Keys.lastChapter],
                lastVerse = preferences[Keys.lastVerse]
            )
        }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.userPreferencesStore.edit {
            it[Keys.themeMode] = mode.name
        }
    }

    suspend fun setReadingFont(font: ReadingFont) {
        context.userPreferencesStore.edit {
            it[Keys.readingFont] = font.name
        }
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.userPreferencesStore.edit {
            it[Keys.fontSize] = sizeSp
        }
    }

    suspend fun setLineSpacing(multiplier: Float) {
        context.userPreferencesStore.edit {
            it[Keys.lineSpacing] = multiplier
        }
    }

    suspend fun setShowVerseNumbers(show: Boolean) {
        context.userPreferencesStore.edit {
            it[Keys.showVerseNumbers] = show
        }
    }

    suspend fun setKeepScreenOn(keepOn: Boolean) {
        context.userPreferencesStore.edit {
            it[Keys.keepScreenOn] = keepOn
        }
    }

    suspend fun setSmoothGlassAnimations(enabled: Boolean) {
        context.userPreferencesStore.edit {
            it[Keys.smoothGlassAnimations] = enabled
        }
    }

    suspend fun setActiveTranslationId(id: Long?) {
        context.userPreferencesStore.edit {
            if (id == null) it.remove(Keys.activeTranslationId)
            else it[Keys.activeTranslationId] = id
        }
    }

    suspend fun setLastRead(
        translationId: Long,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int
    ) {
        context.userPreferencesStore.edit {
            it[Keys.activeTranslationId] = translationId
            it[Keys.lastBookNumber] = bookNumber
            it[Keys.lastBookName] = bookName
            it[Keys.lastChapter] = chapter
            it[Keys.lastVerse] = verse
        }
    }

    suspend fun clearLastRead() {
        context.userPreferencesStore.edit {
            it.remove(Keys.lastBookNumber)
            it.remove(Keys.lastBookName)
            it.remove(Keys.lastChapter)
            it.remove(Keys.lastVerse)
        }
    }

    suspend fun resetDisplayPreferences() {
        context.userPreferencesStore.edit {
            it[Keys.themeMode] = AppThemeMode.DARK.name
            it[Keys.readingFont] = ReadingFont.SERIF.name
            it[Keys.fontSize] = 19f
            it[Keys.lineSpacing] = 1.62f
            it[Keys.showVerseNumbers] = true
            it[Keys.keepScreenOn] = false
            it[Keys.smoothGlassAnimations] = true
        }
    }
}
