package com.lukeneedham.wallet.data

import com.lukeneedham.wallet.domain.TicketLink
import kotlinx.coroutines.flow.first

/** Finds which saved ticket a link of [TicketLink] opens. */
class TicketLinkResolver(private val repository: TicketRepository) {

    /** The `id` of the ticket that [uri] names, or null when it is not a ticket link or no saved ticket has that `uid` (it was never on this phone). */
    suspend fun ticketIdOf(uri: String): Long? {
        val uid = TicketLink.parseUid(uri) ?: return null
        return repository.observeAll().first().firstOrNull { it.uid == uid }?.id
    }
}
