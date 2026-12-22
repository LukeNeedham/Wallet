package com.lukeneedham.wallet.data

import com.lukeneedham.wallet.domain.TicketKind

/**
 * A file that has been copied into the app's storage but is not saved as a ticket yet.
 * [suggestedTitle] is the name of the original file without its extension, or null when it had none.
 */
data class StagedTicket(
    val fileName: String,
    val kind: TicketKind,
    val suggestedTitle: String?,
)
