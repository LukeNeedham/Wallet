package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TicketScheduleTest {

    private val today = LocalDate(2026, 12, 22)

    private fun ticket(id: Long, date: LocalDate, time: LocalTime? = null) =
        Ticket(id, "Ticket $id", "file$id", TicketKind.Pdf, TicketType.Other, date, time)

    private val tickets = listOf(
        ticket(1, LocalDate(2026, 12, 25)),
        ticket(2, LocalDate(2026, 12, 21)),
        ticket(3, today, LocalTime(19, 0)),
        ticket(4, today, LocalTime(9, 0)),
        ticket(5, LocalDate(2026, 11, 1)),
    )

    @Test
    fun aTicketOfTodayIsStillUpcomingAndTheSoonestIsFirst() {
        assertEquals(listOf(4L, 3L, 1L), TicketSchedule.upcoming(tickets, today).map { it.id })
    }

    @Test
    fun aTicketOfYesterdayIsPreviousAndTheMostRecentIsFirst() {
        assertEquals(listOf(2L, 5L), TicketSchedule.previous(tickets, today).map { it.id })
    }

    @Test
    fun aTicketMovesToThePreviousOnesWhenTheDayPasses() {
        val tomorrow = LocalDate(2026, 12, 23)
        assertEquals(listOf(1L), TicketSchedule.upcoming(tickets, tomorrow).map { it.id })
        // The most recent first: the evening of today before its morning
        assertEquals(listOf(3L, 4L, 2L, 5L), TicketSchedule.previous(tickets, tomorrow).map { it.id })
    }
}
