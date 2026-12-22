package com.lukeneedham.wallet.data

import com.lukeneedham.wallet.domain.Ticket

/** Where the files of the tickets are in the app's own storage. */
interface TicketFiles {
    /** The address of the file of [ticket], which an image loader can open. */
    fun uriOf(ticket: Ticket): String

    /** The address of the file called [fileName], which an image loader can open. */
    fun uriOf(fileName: String): String
}
