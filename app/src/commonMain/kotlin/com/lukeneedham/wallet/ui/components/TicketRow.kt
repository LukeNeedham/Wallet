package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One ticket in a list: the day in a badge, then what it is and when. */
@Composable
internal fun TicketRow(ticket: Ticket, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = shape)
            .clip(shape)
            .background(theme.colors.card)
            .clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DateBadge(date = ticket.date)
        Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
            BasicText(
                text = ticket.title,
                style = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val whenStyle = TextStyle(
                color = theme.colors.text.secondary,
                fontFamily = theme.typefaces.body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            BasicText(
                text = ticketDateText(ticket.date),
                modifier = Modifier.padding(top = 2.dp),
                style = whenStyle,
            )
            ticket.time?.let { time ->
                BasicText(text = time.toString(), style = whenStyle)
            }
        }
        AppIcon(
            icon = ticketTypeIcon(ticket.type),
            contentDescription = ticketTypeText(ticket.type),
            tint = theme.colors.text.secondary,
            modifier = Modifier.padding(start = 12.dp),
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
                type = TicketType.Theatre,
                date = LocalDate(2026, 12, 29),
                time = LocalTime(19, 30),
            ),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
