package com.musaw.muboxd.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musaw.muboxd.data.MediaRepository
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.SeasonGroup
import com.musaw.muboxd.model.WatchStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: MediaRepository,
    private val mediaId: Long,
) : ViewModel() {

    val item: StateFlow<MediaItem?> = repository.observeItem(mediaId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val seasons: StateFlow<List<SeasonGroup>> = repository.observeEpisodes(mediaId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var syncing by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    init {
        sync(force = false)
    }

    fun retry() = sync(force = true)

    fun setStatus(status: WatchStatus) {
        viewModelScope.launch { repository.setStatus(mediaId, status, System.currentTimeMillis()) }
    }

    fun setRating(rating: Int?) {
        viewModelScope.launch { repository.setRating(mediaId, rating) }
    }

    fun toggleEpisode(season: Int, episode: Int, watched: Boolean) {
        viewModelScope.launch { repository.setEpisodeWatched(mediaId, season, episode, watched) }
    }

    fun setSeason(season: Int, watched: Boolean) {
        viewModelScope.launch { repository.setSeasonWatched(mediaId, season, watched) }
    }

    fun remove(onRemoved: () -> Unit) {
        viewModelScope.launch {
            repository.remove(mediaId)
            onRemoved()
        }
    }

    private fun sync(force: Boolean) {
        viewModelScope.launch {
            syncing = true
            error = null
            runCatching {
                if (force) repository.refreshEpisodes(mediaId) else repository.ensureEpisodes(mediaId)
            }.onFailure { error = it.message ?: "Could not load episodes." }
            syncing = false
        }
    }
}
