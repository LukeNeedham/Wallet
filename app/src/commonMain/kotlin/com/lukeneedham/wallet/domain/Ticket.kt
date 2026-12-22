package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** A saved ticket. [fileName] is the copy of the original file in the app's own storage. [time] is null when the ticket has no time. */
data class Ticket(
    val id: Long,
    val title: String,
    val fileName: String,
    val kind: TicketKind,
    val type: TicketType,
    val date: LocalDate,
    val time: LocalTime?,
    /** The extra fields of the ticket's type that have a value. */
    val details: Map<TicketDetailField, String> = emptyMap(),
    /** Where it goes; empty for a type that has no journey. */
    val journey: Journey = Journey(),
)
