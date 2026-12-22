package com.lukeneedham.wallet.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.PreviousPageContent
import com.lukeneedham.wallet.ui.PreviousUiState
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** Rendered by CI to docs/screenshots/<position in order.txt>-PreviousPage.png. */
@Preview
@Composable
private fun PreviousPageScreenshot() {
    val state = PreviousUiState(
        isLoading = false,
        tickets = listOf(
            Ticket(1, "Comedy night, The Stand", "a", TicketKind.Image, TicketType.Theatre, LocalDate(2026, 12, 14), LocalTime(20, 0)),
            Ticket(2, "Ferry to Calais", "b", TicketKind.Pdf, TicketType.Other, LocalDate(2026, 11, 2), LocalTime(6, 45)),
            Ticket(3, "Museum of London", "c", TicketKind.Pdf, TicketType.Other, LocalDate(2026, 10, 9), null),
        ),
    )
    AppTheme { PreviousPageContent(state = state, onBack = {}, onOpenTicket = {}) }
}
