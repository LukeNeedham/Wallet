package com.lukeneedham.wallet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.data.TodayProvider
import com.lukeneedham.wallet.domain.TicketSchedule
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class UpcomingViewModel(
    repository: TicketRepository,
    todayProvider: TodayProvider,
) : ViewModel() {

    val uiState: StateFlow<UpcomingUiState> =
        combine(repository.observeAll(), todayProvider.today) { tickets, today ->
            UpcomingUiState(isLoading = false, tickets = TicketSchedule.upcoming(tickets, today))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis),
            initialValue = UpcomingUiState(isLoading = true, tickets = emptyList()),
        )

    private companion object {
        const val stopTimeoutMillis = 5_000L
    }
}
