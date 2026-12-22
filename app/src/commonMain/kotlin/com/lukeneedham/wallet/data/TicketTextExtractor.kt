package com.lukeneedham.wallet.data

/** Reads the text of a ticket's file, from the PDF or by recognising the text of the image. */
interface TicketTextExtractor {
    /** The text found in [ticket], one line per line of the ticket; empty when there is none. Throws when it cannot be read. */
    suspend fun extractText(ticket: StagedTicket): String
}
