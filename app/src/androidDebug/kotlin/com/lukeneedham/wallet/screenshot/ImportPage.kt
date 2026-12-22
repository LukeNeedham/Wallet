package com.lukeneedham.wallet.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.ExtractionStatus
import com.lukeneedham.wallet.ui.ImportPageContent
import com.lukeneedham.wallet.ui.ImportPhase
import com.lukeneedham.wallet.ui.ImportUiState
import com.lukeneedham.wallet.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-ImportPage.png. */
@Preview
@Composable
private fun ImportPageScreenshot() {
    // A page of a ticket, drawn in place: a white sheet with a grey block for the text and a black square for the QR code
    val page = ImageBitmap(600, 800)
    val canvas = Canvas(page)
    val paint = Paint()
    paint.color = Color.White
    canvas.drawRect(0f, 0f, 600f, 800f, paint)
    paint.color = Color(0xFFBDBDBD)
    canvas.drawRect(60f, 60f, 540f, 110f, paint)
    canvas.drawRect(60f, 140f, 360f, 170f, paint)
    canvas.drawRect(60f, 190f, 300f, 220f, paint)
    paint.color = Color.Black
    canvas.drawRect(180f, 330f, 420f, 570f, paint)

    val state = ImportUiState(
        phase = ImportPhase.Ready,
        kind = TicketKind.Pdf,
        pdfPages = listOf(page),
        extraction = ExtractionStatus.Done,
        title = "Hamilton, Victoria Palace Theatre",
        type = TicketType.Theatre,
        details = mapOf(TicketDetailField.Duration to "2h 45m"),
        isTypeDetected = true,
        dateText = "2026-12-29",
        timeText = "19:30",
        canSave = true,
    )
    AppTheme {
        ImportPageContent(
            state = state,
            onTitleChange = {},
            onTypeChange = {},
            onDetailChange = { _, _ -> },
            onOriginChange = {},
            onDestinationChange = {},
            onArrivalDateChange = {},
            onArrivalTimeChange = {},
            onZoneChange = { _, _ -> },
            onOpenMap = {},
            onDateChange = {},
            onTimeChange = {},
            onSave = {},
            onBack = {},
            onRenderPdfRegion = { _, _, _ -> null },
        )
    }
}
