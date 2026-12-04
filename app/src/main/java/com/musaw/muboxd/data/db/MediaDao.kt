package com.musaw.muboxd.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock

@Dao
abstract class MediaDao {

    @Query(
        """
        SELECT m.*,
               (SELECT COUNT(*) FROM episodes e WHERE e.media_id = m.id AND e.watched = 1) AS watchedEpisodes,
               (SELECT COALESCE(SUM(COALESCE(e.runtime_minutes, m.runtime_minutes, 0)), 0)
                  FROM episodes e WHERE e.media_id = m.id AND e.watched = 1) AS watchedMinutes
        FROM media m
        ORDER BY m.added_at DESC
        """,
    )
    abstract fun observeLibrary(): Flow<List<LibraryRow>>

    @Query(
        """
        SELECT m.*,
               (SELECT COUNT(*) FROM episodes e WHERE e.media_id = m.id AND e.watched = 1) AS watchedEpisodes,
               (SELECT COALESCE(SUM(COALESCE(e.runtime_minutes, m.runtime_minutes, 0)), 0)
                  FROM episodes e WHERE e.media_id = m.id AND e.watched = 1) AS watchedMinutes
        FROM media m
        WHERE m.id = :id
        """,
    )
    abstract fun observeItem(id: Long): Flow<LibraryRow?>

    @Query("SELECT * FROM media WHERE tmdb_id = :tmdbId AND media_type = :type LIMIT 1")
    abstract suspend fun findByTmdb(tmdbId: Int, type: String): MediaEntity?

    @Query("SELECT * FROM media WHERE id = :id")
    abstract suspend fun findMedia(id: Long): MediaEntity?

    @Insert
    abstract suspend fun insertMedia(media: MediaEntity): Long

    @Query("UPDATE media SET status = :status, added_at = :added_at WHERE id = :id")
    abstract suspend fun setStatus(id: Long, status: String, added_at: Long)

    @Query("UPDATE media SET rating = :rating WHERE id = :id")
    abstract suspend fun setRating(id: Long, rating: Int?)

    @Query("DELETE FROM media WHERE id = :id")
    abstract suspend fun deleteMedia(id: Long)

    @Query(
        """
        UPDATE media
        SET total_episodes = :totalEpisodes,
            runtime_minutes = :runtimeMinutes,
            poster_path = :posterPath,
            backdrop_path = :backdropPath,
            overview = :overview,
            genres = :genres
        WHERE id = :id
        """,
    )
    abstract suspend fun updateShowMeta(
        id: Long,
        totalEpisodes: Int,
        runtimeMinutes: Int?,
        posterPath: String?,
        backdropPath: String?,
        overview: String,
        genres: String,
    )

    @Query("SELECT * FROM episodes WHERE media_id = :mediaId ORDER BY season_number, episode_number")
    abstract fun observeEpisodes(mediaId: Long): Flow<List<EpisodeEntity>>

    @Query("SELECT COUNT(*) FROM episodes WHERE media_id = :mediaId")
    abstract suspend fun episodeCount(mediaId: Long): Int

    @Query("SELECT COUNT(*) FROM episodes WHERE media_id = :mediaId AND watched = 1")
    abstract suspend fun watchedEpisodeCount(mediaId: Long): Int

    @Query("SELECT season_number || ':' || episode_number FROM episodes WHERE media_id = :mediaId AND watched = 1")
    abstract suspend fun watchedEpisodeKeys(mediaId: Long): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Query("DELETE FROM episodes WHERE media_id = :mediaId")
    abstract suspend fun deleteEpisodes(mediaId: Long)

    @Query(
        "UPDATE episodes SET watched = :watched " +
            "WHERE media_id = :mediaId AND season_number = :season AND episode_number = :episode",
    )
    abstract suspend fun setEpisodeWatched(
        mediaId: Long,
        season: Int,
        episode: Int,
        watched: Boolean,
    )

    @Query("UPDATE episodes SET watched = :watched WHERE media_id = :mediaId AND season_number = :season")
    abstract suspend fun setSeasonWatched(mediaId: Long, season: Int, watched: Boolean)

    @Transaction
    open suspend fun replaceEpisodes(mediaId: Long, episodes: List<EpisodeEntity>) {
        deleteEpisodes(mediaId)
        insertEpisodes(episodes)
    }
}
