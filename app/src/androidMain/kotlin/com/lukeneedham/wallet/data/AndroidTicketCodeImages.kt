package com.lukeneedham.wallet.data

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketKind
import kotlin.math.roundToInt

/** [TicketCodeImages] that draws the part of the page around the code again, sharp, so a scanner reads it from the screen. */
class AndroidTicketCodeImages(
    private val pdfPageRenderer: PdfPageRenderer,
    private val images: AndroidTicketImages,
) : TicketCodeImages {

    override suspend fun render(fileName: String, kind: TicketKind, code: TicketCode): ImageBitmap {
        val region = code.box.padded(borderFraction)
        return when (kind) {
            TicketKind.Pdf -> pdfPageRenderer.renderRegion(
                fileName = fileName,
                pageIndex = code.pageIndex,
                fullWidthPx = (codeWidthPx / region.width).roundToInt().coerceAtLeast(codeWidthPx),
                region = Rect(region.left, region.top, region.right, region.bottom),
            )

            TicketKind.Image -> {
                val bitmap = images.load(fileName)
                val x = (region.left * bitmap.width).roundToInt().coerceIn(0, bitmap.width - 1)
                val y = (region.top * bitmap.height).roundToInt().coerceIn(0, bitmap.height - 1)
                val width = (region.width * bitmap.width).roundToInt().coerceIn(1, bitmap.width - x)
                val height = (region.height * bitmap.height).roundToInt().coerceIn(1, bitmap.height - y)
                Bitmap.createBitmap(bitmap, x, y, width, height).asImageBitmap()
            }
        }
    }

    private companion object {
        /** The blank border of a code, as a fraction of its size: the quiet zone that a scanner needs. */
        const val borderFraction = 0.2f

        const val codeWidthPx = 1000
    }
}
