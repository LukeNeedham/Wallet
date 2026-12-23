package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukeneedham.wallet.ui.components.rememberMapOpener
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun TicketPage(ticketId: Long, onBack: () -> Unit, onEdit: (Long) -> Unit) {
    val viewModel = koinViewModel<TicketViewModel>(parameters = { parametersOf(ticketId) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onOpenMap = rememberMapOpener()
    LaunchedEffect(viewModel) { viewModel.deleted.collect { onBack() } }
    TicketPageContent(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onDelete = viewModel::delete,
        onOpenMap = onOpenMap,
        onAddToCalendar = viewModel::addToCalendar,
        onRenderPdfRegion = viewModel::renderPdfRegion,
    )
}
