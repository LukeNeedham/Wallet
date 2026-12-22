package com.lukeneedham.wallet.data

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.asAndroidBitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.lukeneedham.wallet.domain.TicketKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * [TicketTextExtractor] on the text recognition of ML Kit, which runs on the device. A PDF is drawn as images first, so that a PDF
 * made of a scanned picture is read as well as one with text in it.
 */
class AndroidTicketTextExtractor(
    private val context: Context,
    private val files: AndroidTicketFiles,
    private val pdfPageRenderer: PdfPageRenderer,
) : TicketTextExtractor {

    override suspend fun extractText(ticket: StagedTicket): String {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val images = when (ticket.kind) {
                TicketKind.Image -> listOf(withContext(Dispatchers.IO) { imageOf(ticket.fileName) })
                TicketKind.Pdf -> pdfPageRenderer.render(ticket.fileName, pdfWidthPx, pdfMaxPages)
                    .map { InputImage.fromBitmap(it.asAndroidBitmap(), 0) }
            }
            // A loop and not joinToString, which is not inline and so cannot suspend in its lambda
            val texts = mutableListOf<String>()
            for (image in images) texts += recognize(recognizer, image)
            return texts.joinToString("\n")
        } finally {
            recognizer.close()
        }
    }

    /** Reads the rotation of the photo from the file too, so a photo taken sideways is still read. */
    private fun imageOf(fileName: String): InputImage =
        InputImage.fromFilePath(context, Uri.fromFile(files.fileOf(fileName)))

    private suspend fun recognize(recognizer: TextRecognizer, image: InputImage): String =
        suspendCancellableCoroutine { continuation ->
            recognizer.process(image)
                .addOnSuccessListener { continuation.resume(it.text) }
                .addOnFailureListener { continuation.resumeWithException(it) }
        }

    private companion object {
        const val pdfWidthPx = 1600
        const val pdfMaxPages = 3
    }
}
