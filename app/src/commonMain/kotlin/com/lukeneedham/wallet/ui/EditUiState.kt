package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.TicketType

data class EditUiState(
    val phase: EditPhase = EditPhase.Loading,
    val title: String = "",
    val type: TicketType = TicketType.Other,
    /** What the user sees in the date box: `2026-12-22`. */
    val dateText: String = "",
    /** What the user sees in the time box: `19:30`, or empty when the ticket has no time. */
    val timeText: String = "",
    val isDateInvalid: Boolean = false,
    val isTimeInvalid: Boolean = false,
    val isSaving: Boolean = false,
    val hasSaveFailed: Boolean = false,
    val canSave: Boolean = false,
)
