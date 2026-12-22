package com.lukeneedham.wallet

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import com.lukeneedham.wallet.ui.Root
import com.lukeneedham.wallet.domain.TicketLink
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {

    /** The files that other apps share with this one, to be added as tickets. */
    private val sharedUris = Channel<String>(Channel.BUFFERED)

    /** The links of tickets that other apps open (from a calendar event, say), each to open that ticket. */
    private val ticketLinks = Channel<String>(Channel.BUFFERED)

    /** The system file picker, for the plus button: the file picked is added like a file shared with the app. */
    private val filePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) sharedUris.trySend(uri.toString())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A recreated activity (a rotation) gets the intent it was first started with again: it was handled already
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            Root(
                sharedUris = sharedUris.receiveAsFlow(),
                ticketLinks = ticketLinks.receiveAsFlow(),
                onPickFile = { filePicker.launch(arrayOf("application/pdf", "image/*")) },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    /** A link of a ticket opens that ticket; a file shared with Share, or opened with "Open with", is added as a ticket. */
    private fun handleIntent(intent: Intent) {
        val link = intent.data?.toString()
        if (intent.action == Intent.ACTION_VIEW && TicketLink.isWebLink(link)) {
            if (link != null) ticketLinks.trySend(link)
            return
        }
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
