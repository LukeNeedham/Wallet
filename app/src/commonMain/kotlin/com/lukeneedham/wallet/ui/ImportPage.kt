package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukeneedham.wallet.ui.components.rememberMapOpener
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The page: connects to the ViewModel and the navigation, and delegates all UI. No preview.
 * [onDone] is called when the ticket is saved, and when the user leaves without saving it.
 */
@Composable
fun ImportPage(sourceUri: String, onDone: () -> Unit) {
    val viewModel = koinViewModel<ImportViewModel>(parameters = { parametersOf(sourceUri) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onOpenMap = rememberMapOpener()
    LaunchedEffect(viewModel) { viewModel.saved.collect { onDone() } }
    ImportPageContent(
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
        onSave = viewModel::onSave,
        onBack = onDone,
        onRenderPdfRegion = viewModel::renderPdfRegion,
    )
}
