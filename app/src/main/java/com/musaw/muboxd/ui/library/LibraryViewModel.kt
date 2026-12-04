package com.musaw.muboxd.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musaw.muboxd.data.MediaRepository
import com.musaw.muboxd.model.MediaItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class LibraryViewModel(repository: MediaRepository) : ViewModel() {

    /** Every saved title; each tab filters this locally. */
    val items: StateFlow<List<MediaItem>> = repository.observeLibrary()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}
