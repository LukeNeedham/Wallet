package com.lukeneedham.wallet.data

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** The biggest side, in pixels, of a drawn part of a page. */
private const val maxSidePx = 4096

/** [PdfPageRenderer] on the PdfRenderer of Android. */
class AndroidPdfPageRenderer(private val files: AndroidTicketFiles) : PdfPageRenderer {

    override suspend fun pageCount(fileName: String): Int =
        withContext(Dispatchers.IO) {
            ParcelFileDescriptor.open(files.fileOf(fileName), ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer -> renderer.pageCount }
            }
        }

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

    override suspend fun renderRegion(fileName: String, pageIndex: Int, fullWidthPx: Int, region: Rect): ImageBitmap =
        withContext(Dispatchers.IO) {
            ParcelFileDescriptor.open(files.fileOf(fileName), ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    renderer.openPage(pageIndex).use { page ->
                        val scale = fullWidthPx.toFloat() / page.width
                        val fullHeightPx = page.height * scale
                        val widthPx = (region.width * fullWidthPx).roundToInt().coerceIn(1, maxSidePx)
                        val heightPx = (region.height * fullHeightPx).roundToInt().coerceIn(1, maxSidePx)
                        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(Color.WHITE)
                        // Scales the page to its size at this zoom, then moves the wanted part to the corner of the bitmap
                        val matrix = Matrix().apply {
                            setScale(scale, scale)
                            postTranslate(-region.left * fullWidthPx, -region.top * fullHeightPx)
                        }
                        page.render(bitmap, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap.asImageBitmap()
                    }
                }
            }
        }
}
