package com.musaw.muboxd.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "media",
    indices = [
        Index(value = ["tmdb_id", "media_type"], unique = true),
        Index(value = ["media_type", "status", "added_at"]),
    ],
)
data class MediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "tmdb_id") val tmdbId: Int,
    @ColumnInfo(name = "media_type") val mediaType: String,
    val title: String,
    @ColumnInfo(name = "original_title") val originalTitle: String?,
    val year: Int?,
    val overview: String,
    @ColumnInfo(name = "poster_path") val posterPath: String?,
    @ColumnInfo(name = "backdrop_path") val backdropPath: String?,
    @ColumnInfo(name = "runtime_minutes") val runtimeMinutes: Int?,
    val genres: String,
    val status: String,
    val rating: Int?,
    @ColumnInfo(name = "added_at") val addedAt: Long,
    @ColumnInfo(name = "total_episodes") val totalEpisodes: Int,
)
