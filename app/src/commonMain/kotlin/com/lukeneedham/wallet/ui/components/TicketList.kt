package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** The tickets one under the other, or [emptyText] when there are none. */
@Composable
internal fun TicketList(
    tickets: List<Ticket>,
    emptyText: String,
    onOpenTicket: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    if (tickets.isEmpty()) {
        Box(modifier = modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            BasicText(
                text = emptyText,
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center,
                ),
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            // Room at the end for the floating button to scroll clear of the last ticket
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = tickets, key = { it.id }) { ticket ->
                TicketRow(ticket = ticket, onClick = { onOpenTicket(ticket.id) })
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketList(
            tickets = listOf(
                Ticket(1, "Hamilton", "a", TicketKind.Pdf, TicketType.Theatre, LocalDate(2026, 12, 29), LocalTime(19, 30)),
                Ticket(2, "Train to Edinburgh", "b", TicketKind.Image, TicketType.Train, LocalDate(2027, 1, 3), null),
            ),
            emptyText = "Nothing here",
            onOpenTicket = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { TicketList(tickets = emptyList(), emptyText = "Nothing here", onOpenTicket = {}) }
}
