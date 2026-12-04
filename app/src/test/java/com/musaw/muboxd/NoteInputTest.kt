package com.musaw.muboxd

import com.musaw.muboxd.util.sanitizeRatingInput
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteInputTest {

    @Test
    fun acceptsSingleDigit() {
        assertEquals("7", sanitizeRatingInput("", "7"))
    }

    @Test
    fun acceptsTen() {
        assertEquals("10", sanitizeRatingInput("1", "10"))
    }

    @Test
    fun rejectsZero() {
        assertEquals("", sanitizeRatingInput("", "0"))
    }

    @Test
    fun rejectsAboveTen() {
        assertEquals("1", sanitizeRatingInput("1", "11"))
    }

    @Test
    fun rejectsThirdDigit() {
        assertEquals("8", sanitizeRatingInput("8", "89"))
    }

    @Test
    fun allowsClearing() {
        assertEquals("", sanitizeRatingInput("8", ""))
    }

    @Test
    fun stripsNonDigits() {
        assertEquals("9", sanitizeRatingInput("", "9a"))
    }
}
