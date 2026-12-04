package com.musaw.muboxd.util

/**
 * Keeps the rating box inside 1..10 without ever letting an impossible value be committed.
 * A rejected keystroke leaves the previous text in place.
 */
fun sanitizeRatingInput(current: String, incoming: String): String {
    if (incoming.isEmpty()) return ""
    val digits = incoming.filter(Char::isDigit).take(2)
    if (digits.isEmpty()) return current
    val valid = digits.toIntOrNull()?.let { it in 1..10 } == true
    return if (valid) digits else current
}
