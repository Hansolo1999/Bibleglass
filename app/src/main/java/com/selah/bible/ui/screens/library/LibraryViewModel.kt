package com.selah.bible.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.selah.bible.data.repository.LibraryRepository
import com.selah.bible.domain.model.BookmarkItem
import com.selah.bible.domain.model.NoteItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibraryTab(val label: String) {
    BOOKMARKS("Bookmarks"),
    NOTES("Notes")
}

data class LibraryUiState(
    val selectedTab: LibraryTab = LibraryTab.BOOKMARKS,
    val filterQuery: String = "",
    val bookmarks: List<BookmarkItem> = emptyList(),
    val notes: List<NoteItem> = emptyList(),
    val editingNote: NoteItem? = null
)

class LibraryViewModel(
    private val libraryRepository: LibraryRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(LibraryTab.BOOKMARKS)
    private val filterQuery = MutableStateFlow("")
    private val editingNote = MutableStateFlow<NoteItem?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        selectedTab,
        filterQuery,
        libraryRepository.observeBookmarks(),
        libraryRepository.observeNotes(),
        editingNote
    ) { tab, query, bookmarks, notes, editing ->
        val q = query.trim()
        val filteredBookmarks = if (q.isEmpty()) bookmarks else bookmarks.filter {
            it.referenceLabel.contains(q, ignoreCase = true) ||
                (it.versePreview?.contains(q, ignoreCase = true) == true)
        }
        val filteredNotes = if (q.isEmpty()) notes else notes.filter {
            it.referenceLabel.contains(q, ignoreCase = true) ||
                it.title.contains(q, ignoreCase = true) ||
                it.content.contains(q, ignoreCase = true)
        }

        LibraryUiState(
            selectedTab = tab,
            filterQuery = query,
            bookmarks = filteredBookmarks,
            notes = filteredNotes,
            editingNote = editing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState()
    )

    fun selectTab(tab: LibraryTab) {
        selectedTab.value = tab
    }

    fun updateFilterQuery(query: String) {
        filterQuery.value = query
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { libraryRepository.removeBookmark(id) }
    }

    fun startEditingNote(note: NoteItem) {
        editingNote.value = note
    }

    fun dismissNoteEditor() {
        editingNote.value = null
    }

    fun saveEditedNote(title: String, content: String) {
        val current = editingNote.value ?: return
        viewModelScope.launch {
            libraryRepository.saveNote(
                existingId = current.id,
                translationCode = current.translationCode,
                bookNumber = current.bookNumber,
                bookName = current.bookName,
                chapter = current.chapter,
                verse = current.verse,
                verseEnd = current.verseEnd,
                title = title,
                content = content
            )
            editingNote.value = null
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            libraryRepository.deleteNote(id)
            if (editingNote.value?.id == id) {
                editingNote.value = null
            }
        }
    }

    class Factory(
        private val libraryRepository: LibraryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LibraryViewModel(libraryRepository) as T
    }
}
