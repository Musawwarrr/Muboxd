package com.musaw.muboxd.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false,
    ): TmdbSearchResponse

    @GET("movie/{id}")
    suspend fun movie(@Path("id") id: Int): TmdbMovieDetail

    @GET("tv/{id}")
    suspend fun show(@Path("id") id: Int): TmdbTvDetail

    @GET("tv/{id}/season/{season}")
    suspend fun season(
        @Path("id") id: Int,
        @Path("season") seasonNumber: Int,
    ): TmdbSeasonDetail
}
