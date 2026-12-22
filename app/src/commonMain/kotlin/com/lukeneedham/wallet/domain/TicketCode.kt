package com.lukeneedham.wallet.domain

/** A QR code or a barcode of a ticket: what it says, and where it is, so that it can be cut out of the ticket's file and shown alone. */
data class TicketCode(
    val content: String,
    val kind: TicketCodeKind,
    /** The page of the file it is on, from 0; always 0 for an image. */
    val pageIndex: Int,
    val box: PageBox,
)
