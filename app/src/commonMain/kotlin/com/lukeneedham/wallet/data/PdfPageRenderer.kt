package com.lukeneedham.wallet.data

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap

/** Draws the pages of a PDF as images. */
interface PdfPageRenderer {
    /** How many pages the PDF called [fileName] has. Throws when it cannot be read. */
    suspend fun pageCount(fileName: String): Int

    /** The first [maxPages] pages of the PDF called [fileName], each [widthPx] pixels wide. Throws when it cannot be read. */
    suspend fun render(fileName: String, widthPx: Int, maxPages: Int): List<ImageBitmap>

    /**
     * Only the part [region] (fractions from 0 to 1 of the width and the height) of page [pageIndex], drawn as sharp as if the whole page
     * were [fullWidthPx] pixels wide. Used to draw a PDF again while it is zoomed. Throws when it cannot be read.
     */
    suspend fun renderRegion(fileName: String, pageIndex: Int, fullWidthPx: Int, region: Rect): ImageBitmap
}
