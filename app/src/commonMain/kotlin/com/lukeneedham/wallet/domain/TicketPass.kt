package com.lukeneedham.wallet.domain

/** One ticket of the file: the [holder] it is for (null when the ticket has no name) and the [codes] that get that person in. */
data class TicketPass(
    val holder: String?,
    val codes: List<TicketCode>,
)
