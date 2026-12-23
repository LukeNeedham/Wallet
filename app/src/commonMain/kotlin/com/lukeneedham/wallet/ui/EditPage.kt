package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukeneedham.wallet.ui.components.rememberMapOpener
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. [onDone] is called when the changes are saved. */
@Composable
fun EditPage(ticketId: Long, onDone: () -> Unit, onBack: () -> Unit) {
    val viewModel = koinViewModel<EditViewModel>(parameters = { parametersOf(ticketId) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onOpenMap = rememberMapOpener()
    LaunchedEffect(viewModel) { viewModel.saved.collect { onDone() } }
    EditPageContent(
        state = state,
        onTitleChange = viewModel::onTitleChange,
        onTypeChange = viewModel::onTypeChange,
        onDetailChange = viewModel::onDetailChange,
        onOriginChange = viewModel::onOriginChange,
        onDestinationChange = viewModel::onDestinationChange,
        onArrivalDateChange = viewModel::onArrivalDateChange,
        onArrivalTimeChange = viewModel::onArrivalTimeChange,
        onZoneChange = viewModel::onZoneChange,
        onOpenMap = onOpenMap,
        onDateChange = viewModel::onDateChange,
        onTimeChange = viewModel::onTimeChange,
        onReread = viewModel::onReread,
        onSave = viewModel::onSave,
        onBack = onBack,
    )
}
