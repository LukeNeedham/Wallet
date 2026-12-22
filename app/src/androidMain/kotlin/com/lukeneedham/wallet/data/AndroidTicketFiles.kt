package com.lukeneedham.wallet.data

import android.content.Context
import android.net.Uri
import com.lukeneedham.wallet.domain.Ticket
import java.io.File

/** The files of the tickets, in a folder of the app's private storage. */
class AndroidTicketFiles(context: Context) : TicketFiles {

    private val directory = File(context.filesDir, "tickets")

    /** The file called [fileName]; the folder is made when it is not there yet. */
    fun fileOf(fileName: String): File {
        directory.mkdirs()
        return File(directory, fileName)
    }

    override fun uriOf(ticket: Ticket): String = uriOf(ticket.fileName)

    override fun uriOf(fileName: String): String = Uri.fromFile(fileOf(fileName)).toString()
}
