package com.musaw.muboxd.model

enum class MediaType { MOVIE, TV }

enum class WatchStatus { WATCHLIST, WATCHED }

data class MediaItem(
    val id: Long,
    val tmdbId: Int,
    val type: MediaType,
    val title: String,
    val year: Int?,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val runtimeMinutes: Int?,
    val genres: List<String>,
    val status: WatchStatus,
    val rating: Int?,
    val addedAt: Long,
    val totalEpisodes: Int,
    val watchedEpisodes: Int,
    val watchedMinutes: Long,
) {
    val isShow: Boolean get() = type == MediaType.TV

    val progress: Float
        get() = if (totalEpisodes <= 0) 0f
        else (watchedEpisodes.toFloat() / totalEpisodes).coerceIn(0f, 1f)

    val hasPartialProgress: Boolean
        get() = isShow && watchedEpisodes > 0 && watchedEpisodes < totalEpisodes
}

data class EpisodeItem(
    val seasonNumber: Int,
    val episodeNumber: Int,
    val name: String,
    val overview: String?,
    val runtimeMinutes: Int?,
    val airDate: String?,
    val stillPath: String?,
    val watched: Boolean,
)

data class SeasonGroup(
    val number: Int,
    val episodes: List<EpisodeItem>,
) {
    val watchedCount: Int get() = episodes.count { it.watched }
    val total: Int get() = episodes.size
    val allWatched: Boolean get() = episodes.isNotEmpty() && watchedCount == total
}

data class SearchResult(
    val tmdbId: Int,
    val type: MediaType,
    val title: String,
    val year: Int?,
    val overview: String,
    val posterPath: String?,
)

data class Note(
    val id: Long,
    val title: String,
    val rating: Int?,
    val createdAt: Long,
)

data class RatingBucket(val rating: Int, val count: Int)

data class ReportStats(
    val movieCount: Int,
    val movieMinutes: Long,
    val movieAvgRating: Double?,
    val showCount: Int,
    val episodeCount: Int,
    val tvMinutes: Long,
    val tvAvgRating: Double?,
    val histogram: List<RatingBucket>,
    val topRated: List<MediaItem> = emptyList(),
) {
    companion object {
        fun from(items: List<MediaItem>): ReportStats {
            val watched = items.filter { it.status == WatchStatus.WATCHED }
            val movies = watched.filter { it.type == MediaType.MOVIE }
            val shows = watched.filter { it.type == MediaType.TV }
            return ReportStats(
                movieCount = movies.size,
                movieMinutes = movies.sumOf { (it.runtimeMinutes ?: 0).toLong() },
                movieAvgRating = movies.mapNotNull { it.rating }.averageOrNull(),
                showCount = shows.size,
                episodeCount = shows.sumOf { it.watchedEpisodes },
                tvMinutes = shows.sumOf { it.watchedMinutes },
                tvAvgRating = shows.mapNotNull { it.rating }.averageOrNull(),
                histogram = (1..10).map { r -> RatingBucket(r, watched.count { it.rating == r }) },
                topRated = watched.filter { it.rating != null }.sortedByDescending { it.rating },
            )
        }

        private fun List<Int>.averageOrNull(): Double? =
            if (isEmpty()) null else sumOf { it }.toDouble() / size
    }
}
