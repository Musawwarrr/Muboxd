package com.musaw.muboxd.data

import com.musaw.muboxd.data.db.EpisodeEntity
import com.musaw.muboxd.data.db.LibraryRow
import com.musaw.muboxd.data.db.MediaDao
import com.musaw.muboxd.data.db.MediaEntity
import com.musaw.muboxd.data.remote.TmdbApi
import com.musaw.muboxd.model.EpisodeItem
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.SearchResult
import com.musaw.muboxd.model.SeasonGroup
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.util.yearOf
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class TmdbException(message: String, cause: Throwable? = null) : Exception(message, cause)

class MediaRepository(
    private val dao: MediaDao,
    private val api: TmdbApi,
) {

    fun observeLibrary(): Flow<List<MediaItem>> =
        dao.observeLibrary().map { rows -> rows.map { it.toDomain() } }

    fun observeItem(id: Long): Flow<MediaItem?> =
        dao.observeItem(id).map { it?.toDomain() }

    fun observeEpisodes(mediaId: Long): Flow<List<SeasonGroup>> =
        dao.observeEpisodes(mediaId).map { episodes ->
            episodes
                .groupBy { it.seasonNumber }
                .toSortedMap()
                .map { (season, list) -> SeasonGroup(season, list.map { it.toDomain() }) }
        }

    suspend fun search(query: String): List<SearchResult> = tmdb {
        api.searchMulti(query.trim()).results.mapNotNull { result ->
            val type = when (result.mediaType) {
                "movie" -> MediaType.MOVIE
                "tv" -> MediaType.TV
                else -> return@mapNotNull null
            }
            val title = (if (type == MediaType.MOVIE) result.title else result.name)
                ?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val date = if (type == MediaType.MOVIE) result.releaseDate else result.firstAirDate
            SearchResult(
                tmdbId = result.id,
                type = type,
                title = title,
                year = yearOf(date),
                overview = result.overview.orEmpty(),
                posterPath = result.posterPath,
            )
        }
    }

    /** Returns the id of the library row. Adds it to the watchlist if it is new. */
    suspend fun add(tmdbId: Int, type: MediaType, status: WatchStatus): Long {
        dao.findByTmdb(tmdbId, type.name)?.let { existing ->
            dao.setStatus(existing.id, status.name, System.currentTimeMillis())
            return existing.id
        }

        val entity = when (type) {
            MediaType.MOVIE -> {
                val movie = tmdb { api.movie(tmdbId) }
                MediaEntity(
                    tmdbId = movie.id,
                    mediaType = type.name,
                    title = movie.title,
                    originalTitle = movie.originalTitle,
                    year = yearOf(movie.releaseDate),
                    overview = movie.overview.orEmpty(),
                    posterPath = movie.posterPath,
                    backdropPath = movie.backdropPath,
                    runtimeMinutes = movie.runtime,
                    genres = movie.genres.joinToString(", ") { it.name },
                    status = status.name,
                    rating = null,
                    addedAt = System.currentTimeMillis(),
                    totalEpisodes = 0,
                )
            }

            MediaType.TV -> {
                val show = tmdb { api.show(tmdbId) }
                MediaEntity(
                    tmdbId = show.id,
                    mediaType = type.name,
                    title = show.name,
                    originalTitle = show.originalName,
                    year = yearOf(show.firstAirDate),
                    overview = show.overview.orEmpty(),
                    posterPath = show.posterPath,
                    backdropPath = show.backdropPath,
                    runtimeMinutes = show.episodeRunTime.firstOrNull(),
                    genres = show.genres.joinToString(", ") { it.name },
                    status = status.name,
                    rating = null,
                    addedAt = System.currentTimeMillis(),
                    totalEpisodes = show.numberOfEpisodes,
                )
            }
        }
        return dao.insertMedia(entity)
    }

    suspend fun setStatus(id: Long, status: WatchStatus, added_at: Long ) = dao.setStatus(id, status.name, added_at)

    suspend fun setRating(id: Long, rating: Int?) {
        dao.setRating(id, rating?.coerceIn(1, 10))
    }

    suspend fun remove(id: Long) = dao.deleteMedia(id)

    /**
     * Seasons and episodes are pulled the first time a show is opened, not when it is
     * added, so adding a dozen shows costs a dozen requests instead of a hundred.
     */
    suspend fun ensureEpisodes(mediaId: Long) {
        val media = dao.findMedia(mediaId) ?: return
        if (media.mediaType != MediaType.TV.name) return
        if (dao.episodeCount(mediaId) > 0) return
        refreshEpisodes(mediaId)
    }

    suspend fun refreshEpisodes(mediaId: Long) {
        val media = dao.findMedia(mediaId) ?: return
        if (media.mediaType != MediaType.TV.name) return

        val show = tmdb { api.show(media.tmdbId) }
        val averageRuntime = show.episodeRunTime.firstOrNull()
        val watchedKeys = dao.watchedEpisodeKeys(mediaId).toHashSet()

        val episodes = buildList {
            show.seasons
                .filter { it.seasonNumber > 0 }
                .sortedBy { it.seasonNumber }
                .forEach { season ->
                    val detail = tmdb { api.season(media.tmdbId, season.seasonNumber) }
                    detail.episodes.forEach { episode ->
                        add(
                            EpisodeEntity(
                                mediaId = mediaId,
                                seasonNumber = season.seasonNumber,
                                episodeNumber = episode.episodeNumber,
                                name = episode.name?.takeIf { it.isNotBlank() }
                                    ?: "Episode ${episode.episodeNumber}",
                                overview = episode.overview,
                                runtimeMinutes = episode.runtime ?: averageRuntime,
                                airDate = episode.airDate,
                                stillPath = episode.stillPath,
                                watched = "${season.seasonNumber}:${episode.episodeNumber}" in watchedKeys,
                            ),
                        )
                    }
                }
        }

        dao.replaceEpisodes(mediaId, episodes)
        dao.updateShowMeta(
            id = mediaId,
            totalEpisodes = if (show.numberOfEpisodes > 0) show.numberOfEpisodes else episodes.size,
            runtimeMinutes = averageRuntime,
            posterPath = show.posterPath ?: media.posterPath,
            backdropPath = show.backdropPath ?: media.backdropPath,
            overview = show.overview ?: media.overview,
            genres = show.genres.joinToString(", ") { it.name }.ifBlank { media.genres },
        )
    }

    suspend fun setEpisodeWatched(mediaId: Long, season: Int, episode: Int, watched: Boolean) {
        dao.setEpisodeWatched(mediaId, season, episode, watched)
        promoteIfComplete(mediaId)
    }

    suspend fun setSeasonWatched(mediaId: Long, season: Int, watched: Boolean) {
        dao.setSeasonWatched(mediaId, season, watched)
        promoteIfComplete(mediaId)
    }

    /** One-way: finishing every episode moves the show to Watched, never back. */
    private suspend fun promoteIfComplete(mediaId: Long) {
        val total = dao.episodeCount(mediaId)
        if (total <= 0) return
        if (dao.watchedEpisodeCount(mediaId) >= total) {
            dao.setStatus(mediaId, WatchStatus.WATCHED.name, System.currentTimeMillis())
        }
    }

    private suspend fun <T> tmdb(block: suspend () -> T): T = try {
        block()
    } catch (e: HttpException) {
        throw TmdbException(
            when (e.code()) {
                401 -> "TMDB rejected the credential. Check TMDB_TOKEN in local.properties and rebuild."
                404 -> "TMDB has no record of that title."
                429 -> "TMDB rate limit reached. Try again in a few seconds."
                else -> "TMDB returned HTTP ${e.code()}."
            },
            e,
        )
    } catch (e: IOException) {
        throw TmdbException("No connection. This action needs the internet.", e)
    }

    private fun LibraryRow.toDomain(): MediaItem {
        val media = this.media
        return MediaItem(
            id = media.id,
            tmdbId = media.tmdbId,
            type = if (media.mediaType == MediaType.TV.name) MediaType.TV else MediaType.MOVIE,
            title = media.title,
            year = media.year,
            overview = media.overview,
            posterPath = media.posterPath,
            backdropPath = media.backdropPath,
            runtimeMinutes = media.runtimeMinutes,
            genres = media.genres.split(", ").filter { it.isNotBlank() },
            status = if (media.status == WatchStatus.WATCHED.name) WatchStatus.WATCHED else WatchStatus.WATCHLIST,
            rating = media.rating,
            addedAt = media.addedAt,
            totalEpisodes = media.totalEpisodes,
            watchedEpisodes = watchedEpisodes,
            watchedMinutes = watchedMinutes,
        )
    }

    private fun EpisodeEntity.toDomain(): EpisodeItem = EpisodeItem(
        seasonNumber = seasonNumber,
        episodeNumber = episodeNumber,
        name = name,
        overview = overview,
        runtimeMinutes = runtimeMinutes,
        airDate = airDate,
        stillPath = stillPath,
        watched = watched,
    )
}
