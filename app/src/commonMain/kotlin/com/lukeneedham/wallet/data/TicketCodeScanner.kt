package com.lukeneedham.wallet.data

import com.lukeneedham.wallet.domain.TicketPass

/** Finds the QR codes and barcodes of a ticket's file, and the people they are for. */
interface TicketCodeScanner {
    /**
     * The tickets of [ticket], one per person: a PDF of two tickets gives two. Empty when the file has no code. Throws when it cannot be read.
     */
    suspend fun scan(ticket: StagedTicket): List<TicketPass>
}
