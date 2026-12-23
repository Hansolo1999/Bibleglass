package com.selah.bible.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.selah.bible.data.repository.BibleRepository
import com.selah.bible.data.repository.LibraryRepository
import com.selah.bible.data.repository.PreferencesRepository
import com.selah.bible.domain.model.DailyVerse
import com.selah.bible.domain.model.ReadingHistoryItem
import com.selah.bible.domain.model.Translation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HomeUiState(
    val isLoading: Boolean = true,
    val greeting: String = "Peace be with you",
    val formattedDate: String = "",
    val activeTranslation: Translation? = null,
    val dailyVerse: DailyVerse? = null,
    val continueReading: ReadingHistoryItem? = null,
    val recentChapters: List<ReadingHistoryItem> = emptyList(),
    val bookmarkCount: Int = 0,
    val noteCount: Int = 0,
    val hasTranslations: Boolean = false
)

class HomeViewModel(
    private val bibleRepository: BibleRepository,
    private val libraryRepository: LibraryRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val dailyVerseState = MutableStateFlow<DailyVerse?>(null)

    private val baseStateFlow = combine(
        bibleRepository.observeTranslations(),
        preferencesRepository.preferencesFlow,
        bibleRepository.observeRecentHistory(limit = 6),
        libraryRepository.observeBookmarks(),
        libraryRepository.observeNotes()
    ) { translations, prefs, recent, bookmarks, notes ->
        val active = translations.firstOrNull { it.id == prefs.activeTranslationId }
            ?: translations.firstOrNull { it.isDefault }
            ?: translations.firstOrNull()

        val continueItem = recent.firstOrNull() ?: if (
            active != null && prefs.lastBookNumber != null && prefs.lastBookName != null && prefs.lastChapter != null
        ) {
            ReadingHistoryItem(
                id = -1L,
                translationId = active.id,
                bookNumber = prefs.lastBookNumber,
                bookName = prefs.lastBookName,
                chapter = prefs.lastChapter,
                verse = prefs.lastVerse ?: 1,
                openedAt = 0L
            )
        } else {
            null
        }

        val greeting = when (LocalTime.now().hour) {
            in 4..11 -> "Quiet Morning"
            in 12..16 -> "Midday Pause"
            in 17..20 -> "Peaceful Evening"
            else -> "Still Night"
        }

        val formattedDate = LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))

        HomeUiState(
            isLoading = false,
            greeting = greeting,
            formattedDate = formattedDate,
            activeTranslation = active,
            dailyVerse = dailyVerseState.value?.takeIf { it.translationCode == active?.code },
            continueReading = continueItem,
            recentChapters = recent,
            bookmarkCount = bookmarks.size,
            noteCount = notes.size,
            hasTranslations = translations.isNotEmpty()
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(baseStateFlow, dailyVerseState) { base, daily ->
        base.copy(dailyVerse = daily?.takeIf { it.translationCode == base.activeTranslation?.code })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    init {
        viewModelScope.launch {
            combine(
                bibleRepository.observeTranslations(),
                preferencesRepository.preferencesFlow
            ) { translations, prefs ->
                translations.firstOrNull { it.id == prefs.activeTranslationId }
                    ?: translations.firstOrNull { it.isDefault }
                    ?: translations.firstOrNull()
            }.collect { active ->
                dailyVerseState.value = active?.let { bibleRepository.getDailyVerse(it) }
            }
        }
    }

    fun toggleDailyVerseBookmark() {
        val daily = uiState.value.dailyVerse ?: return
        viewModelScope.launch {
            libraryRepository.toggleBookmark(
                translationCode = daily.translationCode,
                bookNumber = daily.verse.bookNumber,
                bookName = daily.bookName,
                chapter = daily.verse.chapter,
                verse = daily.verse.verse,
                versePreview = daily.verse.text
            )
        }
    }

    class Factory(
        private val bibleRepository: BibleRepository,
        private val libraryRepository: LibraryRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(bibleRepository, libraryRepository, preferencesRepository) as T
    }
}
