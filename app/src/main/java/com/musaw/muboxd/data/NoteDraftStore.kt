package com.musaw.muboxd.data

import android.content.Context

data class NoteDraft(val title: String, val rating: String)

/**
 * The half-written note lives in SharedPreferences rather than Room: it is throwaway UI state,
 * and keeping it out of the database means nothing can be lost to a failed write while typing.
 * Committed notes are in [NoteRepository].
 */
class NoteDraftStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("note_draft", Context.MODE_PRIVATE)

    fun load(): NoteDraft = NoteDraft(
        title = prefs.getString(KEY_TITLE, "").orEmpty(),
        rating = prefs.getString(KEY_RATING, "").orEmpty(),
    )

    fun save(draft: NoteDraft) {
        prefs.edit()
            .putString(KEY_TITLE, draft.title)
            .putString(KEY_RATING, draft.rating)
            .apply()
    }

    private companion object {
        const val KEY_TITLE = "title"
        const val KEY_RATING = "rating"
    }
}
