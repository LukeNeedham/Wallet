package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.Flow
import com.lukeneedham.wallet.ui.theme.AppTheme
import com.lukeneedham.wallet.ui.theme.toDebugTheme
import com.lukeneedham.common.ui.ProvideDebugSettings

/**
 * The one composable `MainActivity` calls: everything the UI sits in, then the navigation.
 * [sharedUris] are the files that other apps share with this one, and [onPickFile] opens the system file picker: only the activity can do both.
 */
@Composable
fun Root(sharedUris: Flow<String>, onPickFile: () -> Unit) {
    AppTheme {
        ProvideDebugSettings(theme = AppTheme.current.toDebugTheme()) {
            AppNavigation(sharedUris = sharedUris, onPickFile = onPickFile)
        }
    }
}
