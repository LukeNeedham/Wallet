package com.lukeneedham.wallet.data

import com.lukeneedham.wallet.domain.NewTicket
import com.lukeneedham.wallet.domain.Ticket
import kotlinx.coroutines.flow.Flow

/** Where the tickets are kept. A ticket that has passed is only shown on another page: it is deleted only when the user deletes it. */
interface TicketRepository {
    /** Every ticket, in no particular order. Emits again whenever one is added. */
    fun observeAll(): Flow<List<Ticket>>

    /** Saves [ticket] and returns the id it was given. */
    suspend fun add(ticket: NewTicket): Long

    /** Replaces the saved ticket that has the id of [ticket] with it; the ticket's file stays. Emits [observeAll] again. */
    suspend fun update(ticket: Ticket)

    /** Removes the saved ticket [ticketId]; its file is not touched. Emits [observeAll] again. */
    suspend fun delete(ticketId: Long)
}
