package com.lukeneedham.wallet.data

import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketKind

/** Cuts a code out of a ticket's file, to show it alone and big. */
interface TicketCodeImages {
    /** The picture of [code], with the blank border around it that a scanner needs, cut from the file called [fileName]. Throws when it cannot be read. */
    suspend fun render(fileName: String, kind: TicketKind, code: TicketCode): ImageBitmap
}
