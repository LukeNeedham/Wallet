package com.lukeneedham.wallet.data

import androidx.compose.ui.graphics.ImageBitmap

/** Draws the pages of a PDF as images. */
interface PdfPageRenderer {
    /** The first [maxPages] pages of the PDF called [fileName], each [widthPx] pixels wide. Throws when it cannot be read. */
    suspend fun render(fileName: String, widthPx: Int, maxPages: Int): List<ImageBitmap>
}
