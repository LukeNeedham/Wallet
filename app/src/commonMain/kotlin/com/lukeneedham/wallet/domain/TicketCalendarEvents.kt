package com.lukeneedham.wallet.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlin.time.ExperimentalTime

/**
 * Turns a ticket into the event to add to the calendar. It starts at the ticket's date and time in the time zone of the place the ticket is
 * at (the start of a journey, or the venue; the zone of the phone when the ticket has no place or its zone is not known), and ends at the arrival of a journey, or an hour later. A
 * ticket with no time is an all-day event.
 */
@OptIn(ExperimentalTime::class)
object TicketCalendarEvents {

    private const val defaultMinutes = 60L

    /** The event of [ticket]; [description] is the text of the event, with the link of the ticket. [deviceZone] is the zone of the phone. */
    fun of(ticket: Ticket, description: String, deviceZone: TimeZone): CalendarEvent {
        val location = location(ticket)
        val time = ticket.time
        if (time == null) {
            val start = ticket.date.atStartOfDayIn(TimeZone.UTC)
            val end = ticket.date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(TimeZone.UTC)
            return CalendarEvent(
                title = ticket.title,
                startMillis = start.toEpochMilliseconds(),
                endMillis = end.toEpochMilliseconds(),
                isAllDay = true,
                timeZone = TimeZone.UTC.id,
                location = location,
                description = description,
            )
        }
        val originZone = placeZone(ticket) ?: deviceZone
        val start = LocalDateTime(ticket.date, time).toInstant(originZone).toEpochMilliseconds()
        return CalendarEvent(
            title = ticket.title,
            startMillis = start,
            endMillis = arrivalMillis(ticket, originZone, start) ?: (start + defaultMinutes * 60_000),
            isAllDay = false,
            timeZone = originZone.id,
            location = location,
            description = description,
        )
    }

    /**
     * The start of [ticket] as it is on the clock where the ticket is, `14:00 Europe/London`, for a calendar app that shows the event in the
     * zone of the phone whatever zone the event has. Null when the ticket has no time, no known zone, or is in the zone of the phone.
     */
    fun localTimeText(ticket: Ticket, deviceZone: TimeZone): String? {
        val time = ticket.time ?: return null
        val zone = placeZone(ticket)?.takeIf { it != deviceZone } ?: return null
        return "${time.toString().take(5)} ${zone.id}"
    }

    /** Where a journey arrives, when the ticket says and it is after the start. */
    private fun arrivalMillis(ticket: Ticket, originZone: TimeZone, start: Long): Long? {
        if (!ticket.type.hasJourney) return null
        val date: LocalDate = ticket.journey.arrivalDate ?: return null
        val time = ticket.journey.arrivalTime ?: return null
        val zone = zoneOrNull(ticket.journey.destination.timeZone) ?: originZone
        return LocalDateTime(date, time).toInstant(zone).toEpochMilliseconds().takeIf { it > start }
    }

    /** The venue of a venue ticket, or the start of a journey: its name and address. */
    private fun location(ticket: Ticket): String = when {
        ticket.type.hasVenue ->
            listOf(ticket.details[TicketDetailField.Venue].orEmpty(), ticket.details[TicketDetailField.Address].orEmpty())
        ticket.type.hasJourney -> listOf(ticket.journey.origin.name, ticket.journey.origin.address)
        else -> emptyList()
    }.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")

    /** The zone of where the ticket starts: the origin of a journey, or the venue; null when the ticket has none or it is not known. */
    private fun placeZone(ticket: Ticket): TimeZone? = when {
        ticket.type.hasJourney -> zoneOrNull(ticket.journey.origin.timeZone)
        ticket.type.hasVenue -> zoneOrNull(ticket.details[TicketDetailField.TimeZone])
        else -> null
    }

    private fun zoneOrNull(id: String?): TimeZone? {
        if (id.isNullOrBlank()) return null
        return try {
            TimeZone.of(id)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
