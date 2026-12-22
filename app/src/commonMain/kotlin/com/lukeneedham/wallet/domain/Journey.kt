package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Where a bus, train or flight goes. The departure is the ticket's own date and time, in the time zone of [origin]. The arrival is
 * [arrivalDate] and [arrivalTime] in the time zone of [destination].
 */
data class Journey(
    val origin: TicketPlace = TicketPlace(),
    val destination: TicketPlace = TicketPlace(),
    val arrivalDate: LocalDate? = null,
    val arrivalTime: LocalTime? = null,
)
