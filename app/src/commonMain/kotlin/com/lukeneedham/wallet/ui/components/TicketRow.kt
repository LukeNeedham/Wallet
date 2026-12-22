package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** One ticket in a list: what it is and when. */
@Composable
internal fun TicketRow(ticket: Ticket, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.colors.card)
            .border(width = 1.dp, color = theme.colors.border, shape = shape)
            .clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        BasicText(
            text = ticket.title,
            style = TextStyle(
                color = theme.colors.text.primary,
                fontFamily = theme.typefaces.body,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        BasicText(
            text = ticketWhenText(ticket.date, ticket.time),
            modifier = Modifier.padding(top = 4.dp),
            style = TextStyle(
                color = theme.colors.text.secondary,
                fontFamily = theme.typefaces.body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketRow(
            ticket = Ticket(
                id = 1,
                title = "Hamilton, Victoria Palace Theatre",
                fileName = "a",
                kind = TicketKind.Pdf,
                date = LocalDate(2026, 12, 29),
                time = LocalTime(19, 30),
            ),
            onClick = {},
        )
    }
}
