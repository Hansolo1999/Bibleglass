package com.selah.bible.ui.screens.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.selah.bible.data.repository.BibleRepository
import com.selah.bible.data.repository.PreferencesRepository
import com.selah.bible.domain.model.AppThemeMode
import com.selah.bible.domain.model.ImportResult
import com.selah.bible.domain.model.ReadingFont
import com.selah.bible.domain.model.Translation
import com.selah.bible.domain.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val translations: List<Translation> = emptyList(),
    val isImporting: Boolean = false,
    val lastImportMessage: String? = null,
    val lastImportError: String? = null
)

class SettingsViewModel(
    private val bibleRepository: BibleRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val isImporting = MutableStateFlow(false)
    private val lastImportMessage = MutableStateFlow<String?>(null)
    private val lastImportError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferencesFlow,
        bibleRepository.observeTranslations(),
        isImporting,
        lastImportMessage,
        lastImportError
    ) { prefs, translations, importing, msg, err ->
        SettingsUiState(
            preferences = prefs,
            translations = translations,
            isImporting = importing,
            lastImportMessage = msg,
            lastImportError = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setReadingFont(font: ReadingFont) {
        viewModelScope.launch { preferencesRepository.setReadingFont(font) }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch { preferencesRepository.setFontSize(sizeSp) }
    }

    fun setLineSpacing(multiplier: Float) {
        viewModelScope.launch { preferencesRepository.setLineSpacing(multiplier) }
    }

    fun setShowVerseNumbers(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowVerseNumbers(show) }
    }

    fun setKeepScreenOn(keepOn: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeepScreenOn(keepOn) }
    }

    fun setSmoothGlassAnimations(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSmoothGlassAnimations(enabled) }
    }

    fun selectTranslation(translationId: Long) {
        viewModelScope.launch {
            bibleRepository.setDefaultTranslation(translationId)
            preferencesRepository.setActiveTranslationId(translationId)
        }
    }

    fun deleteTranslation(translationId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            bibleRepository.deleteTranslation(translationId)
            if (uiState.value.preferences.activeTranslationId == translationId) {
                preferencesRepository.setActiveTranslationId(null)
            }
            onDone()
        }
    }

    fun importTranslation(uri: Uri, onFeedback: (String) -> Unit) {
        if (isImporting.value) return
        viewModelScope.launch {
            isImporting.value = true
            lastImportMessage.value = null
            lastImportError.value = null

            when (val result = bibleRepository.importTranslation(uri)) {
                is ImportResult.Success -> {
                    preferencesRepository.setActiveTranslationId(result.translationId)
                    val message = "Imported ${result.name} (${result.bookCount} books, ${result.verseCount} verses)"
                    lastImportMessage.value = message
                    onFeedback(message)
                }
                is ImportResult.Failure -> {
                    lastImportError.value = result.message
                    onFeedback(result.message)
                }
            }
            isImporting.value = false
        }
    }

    fun clearImportStatus() {
        lastImportMessage.value = null
        lastImportError.value = null
    }

    fun clearReadingHistory(onDone: () -> Unit) {
        viewModelScope.launch {
            bibleRepository.clearReadingHistory()
            preferencesRepository.clearLastRead()
            onDone()
        }
    }

    fun clearRecentSearches(onDone: () -> Unit) {
        viewModelScope.launch {
            bibleRepository.clearRecentSearches()
            onDone()
        }
    }

    fun resetDisplayPreferences(onDone: () -> Unit) {
        viewModelScope.launch {
            preferencesRepository.resetDisplayPreferences()
            onDone()
        }
    }

    class Factory(
        private val bibleRepository: BibleRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(bibleRepository, preferencesRepository) as T
    }
}
