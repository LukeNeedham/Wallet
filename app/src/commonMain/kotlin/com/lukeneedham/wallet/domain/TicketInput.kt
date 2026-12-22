package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** Reads the text that the user typed in the date box and the time box of a ticket's form. */
object TicketInput {

    /** `2026-12-22`, or null when the text is not a date. */
    fun parseDate(text: String): LocalDate? = try {
        LocalDate.parse(text.trim())
    } catch (_: IllegalArgumentException) {
        null
    }

    /** `19:30`, and `9:30` too. Null when the text is empty or not a time. */
    fun parseTime(text: String): LocalTime? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        return try {
            LocalTime.parse(if (singleDigitHour.matches(trimmed)) "0$trimmed" else trimmed)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private val singleDigitHour = Regex("""\d:\d{2}""")
}
