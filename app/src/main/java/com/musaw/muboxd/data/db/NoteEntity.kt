package com.musaw.muboxd.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** A title the user watched offline, waiting to be looked up and added properly. */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val rating: Int?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)
