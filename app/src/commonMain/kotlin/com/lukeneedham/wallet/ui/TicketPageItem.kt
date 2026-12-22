package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.Ticket

/** A ticket of the pager, with the address of its file. */
data class TicketPageItem(
    val ticket: Ticket,
    val fileUri: String,
)
