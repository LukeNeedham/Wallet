package com.lukeneedham.wallet.domain

/** A line of text that was read from a page, and where it is on the page. */
data class ScannedLine(
    val text: String,
    val box: PageBox,
)
