package com.lukeneedham.wallet.fakes

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.wallet.data.PdfPageRenderer
import com.lukeneedham.wallet.data.StagedTicket
import com.lukeneedham.wallet.data.TicketFiles
import com.lukeneedham.wallet.data.TicketImporter
import com.lukeneedham.wallet.data.TicketTextExtractor
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind

/** Stages a ticket of [kind] called `staged`, or fails when [failure] is set. */
class FakeTicketImporter(
    private val kind: TicketKind = TicketKind.Pdf,
    private val failure: Exception? = null,
) : TicketImporter {

    val discarded = mutableListOf<String>()

    override suspend fun stage(sourceUri: String): StagedTicket {
        failure?.let { throw it }
        return StagedTicket(fileName = "staged", kind = kind, suggestedTitle = "Original name")
    }

    override fun discard(fileName: String) {
        discarded += fileName
    }
}

class FakeTicketTextExtractor(private val text: String) : TicketTextExtractor {
    override suspend fun extractText(ticket: StagedTicket): String = text
}

class FakePdfPageRenderer : PdfPageRenderer {
    override suspend fun render(fileName: String, widthPx: Int, maxPages: Int): List<ImageBitmap> = emptyList()

    override suspend fun renderRegion(fileName: String, pageIndex: Int, fullWidthPx: Int, region: Rect): ImageBitmap =
        error("The tests do not zoom")
}

class FakeTicketFiles : TicketFiles {
    override fun uriOf(ticket: Ticket): String = uriOf(ticket.fileName)

    override fun uriOf(fileName: String): String = "file:///tickets/$fileName"
}
