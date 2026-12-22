package com.lukeneedham.wallet.data

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.lukeneedham.wallet.domain.PageBox
import com.lukeneedham.wallet.domain.ScannedLine
import com.lukeneedham.wallet.domain.ScannedPage
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketCodeKind
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.domain.TicketPassBuilder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * [TicketCodeScanner] on the barcode scanning and the text recognition of ML Kit, which run on the device. Each page is drawn as an
 * image and scanned for codes; the text of a page is read only when it has a code, to find the name written next to it.
 */
class AndroidTicketCodeScanner(
    private val pdfPageRenderer: PdfPageRenderer,
    private val images: AndroidTicketImages,
) : TicketCodeScanner {

    override suspend fun scan(ticket: StagedTicket): List<TicketPass> {
        val barcodeScanner = BarcodeScanning.getClient()
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val pages = mutableListOf<ScannedPage>()
            when (ticket.kind) {
                TicketKind.Image -> pages += scanPage(images.load(ticket.fileName), 0, barcodeScanner, recognizer)
                TicketKind.Pdf -> {
                    val pageCount = minOf(pdfPageRenderer.pageCount(ticket.fileName), maxPages)
                    // One page at a time: a drawn page is big
                    for (index in 0 until pageCount) {
                        val page = pdfPageRenderer.renderRegion(ticket.fileName, index, pageWidthPx, Rect(0f, 0f, 1f, 1f))
                        pages += scanPage(page.asAndroidBitmap(), index, barcodeScanner, recognizer)
                    }
                }
            }
            return TicketPassBuilder.build(pages)
        } finally {
            barcodeScanner.close()
            recognizer.close()
        }
    }

    private suspend fun scanPage(bitmap: Bitmap, pageIndex: Int, barcodeScanner: BarcodeScanner, recognizer: TextRecognizer): ScannedPage {
        val image = InputImage.fromBitmap(bitmap, 0)
        val codes = detect(barcodeScanner, image).mapNotNull { toCode(it, pageIndex, bitmap) }
        val lines = if (codes.isEmpty()) emptyList() else readLines(recognizer, image, bitmap)
        return ScannedPage(codes = codes, lines = lines)
    }

    private fun toCode(barcode: Barcode, pageIndex: Int, bitmap: Bitmap): TicketCode? {
        val content = barcode.rawValue ?: return null
        val box = barcode.boundingBox ?: return null
        return TicketCode(
            content = content,
            kind = if (barcode.format == Barcode.FORMAT_QR_CODE) TicketCodeKind.Qr else TicketCodeKind.Barcode,
            pageIndex = pageIndex,
            box = PageBox(
                left = box.left.toFloat() / bitmap.width,
                top = box.top.toFloat() / bitmap.height,
                right = box.right.toFloat() / bitmap.width,
                bottom = box.bottom.toFloat() / bitmap.height,
            ),
        )
    }

    private suspend fun detect(scanner: BarcodeScanner, image: InputImage): List<Barcode> =
        suspendCancellableCoroutine { continuation ->
            scanner.process(image)
                .addOnSuccessListener { continuation.resume(it) }
                .addOnFailureListener { continuation.resumeWithException(it) }
        }

    private suspend fun readLines(recognizer: TextRecognizer, image: InputImage, bitmap: Bitmap): List<ScannedLine> =
        suspendCancellableCoroutine { continuation ->
            recognizer.process(image)
                .addOnSuccessListener { text ->
                    continuation.resume(
                        text.textBlocks.flatMap { it.lines }.mapNotNull { line ->
                            line.boundingBox?.let { box ->
                                ScannedLine(
                                    text = line.text,
                                    box = PageBox(
                                        left = box.left.toFloat() / bitmap.width,
                                        top = box.top.toFloat() / bitmap.height,
                                        right = box.right.toFloat() / bitmap.width,
                                        bottom = box.bottom.toFloat() / bitmap.height,
                                    ),
                                )
                            }
                        },
                    )
                }
                .addOnFailureListener { continuation.resumeWithException(it) }
        }

    private companion object {
        const val pageWidthPx = 1600
        const val maxPages = 10
    }
}
