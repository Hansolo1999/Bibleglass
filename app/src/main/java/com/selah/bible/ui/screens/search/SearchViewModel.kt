package com.selah.bible.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.selah.bible.data.repository.BibleRepository
import com.selah.bible.data.repository.PreferencesRepository
import com.selah.bible.domain.model.SearchResultItem
import com.selah.bible.domain.model.Testament
import com.selah.bible.domain.model.Translation
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val testamentFilter: Testament? = null,
    val activeTranslation: Translation? = null,
    val hasTranslations: Boolean = false,
    val isSearching: Boolean = false,
    val hasExecutedSearch: Boolean = false,
    val results: List<SearchResultItem> = emptyList(),
    val recentSearches: List<String> = emptyList()
)

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val bibleRepository: BibleRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private val filterFlow = MutableStateFlow<Testament?>(null)

    init {
        viewModelScope.launch {
            combine(
                bibleRepository.observeTranslations(),
                preferencesRepository.preferencesFlow,
                bibleRepository.observeRecentSearches(limit = 8)
            ) { translations, prefs, recent ->
                val active = translations.firstOrNull { it.id == prefs.activeTranslationId }
                    ?: translations.firstOrNull { it.isDefault }
                    ?: translations.firstOrNull()
                Triple(translations.isNotEmpty(), active, recent)
            }.collect { (hasTranslations, active, recent) ->
                _uiState.update {
                    it.copy(
                        hasTranslations = hasTranslations,
                        activeTranslation = active,
                        recentSearches = recent
                    )
                }
            }
        }

        viewModelScope.launch {
            combine(
                queryFlow.debounce(260).distinctUntilChanged(),
                filterFlow
            ) { q, filter -> q to filter }
                .collect { (q, filter) ->
                    executeSearch(q, filter, persistRecent = false)
                }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        queryFlow.value = newQuery
        if (newQuery.isBlank()) {
            _uiState.update {
                it.copy(
                    isSearching = false,
                    hasExecutedSearch = false,
                    results = emptyList()
                )
            }
        }
    }

    fun onFilterChange(testament: Testament?) {
        _uiState.update { it.copy(testamentFilter = testament) }
        filterFlow.value = testament
    }

    fun submitSearch() {
        val currentQuery = _uiState.value.query.trim()
        if (currentQuery.isEmpty()) return
        viewModelScope.launch {
            executeSearch(currentQuery, _uiState.value.testamentFilter, persistRecent = true)
        }
    }

    fun useRecentSearch(query: String) {
        _uiState.update { it.copy(query = query) }
        queryFlow.value = query
        viewModelScope.launch {
            executeSearch(query, _uiState.value.testamentFilter, persistRecent = true)
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { bibleRepository.removeRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { bibleRepository.clearRecentSearches() }
    }

    fun clearQuery() {
        onQueryChange("")
    }

    private suspend fun executeSearch(
        rawQuery: String,
        filter: Testament?,
        persistRecent: Boolean
    ) {
        val cleaned = rawQuery.trim()
        val active = _uiState.value.activeTranslation
        if (cleaned.isEmpty() || active == null) {
            _uiState.update {
                it.copy(isSearching = false, hasExecutedSearch = false, results = emptyList())
            }
            return
        }

        _uiState.update { it.copy(isSearching = true) }
        val results = bibleRepository.search(active, cleaned, filter)
        if (persistRecent) {
            bibleRepository.saveRecentSearch(cleaned)
        }
        _uiState.update {
            it.copy(
                isSearching = false,
                hasExecutedSearch = true,
                results = results
            )
        }
    }

    class Factory(
        private val bibleRepository: BibleRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SearchViewModel(bibleRepository, preferencesRepository) as T
    }
}
