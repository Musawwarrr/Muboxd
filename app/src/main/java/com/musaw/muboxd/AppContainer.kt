package com.musaw.muboxd

import android.content.Context
import androidx.room.Room
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.musaw.muboxd.data.MediaRepository
import com.musaw.muboxd.data.NoteDraftStore
import com.musaw.muboxd.data.NoteRepository
import com.musaw.muboxd.data.db.AppDatabase
import com.musaw.muboxd.data.db.MIGRATION_1_2
import com.musaw.muboxd.data.remote.TmdbApi
import com.musaw.muboxd.data.remote.TmdbAuthInterceptor
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

class AppContainer(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    private val database: AppDatabase = Room
        .databaseBuilder(context.applicationContext, AppDatabase::class.java, "muboxd.db")
        .addMigrations(MIGRATION_1_2)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(TmdbAuthInterceptor(BuildConfig.TMDB_TOKEN))
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    },
                )
            }
        }
        .build()

    private val api: TmdbApi = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(TmdbApi::class.java)

    val repository: MediaRepository = MediaRepository(database.mediaDao(), api)

    val noteRepository: NoteRepository = NoteRepository(database.noteDao())

    val noteDraftStore: NoteDraftStore = NoteDraftStore(context)

    val hasCredentials: Boolean = BuildConfig.TMDB_TOKEN.isNotBlank()
}
