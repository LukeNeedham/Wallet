package com.lukeneedham.wallet.domain

/**
 * An event to add to the calendar of the phone. The times are milliseconds since 1970 (UTC). For an [isAllDay] event [startMillis] is midnight
 * UTC of its day and [endMillis] midnight UTC of the next, as calendars want it. [timeZone] is the zone the event is shown in, such as `Europe/Amsterdam`.
 */
data class CalendarEvent(
    val title: String,
    val startMillis: Long,
    val endMillis: Long,
    val isAllDay: Boolean,
    val timeZone: String,
    val location: String,
    val description: String,
)
