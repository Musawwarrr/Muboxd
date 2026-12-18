package com.musaw.muboxd

import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.ReportStats
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.util.formatMinutes
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {

    @Test
    fun `minutes format under an hour`() {
        assertEquals("0 hrs 45 mins", formatMinutes(45))
        assertEquals("0m", formatMinutes(0))
    }

    @Test
    fun `minutes format whole hours`() {
        assertEquals("2 hrs 0 mins", formatMinutes(120))
    }

    @Test
    fun `minutes format hours and minutes`() {
        assertEquals("6 hrs 52 mins", formatMinutes(412))
    }

    @Test
    fun `report splits movies and tv and ignores watchlist`() {
        val items = listOf(
            movie(id = 1, minutes = 120, rating = 8, status = WatchStatus.WATCHED),
            movie(id = 2, minutes = 90, rating = 6, status = WatchStatus.WATCHED),
            movie(id = 3, minutes = 100, rating = null, status = WatchStatus.WATCHLIST),
            show(id = 4, watchedEpisodes = 3, watchedMinutes = 150, rating = 9),
        )

        val stats = ReportStats.from(items)

        assertEquals(2, stats.movieCount)
        assertEquals(210L, stats.movieMinutes)
        assertEquals(7.0, stats.movieAvgRating!!, 0.001)
        assertEquals(1, stats.showCount)
        assertEquals(3, stats.episodeCount)
        assertEquals(150L, stats.tvMinutes)
        assertEquals(1, stats.histogram.first { it.rating == 8 }.count)
        assertEquals(1, stats.histogram.first { it.rating == 9 }.count)
        assertEquals(0, stats.histogram.first { it.rating == 5 }.count)
        assertEquals(listOf(4L, 1L, 2L), stats.topRated.map { it.id })
    }

    private fun movie(
        id: Long,
        minutes: Int,
        rating: Int?,
        status: WatchStatus,
    ) = MediaItem(
        id = id,
        tmdbId = id.toInt(),
        type = MediaType.MOVIE,
        title = "Movie $id",
        year = 2020,
        overview = "",
        posterPath = null,
        backdropPath = null,
        runtimeMinutes = minutes,
        genres = emptyList(),
        status = status,
        rating = rating,
        addedAt = id,
        totalEpisodes = 0,
        watchedEpisodes = 0,
        watchedMinutes = 0,
    )

    private fun show(
        id: Long,
        watchedEpisodes: Int,
        watchedMinutes: Long,
        rating: Int?,
    ) = MediaItem(
        id = id,
        tmdbId = id.toInt(),
        type = MediaType.TV,
        title = "Show $id",
        year = 2021,
        overview = "",
        posterPath = null,
        backdropPath = null,
        runtimeMinutes = 50,
        genres = emptyList(),
        status = WatchStatus.WATCHED,
        rating = rating,
        addedAt = id,
        totalEpisodes = 10,
        watchedEpisodes = watchedEpisodes,
        watchedMinutes = watchedMinutes,
    )
}
