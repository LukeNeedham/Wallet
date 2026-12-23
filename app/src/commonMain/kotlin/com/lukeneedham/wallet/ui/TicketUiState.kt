package com.lukeneedham.wallet.ui

import androidx.compose.ui.graphics.ImageBitmap

data class TicketUiState(
    val isLoading: Boolean = true,
    /** The ticket that was opened; null while it is loading, or when it cannot be found. */
    val item: TicketPageItem? = null,
    /** The pages of the ticket's PDF: null while they are being drawn, empty when the file is not a PDF or could not be drawn. */
    val pdfPages: List<ImageBitmap>? = null,
    /**
     * The pictures of the ticket's codes, in the order of `Ticket.passCodes`: null while they are being cut out, and an entry is null
     * when that code could not be cut out of the file.
     */
    val codeImages: List<ImageBitmap?>? = null,
    /** True after the button to add the ticket to the calendar was tapped and the phone has no calendar app to open. */
    val isCalendarMissing: Boolean = false,
)
