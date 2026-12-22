package com.lukeneedham.wallet.ui.components

import androidx.compose.runtime.Composable
import com.lukeneedham.wallet.domain.TicketHolders
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.detail_separator
import com.lukeneedham.wallet.generated.resources.ticket_count
import com.lukeneedham.wallet.generated.resources.ticket_holder_repeated
import org.jetbrains.compose.resources.stringResource

/**
 * The tickets of a file to read in one line: `2 tickets · Luke Needham ×2`, or the names alone when there is one ticket. Each name is
 * there once, with how many tickets carry it. Empty when the file has one ticket and no name.
 */
@Composable
internal fun ticketPassesText(passes: List<TicketPass>): String {
    val names = TicketHolders.counts(passes).map { (name, count) ->
        if (count > 1) stringResource(Res.string.ticket_holder_repeated, name, count) else name
    }.joinToString(", ")
    if (passes.size < 2) return names
    val count = stringResource(Res.string.ticket_count, passes.size)
    return if (names.isEmpty()) count else stringResource(Res.string.detail_separator, count, names)
}
