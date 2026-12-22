package com.lukeneedham.wallet.ui

import androidx.compose.ui.graphics.ImageBitmap

data class TicketUiState(
    val isLoading: Boolean = true,
    /** The tickets to swipe between: the upcoming ones, or the previous ones when the ticket opened is one of them. */
    val items: List<TicketPageItem> = emptyList(),
    /** The index in [items] of the ticket that was opened. */
    val initialPage: Int = 0,
    /** The pages of the PDF tickets that are shown or next to the one shown, by ticket id. Empty when the PDF could not be drawn. */
    val pdfPages: Map<Long, List<ImageBitmap>> = emptyMap(),
)
