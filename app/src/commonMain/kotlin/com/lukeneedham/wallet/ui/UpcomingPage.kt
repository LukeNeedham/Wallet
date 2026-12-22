package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun UpcomingPage(
    onOpenTicket: (Long) -> Unit,
    onOpenPrevious: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddTicket: () -> Unit,
) {
    val viewModel = koinViewModel<UpcomingViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    UpcomingPageContent(
        state = state,
        onOpenTicket = onOpenTicket,
        onOpenPrevious = onOpenPrevious,
        onOpenSettings = onOpenSettings,
        onAddTicket = onAddTicket,
    )
}
