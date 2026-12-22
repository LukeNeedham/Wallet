package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketType

data class EditUiState(
    val phase: EditPhase = EditPhase.Loading,
    val title: String = "",
    val type: TicketType = TicketType.Other,
    /** What is in the boxes of the extra fields, by field. Only the fields of [type] are shown and saved. */
    val details: Map<TicketDetailField, String> = emptyMap(),
    /** What the user sees in the date box: `2026-12-22`. */
    val dateText: String = "",
    /** What the user sees in the time box: `19:30`, or empty when the ticket has no time. */
    val timeText: String = "",
    /** The two places of a bus, a train or a flight, and the arrival. */
    val journey: JourneyFields = JourneyFields(),
    val isDateInvalid: Boolean = false,
    val isTimeInvalid: Boolean = false,
    val reread: RereadStatus = RereadStatus.Idle,
    val isSaving: Boolean = false,
    val hasSaveFailed: Boolean = false,
    val canSave: Boolean = false,
)
