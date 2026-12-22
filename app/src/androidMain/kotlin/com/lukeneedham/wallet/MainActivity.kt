package com.lukeneedham.wallet

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.content.IntentCompat
import com.lukeneedham.wallet.ui.Root
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {

    /** The files that other apps share with this one, to be added as tickets. */
    private val sharedUris = Channel<String>(Channel.BUFFERED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A recreated activity (a rotation) gets the intent it was first started with again: it was handled already
        if (savedInstanceState == null) handleSharedFile(intent)
        setContent { Root(sharedUris = sharedUris.receiveAsFlow()) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleSharedFile(intent)
    }

    /** A file shared with Share, or opened with "Open with": the address of the file, when the intent has one. */
    private fun handleSharedFile(intent: Intent) {
        val uri = when (intent.action) {
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            Intent.ACTION_VIEW -> intent.data
            else -> null
        }
        if (uri != null) sharedUris.trySend(uri.toString())
    }
}
