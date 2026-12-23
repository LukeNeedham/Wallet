package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Sorts tickets into the upcoming ones and the previous ones. A ticket is upcoming through the whole day of its date, and previous
 * from the next day. Nothing is ever deleted: a ticket only moves from one list to the other as the date passes.
 */
object TicketSchedule {

    fun isPrevious(ticket: Ticket, today: LocalDate): Boolean = ticket.date < today

    /** The tickets of today and later, the soonest first. */
    fun upcoming(tickets: List<Ticket>, today: LocalDate): List<Ticket> =
        tickets.filter { !isPrevious(it, today) }.sortedWith(soonestFirst)

    /** The tickets of before today, the most recent first: on the same day the later time comes before the earlier one. */
    fun previous(tickets: List<Ticket>, today: LocalDate): List<Ticket> =
        tickets.filter { isPrevious(it, today) }.sortedWith(soonestFirst.reversed())

    private val soonestFirst: Comparator<Ticket> =
        compareBy<Ticket>({ it.date }, { it.time ?: LocalTime(0, 0) }, { it.id })
}
