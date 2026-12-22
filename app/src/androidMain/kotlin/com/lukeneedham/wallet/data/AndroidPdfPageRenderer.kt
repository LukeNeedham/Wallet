package com.lukeneedham.wallet.data

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** [PdfPageRenderer] on the PdfRenderer of Android. */
class AndroidPdfPageRenderer(private val files: AndroidTicketFiles) : PdfPageRenderer {

    override suspend fun render(fileName: String, widthPx: Int, maxPages: Int): List<ImageBitmap> =
        withContext(Dispatchers.IO) {
            ParcelFileDescriptor.open(files.fileOf(fileName), ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val pageCount = minOf(renderer.pageCount, maxPages)
                    // Only one page of a PdfRenderer can be open at a time
                    (0 until pageCount).map { index ->
                        renderer.openPage(index).use { page ->
                            val heightPx = (widthPx.toFloat() * page.height / page.width).roundToInt().coerceAtLeast(1)
                            val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
                            // A PDF page has no background of its own: it would come out transparent
                            bitmap.eraseColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmap.asImageBitmap()
                        }
                    }
                }
            }
        }
}
