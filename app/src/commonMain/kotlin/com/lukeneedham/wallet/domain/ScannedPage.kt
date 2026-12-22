package com.lukeneedham.wallet.domain

/** What was found on one page of a ticket's file: every code on it, and the lines of text (read only when the page has a code). */
data class ScannedPage(
    val codes: List<TicketCode>,
    val lines: List<ScannedLine>,
)
