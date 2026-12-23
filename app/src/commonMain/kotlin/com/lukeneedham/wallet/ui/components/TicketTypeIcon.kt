package com.lukeneedham.wallet.ui.components

import androidx.compose.ui.graphics.vector.ImageVector
import com.lukeneedham.wallet.domain.TicketType

/** The icon of a type of ticket. */
internal fun ticketTypeIcon(type: TicketType): ImageVector = when (type) {
    TicketType.Bus -> AppIcons.bus
    TicketType.Train -> AppIcons.train
    TicketType.Flight -> AppIcons.flight
    TicketType.Concert -> AppIcons.musicNote
    TicketType.Theatre -> AppIcons.star
    TicketType.Cinema -> AppIcons.movie
    TicketType.Museum -> AppIcons.museum
    TicketType.Other -> AppIcons.ticket
}
