package com.lukeneedham.wallet.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.UpcomingPageContent
import com.lukeneedham.wallet.ui.UpcomingUiState
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** Rendered by CI to docs/screenshots/<position in order.txt>-UpcomingPage.png. */
@Preview
@Composable
private fun UpcomingPageScreenshot() {
    val state = UpcomingUiState(
        isLoading = false,
        tickets = listOf(
            Ticket(1, "Hamilton, Victoria Palace Theatre", "a", TicketKind.Pdf, TicketType.Theatre, LocalDate(2026, 12, 29), LocalTime(19, 30)),
            Ticket(2, "Train to Edinburgh", "b", TicketKind.Image, TicketType.Train, LocalDate(2027, 1, 3), LocalTime(8, 15)),
            Ticket(3, "Natural History Museum", "c", TicketKind.Pdf, TicketType.Other, LocalDate(2027, 1, 17), null),
            Ticket(4, "Arsenal v Chelsea", "d", TicketKind.Pdf, TicketType.Concert, LocalDate(2027, 2, 6), LocalTime(17, 30)),
        ),
    )
    AppTheme {
        UpcomingPageContent(state = state, onOpenTicket = {}, onOpenPrevious = {}, onOpenSettings = {}, onAddTicket = {})
    }
}
