package com.selah.bible.ui.screens.bible

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.selah.bible.data.repository.BibleRepository
import com.selah.bible.data.repository.LibraryRepository
import com.selah.bible.data.repository.PreferencesRepository
import com.selah.bible.domain.model.Book
import com.selah.bible.domain.model.ChapterContent
import com.selah.bible.domain.model.Testament
import com.selah.bible.domain.model.Translation
import com.selah.bible.domain.model.Verse
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BibleUiState(
    val isLoading: Boolean = true,
    val translations: List<Translation> = emptyList(),
    val activeTranslation: Translation? = null,
    val books: List<Book> = emptyList(),
    val chapterContent: ChapterContent? = null,
    val selectedVerses: Set<Int> = emptySet(),
    val highlightedVerse: Int? = null,
    val pickerOpen: Boolean = false,
    val pickerTestament: Testament = Testament.OLD,
    val showTypographySheet: Boolean = false
) {
    val hasTranslations: Boolean get() = translations.isNotEmpty()
    val hasSelection: Boolean get() = selectedVerses.isNotEmpty()
}

class BibleViewModel(
    private val bibleRepository: BibleRepository,
    private val libraryRepository: LibraryRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BibleUiState())
    val uiState: StateFlow<BibleUiState> = _uiState.asStateFlow()

    private val currentTarget = MutableStateFlow<Pair<Int, Int>?>(null) // (bookNumber, chapter)
    private var chapterJob: Job? = null
    private var lastObservedTranslationId: Long? = null

    init {
        viewModelScope.launch {
            combine(
                bibleRepository.observeTranslations(),
                preferencesRepository.preferencesFlow
            ) { translations, prefs ->
                translations to prefs
            }.collect { (translations, prefs) ->
                val active = translations.firstOrNull { it.id == prefs.activeTranslationId }
                    ?: translations.firstOrNull { it.isDefault }
                    ?: translations.firstOrNull()

                if (active == null) {
                    chapterJob?.cancel()
                    lastObservedTranslationId = null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            translations = emptyList(),
                            activeTranslation = null,
                            books = emptyList(),
                            chapterContent = null,
                            selectedVerses = emptySet()
                        )
                    }
                    return@collect
                }

                val books = bibleRepository.getBooks(active.id)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        translations = translations,
                        activeTranslation = active,
                        books = books
                    )
                }

                val target = currentTarget.value
                val shouldReload = lastObservedTranslationId != active.id ||
                    chapterJob == null ||
                    target == null ||
                    books.none { it.bookNumber == target.first }

                if (shouldReload && books.isNotEmpty()) {
                    val fallbackBook = prefs.lastBookNumber
                        ?.let { num -> books.firstOrNull { it.bookNumber == num } }
                        ?: books.first()
                    val fallbackChapter = (prefs.lastChapter ?: 1)
                        .coerceIn(1, fallbackBook.chapterCount.coerceAtLeast(1))
                    openChapterInternal(active, fallbackBook.bookNumber, fallbackChapter, highlightVerse = null)
                }
            }
        }
    }

    fun openChapter(bookNumber: Int, chapter: Int, highlightVerse: Int? = null) {
        val active = _uiState.value.activeTranslation
        if (active != null) {
            openChapterInternal(active, bookNumber, chapter, highlightVerse)
        } else {
            // Queue target for when DB finishes loading
            currentTarget.value = bookNumber to chapter
            _uiState.update { it.copy(highlightedVerse = highlightVerse) }
        }
    }

    private fun openChapterInternal(
        translation: Translation,
        bookNumber: Int,
        chapter: Int,
        highlightVerse: Int?
    ) {
        lastObservedTranslationId = translation.id
        currentTarget.value = bookNumber to chapter
        _uiState.update {
            it.copy(
                selectedVerses = emptySet(),
                highlightedVerse = highlightVerse,
                pickerOpen = false
            )
        }

        chapterJob?.cancel()
        chapterJob = viewModelScope.launch {
            bibleRepository.observeChapterContent(translation, bookNumber, chapter).collect { content ->
                if (content != null) {
                    _uiState.update { it.copy(chapterContent = content, isLoading = false) }
                    val recordedVerse = highlightVerse ?: 1
                    bibleRepository.recordChapterOpen(
                        translationId = translation.id,
                        bookNumber = content.book.bookNumber,
                        bookName = content.book.name,
                        chapter = content.chapter,
                        verse = recordedVerse
                    )
                    preferencesRepository.setLastRead(
                        translationId = translation.id,
                        bookNumber = content.book.bookNumber,
                        bookName = content.book.name,
                        chapter = content.chapter,
                        verse = recordedVerse
                    )
                }
            }
        }
    }

    fun goToPreviousChapter() {
        val target = _uiState.value.chapterContent?.previousTarget ?: return
        openChapter(target.bookNumber, target.chapter)
    }

    fun goToNextChapter() {
        val target = _uiState.value.chapterContent?.nextTarget ?: return
        openChapter(target.bookNumber, target.chapter)
    }

    fun toggleVerseSelection(verseNumber: Int) {
        _uiState.update { state ->
            val updated = state.selectedVerses.toMutableSet()
            if (!updated.add(verseNumber)) updated.remove(verseNumber)
            state.copy(selectedVerses = updated, highlightedVerse = null)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedVerses = emptySet()) }
    }

    fun openPicker(testament: Testament? = null) {
        _uiState.update { state ->
            val defaultTestament = testament
                ?: state.chapterContent?.book?.testament
                ?: state.books.firstOrNull()?.testament
                ?: Testament.OLD
            state.copy(pickerOpen = true, pickerTestament = defaultTestament)
        }
    }

    fun closePicker() {
        _uiState.update { it.copy(pickerOpen = false) }
    }

    fun setPickerTestament(testament: Testament) {
        _uiState.update { it.copy(pickerTestament = testament) }
    }

    fun toggleTypographySheet(open: Boolean) {
        _uiState.update { it.copy(showTypographySheet = open) }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch { preferencesRepository.setFontSize(sizeSp) }
    }

    fun setLineSpacing(multiplier: Float) {
        viewModelScope.launch { preferencesRepository.setLineSpacing(multiplier) }
    }

    fun selectedVersesOrdered(): List<Verse> {
        val content = _uiState.value.chapterContent ?: return emptyList()
        val selected = _uiState.value.selectedVerses
        return content.verses.filter { it.verse in selected }.sortedBy { it.verse }
    }

    fun formatSelectedTextForCopyOrShare(): String {
        val content = _uiState.value.chapterContent ?: return ""
        val selected = selectedVersesOrdered()
        if (selected.isEmpty()) return ""
        val numbersLabel = formatVerseRangeLabel(selected.map { it.verse })
        val body = selected.joinToString(" ") { "${it.verse} ${it.text}" }
        return "\"$body\"\n— ${content.book.name} ${content.chapter}:$numbersLabel (${content.translation.code})"
    }

    fun selectedReferenceLabel(): String {
        val content = _uiState.value.chapterContent ?: return ""
        val selected = _uiState.value.selectedVerses.sorted()
        if (selected.isEmpty()) return ""
        return "${content.book.name} ${content.chapter}:${formatVerseRangeLabel(selected)}"
    }

    fun bookmarkSelectedVerses(onDone: (String) -> Unit) {
        val content = _uiState.value.chapterContent ?: return
        val selected = selectedVersesOrdered()
        if (selected.isEmpty()) return
        viewModelScope.launch {
            if (selected.size == 1) {
                val v = selected.first()
                val added = libraryRepository.toggleBookmark(
                    translationCode = content.translation.code,
                    bookNumber = content.book.bookNumber,
                    bookName = content.book.name,
                    chapter = content.chapter,
                    verse = v.verse,
                    versePreview = v.text
                )
                onDone(if (added) "Bookmark saved" else "Bookmark removed")
            } else {
                selected.forEach { v ->
                    libraryRepository.addBookmarkIfMissing(
                        translationCode = content.translation.code,
                        bookNumber = content.book.bookNumber,
                        bookName = content.book.name,
                        chapter = content.chapter,
                        verse = v.verse,
                        versePreview = v.text
                    )
                }
                onDone("${selected.size} verses bookmarked")
            }
            clearSelection()
        }
    }

    fun saveNoteForSelection(title: String, noteBody: String, onDone: () -> Unit) {
        val content = _uiState.value.chapterContent ?: return
        val selected = _uiState.value.selectedVerses.sorted()
        if (selected.isEmpty()) return
        viewModelScope.launch {
            libraryRepository.saveNote(
                translationCode = content.translation.code,
                bookNumber = content.book.bookNumber,
                bookName = content.book.name,
                chapter = content.chapter,
                verse = selected.first(),
                verseEnd = selected.last().takeIf { it > selected.first() },
                title = title,
                content = noteBody
            )
            clearSelection()
            onDone()
        }
    }

    fun clearHighlight() {
        _uiState.update { it.copy(highlightedVerse = null) }
    }

    private fun formatVerseRangeLabel(sortedVerses: List<Int>): String {
        if (sortedVerses.isEmpty()) return ""
        val parts = mutableListOf<String>()
        var start = sortedVerses.first()
        var prev = start
        for (i in 1 until sortedVerses.size) {
            val curr = sortedVerses[i]
            if (curr == prev + 1) {
                prev = curr
            } else {
                parts.add(if (start == prev) "$start" else "$start–$prev")
                start = curr
                prev = curr
            }
        }
        parts.add(if (start == prev) "$start" else "$start–$prev")
        return parts.joinToString(", ")
    }

    class Factory(
        private val bibleRepository: BibleRepository,
        private val libraryRepository: LibraryRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            BibleViewModel(bibleRepository, libraryRepository, preferencesRepository) as T
    }
}
