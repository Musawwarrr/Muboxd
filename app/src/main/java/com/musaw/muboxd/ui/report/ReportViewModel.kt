package com.musaw.muboxd.ui.report

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musaw.muboxd.data.MediaRepository
import com.musaw.muboxd.data.NoteDraft
import com.musaw.muboxd.data.NoteDraftStore
import com.musaw.muboxd.data.NoteRepository
import com.musaw.muboxd.model.Note
import com.musaw.muboxd.model.ReportStats
import com.musaw.muboxd.util.sanitizeRatingInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReportViewModel(
    repository: MediaRepository,
    private val noteRepository: NoteRepository,
    private val draftStore: NoteDraftStore,
) : ViewModel() {

    val stats: StateFlow<ReportStats> = repository.observeLibrary()
        .map(ReportStats::from)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReportStats.from(emptyList()),
        )

    val notes: StateFlow<List<Note>> = noteRepository.observeNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val savedDraft = draftStore.load()

    var draftTitle by mutableStateOf(savedDraft.title)
        private set

    var draftRating by mutableStateOf(savedDraft.rating)
        private set

    private var draftSaveJob: Job? = null

    fun onTitleChange(value: String) {
        draftTitle = value
        scheduleDraftSave()
    }

    fun onRatingChange(value: String) {
        val sanitized = sanitizeRatingInput(draftRating, value)
        if (sanitized == draftRating) return
        draftRating = sanitized
        scheduleDraftSave()
    }

    fun addNote() {
        val title = draftTitle.trim()
        if (title.isEmpty()) return
        val rating = draftRating.toIntOrNull()?.takeIf { it in 1..10 }
        viewModelScope.launch {
            val result = runCatching { noteRepository.add(title, rating) }
            // Clear only after the row is committed, so a process death mid-write leaves the
            // draft on disk instead of losing the note.
            if (result.isSuccess) {
                draftSaveJob?.cancel()
                draftTitle = ""
                draftRating = ""
                draftStore.save(NoteDraft("", ""))
            }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { noteRepository.remove(id) }
    }

    /** Debounced so a long title is not written to disk on every keystroke. */
    private fun scheduleDraftSave() {
        draftSaveJob?.cancel()
        draftSaveJob = viewModelScope.launch {
            delay(250)
            draftStore.save(NoteDraft(draftTitle, draftRating))
        }
    }

    override fun onCleared() {
        draftStore.save(NoteDraft(draftTitle, draftRating))
        super.onCleared()
    }
}
