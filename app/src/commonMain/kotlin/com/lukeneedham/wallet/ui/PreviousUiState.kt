package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.Ticket

data class PreviousUiState(
    val isLoading: Boolean,
    /** The tickets of before today, the most recent first. */
    val tickets: List<Ticket>,
)
