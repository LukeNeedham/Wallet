package com.lukeneedham.wallet.data

/** Brings a file that another app shared into the app's own storage. */
interface TicketImporter {
    /**
     * Copies the file at [sourceUri] into the app's storage. Throws when it cannot be read, or is neither an image nor a PDF.
     * The copy is the ticket's file for good once the ticket is saved, and is [discard]ed when it is not.
     */
    suspend fun stage(sourceUri: String): StagedTicket

    /** Deletes a staged file whose ticket was never saved. */
    fun discard(fileName: String)
}
