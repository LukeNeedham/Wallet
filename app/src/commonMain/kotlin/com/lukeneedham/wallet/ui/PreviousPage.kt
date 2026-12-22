package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun PreviousPage(onBack: () -> Unit, onOpenTicket: (Long) -> Unit) {
    val viewModel = koinViewModel<PreviousViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PreviousPageContent(state = state, onBack = onBack, onOpenTicket = onOpenTicket)
}
