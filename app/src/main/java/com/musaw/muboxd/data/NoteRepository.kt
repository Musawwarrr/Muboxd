package com.musaw.muboxd.data

import com.musaw.muboxd.data.db.NoteDao
import com.musaw.muboxd.data.db.NoteEntity
import com.musaw.muboxd.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoteRepository(private val dao: NoteDao) {

    fun observeNotes(): Flow<List<Note>> =
        dao.observeNotes().map { rows ->
            rows.map { Note(it.id, it.title, it.rating, it.createdAt) }
        }

    suspend fun add(title: String, rating: Int?): Long =
        dao.insert(
            NoteEntity(
                title = title.trim(),
                rating = rating?.takeIf { it in 1..10 },
                createdAt = System.currentTimeMillis(),
            ),
        )

    suspend fun remove(id: Long) = dao.delete(id)
}
