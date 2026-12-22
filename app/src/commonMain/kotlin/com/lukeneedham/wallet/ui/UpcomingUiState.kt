package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.Ticket

data class UpcomingUiState(
    val isLoading: Boolean,
    /** The tickets of today and later, the soonest first. */
    val tickets: List<Ticket>,
)
