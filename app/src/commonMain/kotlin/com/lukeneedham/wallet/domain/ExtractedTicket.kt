package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** What [TicketTextParser] found in the text of a ticket. Each field is null when nothing usable was found. */
data class ExtractedTicket(
    val title: String?,
    val date: LocalDate?,
    val time: LocalTime?,
    val type: TicketType? = null,
    /** The extra fields of the detected [type] that were found. */
    val details: Map<TicketDetailField, String> = emptyMap(),
    /** Where the ticket goes, when its [type] has a journey. */
    val journey: ExtractedJourney = ExtractedJourney(),
)
