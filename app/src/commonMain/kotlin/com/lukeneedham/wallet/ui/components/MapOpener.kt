package com.lukeneedham.wallet.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler
import com.lukeneedham.common.logger.Logger

/** What opens a link of [com.lukeneedham.wallet.domain.MapLink] (in Google Maps when it is installed); a link that cannot be opened is logged. */
@Composable
internal fun rememberMapOpener(): (String) -> Unit {
    val uriHandler = LocalUriHandler.current
    return remember(uriHandler) {
        { url ->
            try {
                uriHandler.openUri(url)
            } catch (e: Exception) {
                Logger.w("Cannot open the map $url", e)
            }
        }
    }
}
