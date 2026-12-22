package com.lukeneedham.wallet.domain

/** A [code] with the name of the person it is for. */
data class PassCode(
    val holder: String?,
    val code: TicketCode,
)
