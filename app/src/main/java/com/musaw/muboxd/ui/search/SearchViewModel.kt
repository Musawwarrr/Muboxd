package com.musaw.muboxd.ui.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musaw.muboxd.data.MediaRepository
import com.musaw.muboxd.model.SearchResult
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.util.libraryKey
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SearchFilter(val label: String) {
    ALL("All"),
    MOVIES("Movies"),
    TV("TV"),
}

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: MediaRepository,
    initialQuery: String = "",
    /** Set when arriving from an offline note, so the rating is not lost on the way. */
    val noteRating: Int? = null,
) : ViewModel() {

    private val _query = MutableStateFlow(initialQuery)
    val query: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow<List<SearchResult>>(emptyList())
    val results: StateFlow<List<SearchResult>> = _results.asStateFlow()

    var filter by mutableStateOf(SearchFilter.ALL)
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    /** "MOVIE:603" style keys for everything already saved, so rows can show a tick. */
    val libraryKeys: StateFlow<Set<String>> = repository.observeLibrary()
        .map { items -> items.map { libraryKey(it.tmdbId, it.type.name) }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch {
            _query
                .debounce(350)
                .distinctUntilChanged()
                .collectLatest { raw ->
                    val text = raw.trim()
                    if (text.length < 2) {
                        _results.value = emptyList()
                        loading = false
                        error = null
                        return@collectLatest
                    }
                    loading = true
                    error = null
                    runCatching { repository.search(text) }
                        .onSuccess { _results.value = it }
                        .onFailure {
                            _results.value = emptyList()
                            error = it.message ?: "Search failed."
                        }
                    loading = false
                }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onFilterChange(value: SearchFilter) {
        filter = value
    }

    fun save(result: SearchResult, status: WatchStatus) {
        viewModelScope.launch {
            runCatching { repository.add(result.tmdbId, result.type, status) }
                .onFailure { error = it.message ?: "Could not save that title." }
        }
    }
}
