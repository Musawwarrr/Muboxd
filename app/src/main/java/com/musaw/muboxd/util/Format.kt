package com.musaw.muboxd.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.util.Locale
import kotlin.math.ceil

/** 412 -> "6h 52m", 45 -> "45m", 120 -> "2h". */
fun formatMinutes(totalMinutes: Long): String {
    if (totalMinutes <= 0L) return "0m"
    val safeMinutes = totalMinutes.coerceAtLeast(0L)
    val exactHours = safeMinutes / 60.0

    return when {
        // 1. 1,000+ hours: compact "k" format with no minutes (e.g., 1,050 hrs -> "1.1k hours")
        exactHours >= 1000.0 -> {
            val thousands = exactHours / 1000.0
            String.format(Locale.US, "%.1fk hours", thousands)
        }

        // 2. 100+ hours: no minutes, rounded up to the next higher hour (e.g., 100h 15m -> "101 hrs")
        exactHours >= 100.0 -> {
            val roundedUpHours = ceil(exactHours).toInt()
            "$roundedUpHours hrs"
        }

        // 3. Under 100 hours: full hours and minutes (e.g., "10 hrs 40 mins")
        else -> {
            val hours = safeMinutes / 60
            val minutes = safeMinutes % 60
            "$hours hrs $minutes mins"
        }
    }
}

fun formatRuntime(minutes: Int?): String? =
    minutes?.takeIf { it > 0 }?.let { formatMinutes(it.toLong()) }

fun yearOf(date: String?): Int? = date?.take(4)?.toIntOrNull()

fun formatRating(rating: Double?): String =
    if (rating == null) "—" else String.format(Locale.US, "%.1f", rating)

fun plural(count: Int, singular: String, plural: String = singular + "s"): String =
    "$count " + if (count == 1) singular else plural

fun posterUrl(path: String?, width: Int = 342): String? =
    path?.let { "https://image.tmdb.org/t/p/w$width$it" }

fun backdropUrl(path: String?): String? = path?.let { "https://image.tmdb.org/t/p/w780$it" }

fun stillUrl(path: String?): String? = path?.let { "https://image.tmdb.org/t/p/w300$it" }

fun libraryKey(tmdbId: Int, type: String): String = "$type:$tmdbId"

inline fun <reified VM : ViewModel> vmFactory(crossinline create: () -> VM) =
    viewModelFactory { initializer { create() } }
