package com.musaw.muboxd.data.db

import androidx.room.Embedded

/**
 * A media row joined with its live episode progress, so the grids and the report
 * can render without a second round-trip to the database.
 */
data class LibraryRow(
    @Embedded val media: MediaEntity,
    val watchedEpisodes: Int,
    val watchedMinutes: Long,
)
