package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** How long the zoom must stay still before the PDF is drawn again, sharp. */
private const val settleMillis = 250L

/** Below this zoom the picture of the whole page is sharp enough. */
private const val minSharpScale = 1.05f

/** The part of the page that is on screen, drawn again at the size it has on screen. */
private class SharpPart(val zoom: ZoomState, val image: ImageBitmap, val topLeft: IntOffset, val size: IntSize)

/** Where the page is on screen, and which part of it. [fullWidthPx] is the width the whole page would have at this zoom. */
private class Visible(val region: Rect, val fullWidthPx: Int, val topLeft: IntOffset, val size: IntSize)

/**
 * Once the zoom of a PDF page has stopped for a moment, asks [renderRegion] for the part of the page that is on screen, drawn at the
 * size it has on screen, and shows it over the blurry picture of the whole page. It goes away as soon as the zoom moves again.
 * [pageAspect] is the width of the page divided by its height; the page is fitted in the middle of the box.
 */
@Composable
internal fun BoxScope.PdfSharpLayer(
    zoom: ZoomState,
    pageAspect: Float,
    pageIndex: Int,
    renderRegion: suspend (pageIndex: Int, fullWidthPx: Int, region: Rect) -> ImageBitmap?,
) {
    var sharp by remember { mutableStateOf<SharpPart?>(null) }
    val currentRender by rememberUpdatedState(renderRegion)

    LaunchedEffect(zoom, pageAspect, pageIndex) {
        sharp = null
        if (zoom.scale < minSharpScale) return@LaunchedEffect
        val visible = visibleOf(zoom, pageAspect) ?: return@LaunchedEffect
        delay(settleMillis)
        val image = currentRender(pageIndex, visible.fullWidthPx, visible.region) ?: return@LaunchedEffect
        sharp = SharpPart(zoom, image, visible.topLeft, visible.size)
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        // A part drawn for an older zoom would be in the wrong place for a frame
        sharp?.takeIf { it.zoom == zoom }?.let {
            drawImage(image = it.image, dstOffset = it.topLeft, dstSize = it.size)
        }
    }
}

/** Works out which part of the page is inside the box. Null when none of it is, or the box has no size yet. */
private fun visibleOf(zoom: ZoomState, pageAspect: Float): Visible? {
    val width = zoom.size.width.toFloat()
    val height = zoom.size.height.toFloat()
    if (width <= 0f || height <= 0f || pageAspect <= 0f) return null

    // The page, fitted in the middle of the box, as it is before the zoom
    val pageWidth = min(width, height * pageAspect)
    val pageHeight = pageWidth / pageAspect
    val centerX = width / 2f
    val centerY = height / 2f
    val scale = zoom.scale

    // The zoom is about the centre of the box, then the content is moved by the offset
    val pageLeft = centerX + (-pageWidth / 2f) * scale + zoom.offset.x
    val pageRight = centerX + (pageWidth / 2f) * scale + zoom.offset.x
    val pageTop = centerY + (-pageHeight / 2f) * scale + zoom.offset.y
    val pageBottom = centerY + (pageHeight / 2f) * scale + zoom.offset.y

    val left = max(0f, pageLeft)
    val right = min(width, pageRight)
    val top = max(0f, pageTop)
    val bottom = min(height, pageBottom)
    if (right - left < 1f || bottom - top < 1f) return null

    val shownWidth = pageRight - pageLeft
    val shownHeight = pageBottom - pageTop
    return Visible(
        region = Rect(
            left = (left - pageLeft) / shownWidth,
            top = (top - pageTop) / shownHeight,
            right = (right - pageLeft) / shownWidth,
            bottom = (bottom - pageTop) / shownHeight,
        ),
        fullWidthPx = shownWidth.roundToInt(),
        topLeft = IntOffset(left.roundToInt(), top.roundToInt()),
        size = IntSize((right - left).roundToInt().coerceAtLeast(1), (bottom - top).roundToInt().coerceAtLeast(1)),
    )
}
