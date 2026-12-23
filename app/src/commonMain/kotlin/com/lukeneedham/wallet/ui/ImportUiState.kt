package com.lukeneedham.wallet.ui

import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.domain.TicketType

data class ImportUiState(
    val phase: ImportPhase = ImportPhase.Copying,
    /** What the file is; null until it is copied. */
    val kind: TicketKind? = null,
    /** The address of the copy of the file, to show it next to the fields. */
    val fileUri: String = "",
    /** The pages of a PDF, drawn as images: null while they are being drawn, empty when they could not be. */
    val pdfPages: List<ImageBitmap>? = null,
    val extraction: ExtractionStatus = ExtractionStatus.Reading,
    val title: String = "",
    val type: TicketType = TicketType.Other,
    /** The type was guessed from the ticket and the user has not changed it. */
    val isTypeDetected: Boolean = false,
    /** The two places of a bus, a train or a flight, and the arrival. */
    val journey: JourneyFields = JourneyFields(),
    /** What is in the boxes of the extra fields, by field. Only the fields of [type] are shown and saved. */
    val details: Map<TicketDetailField, String> = emptyMap(),
    /** What the user sees in the date box: `2026-12-22`. */
    val dateText: String = "",
    /** What the user sees in the time box: `19:30`, or empty when the ticket has no time. */
    val timeText: String = "",
    /** The date box holds something that is not a date. */
    val isDateInvalid: Boolean = false,
    /** The time box holds something that is not a time. */
    val isTimeInvalid: Boolean = false,
    /** The tickets of the file, one per person, with their QR codes and barcodes. */
    val passes: List<TicketPass> = emptyList(),
    /** The codes are still being looked for. */
    val isReadingCodes: Boolean = true,
    val isSaving: Boolean = false,
    val hasSaveFailed: Boolean = false,
    val canSave: Boolean = false,
)
