package com.lukeneedham.wallet.fakes

import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.domain.NewTicket
import com.lukeneedham.wallet.domain.Ticket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTicketRepository(initial: List<Ticket> = emptyList()) : TicketRepository {

    private val tickets = MutableStateFlow(initial)

    val added = mutableListOf<NewTicket>()

    override fun observeAll(): Flow<List<Ticket>> = tickets

    override suspend fun add(ticket: NewTicket): Long {
        added += ticket
        val id = tickets.value.size + 1L
        tickets.value = tickets.value + Ticket(id, ticket.title, ticket.fileName, ticket.kind, ticket.type, ticket.date, ticket.time, passes = ticket.passes)
        return id
    }

    override suspend fun delete(ticketId: Long) {
        tickets.value = tickets.value.filter { it.id != ticketId }
    }

    val updated = mutableListOf<Ticket>()

    override suspend fun update(ticket: Ticket) {
        updated += ticket
        tickets.value = tickets.value.map { if (it.id == ticket.id) ticket else it }
    }
}
