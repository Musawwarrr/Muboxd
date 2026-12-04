package com.musaw.muboxd.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Accepts either a TMDB v4 Read Access Token (sent as a bearer token) or a legacy
 * v3 API key (sent as a query parameter), so whichever credential is at hand works.
 */
class TmdbAuthInterceptor(private val credential: String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val trimmed = credential.trim()
        if (trimmed.isEmpty()) return chain.proceed(chain.request())

        val request = if (trimmed.startsWith("eyJ")) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $trimmed")
                .build()
        } else {
            chain.request().newBuilder()
                .url(
                    chain.request().url.newBuilder()
                        .addQueryParameter("api_key", trimmed)
                        .build(),
                )
                .build()
        }
        return chain.proceed(request)
    }
}
