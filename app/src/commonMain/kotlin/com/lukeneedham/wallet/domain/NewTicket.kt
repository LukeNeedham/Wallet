package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** A ticket that is about to be saved: a [Ticket] that has no id yet. */
data class NewTicket(
    val title: String,
    val fileName: String,
    val kind: TicketKind,
    val type: TicketType,
    val date: LocalDate,
    val time: LocalTime?,
    val details: Map<TicketDetailField, String> = emptyMap(),
    val journey: Journey = Journey(),
    val passes: List<TicketPass> = emptyList(),
)
