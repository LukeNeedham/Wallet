package com.lukeneedham.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.add_ticket_action
import com.lukeneedham.wallet.generated.resources.history_action
import com.lukeneedham.wallet.generated.resources.settings_action
import com.lukeneedham.wallet.generated.resources.upcoming_empty
import com.lukeneedham.wallet.generated.resources.upcoming_title
import com.lukeneedham.wallet.ui.components.PageTopBar
import com.lukeneedham.wallet.ui.components.AppIcons
import com.lukeneedham.wallet.ui.components.FloatingActionButton
import com.lukeneedham.wallet.ui.components.IconAction
import com.lukeneedham.wallet.ui.components.TicketList
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun UpcomingPageContent(
    state: UpcomingUiState,
    onOpenTicket: (Long) -> Unit,
    onOpenPrevious: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddTicket: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.current.colors.background)
            .safeDrawingPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PageTopBar(
                title = stringResource(Res.string.upcoming_title),
                actions = {
                    IconAction(
                        icon = AppIcons.history,
                        contentDescription = stringResource(Res.string.history_action),
                        onClick = onOpenPrevious,
                    )
                    IconAction(
                        icon = AppIcons.settings,
                        contentDescription = stringResource(Res.string.settings_action),
                        onClick = onOpenSettings,
                    )
                },
            )
            // While loading nothing is drawn, so that the empty text does not flash before the tickets
            if (!state.isLoading) {
                TicketList(
                    tickets = state.tickets,
                    emptyText = stringResource(Res.string.upcoming_empty),
                    onOpenTicket = onOpenTicket,
                )
            }
        }
        FloatingActionButton(
            icon = AppIcons.add,
            contentDescription = stringResource(Res.string.add_ticket_action),
            onClick = onAddTicket,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }
}

/** For Android Studio while building the page: some tickets. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        UpcomingPageContent(
            state = UpcomingUiState(
                isLoading = false,
                tickets = listOf(
                    Ticket(1, "Hamilton", "a", TicketKind.Pdf, TicketType.Theatre, LocalDate(2026, 12, 29), LocalTime(19, 30)),
                    Ticket(2, "Train to Edinburgh", "b", TicketKind.Image, TicketType.Train, LocalDate(2027, 1, 3), null),
                ),
            ),
            onOpenTicket = {},
            onOpenPrevious = {},
            onOpenSettings = {},
            onAddTicket = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme {
        UpcomingPageContent(
            state = UpcomingUiState(isLoading = false, tickets = emptyList()),
            onOpenTicket = {},
            onOpenPrevious = {},
            onOpenSettings = {},
            onAddTicket = {},
        )
    }
}
