package com.lukeneedham.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.previous_empty
import com.lukeneedham.wallet.generated.resources.previous_title
import com.lukeneedham.wallet.ui.components.PageTopBar
import com.lukeneedham.wallet.ui.components.TicketList
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun PreviousPageContent(
    state: PreviousUiState,
    onBack: () -> Unit,
    onOpenTicket: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.current.colors.background)
            .safeDrawingPadding(),
    ) {
        PageTopBar(title = stringResource(Res.string.previous_title), onBack = onBack)
        if (!state.isLoading) {
            TicketList(
                tickets = state.tickets,
                emptyText = stringResource(Res.string.previous_empty),
                onOpenTicket = onOpenTicket,
            )
        }
    }
}

/** For Android Studio while building the page: some tickets. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        PreviousPageContent(
            state = PreviousUiState(
                isLoading = false,
                tickets = listOf(
                    Ticket(1, "Comedy night", "a", TicketKind.Image, TicketType.Theatre, LocalDate(2026, 11, 14), LocalTime(20, 0)),
                    Ticket(2, "Museum entry", "b", TicketKind.Pdf, TicketType.Other, LocalDate(2026, 10, 2), null),
                ),
            ),
            onBack = {},
            onOpenTicket = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme {
        PreviousPageContent(state = PreviousUiState(isLoading = false, tickets = emptyList()), onBack = {}, onOpenTicket = {})
    }
}
