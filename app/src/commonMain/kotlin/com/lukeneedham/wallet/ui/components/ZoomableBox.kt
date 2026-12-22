package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize

private const val maxScale = 8f
private const val doubleTapScale = 3f

/** How far the content of a [ZoomableBox] is zoomed: [scale] about the centre of the box, then moved by [offset], in the pixels of a box that is [size]. */
internal data class ZoomState(val scale: Float, val offset: Offset, val size: IntSize)

/**
 * Lets the user pinch to zoom [content], drag it around while it is zoomed, and double tap to zoom in and out. While it is not zoomed
 * a single finger is left alone, so a pager around it still swipes. [overlay] is drawn over the content, not zoomed with it, and told how far the content is zoomed.
 */
@Composable
internal fun ZoomableBox(
    modifier: Modifier = Modifier,
    overlay: (@Composable BoxScope.(ZoomState) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .onSizeChanged { size = it }
            .clipToBounds()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        if (scale > 1f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            val fromCenter = tap - size.center()
                            scale = doubleTapScale
                            offset = clampOffset(fromCenter * (1f - doubleTapScale), doubleTapScale, size)
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        // One finger on a picture that is not zoomed belongs to whoever is around it (a pager)
                        if (pressedCount > 0 && (pressedCount > 1 || scale > 1f)) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val fromCenter = event.calculateCentroid(useCurrent = false) - size.center()
                            val newScale = (scale * zoomChange).coerceIn(1f, maxScale)
                            // Keeps the point under the fingers where it is, then follows the fingers
                            val newOffset = fromCenter + panChange - (fromCenter - offset) * (newScale / scale)
                            // A non-finite value would make the picture vanish for good, so such a step is skipped
                            if (newScale.isFinite() && newOffset.x.isFinite() && newOffset.y.isFinite()) {
                                scale = newScale
                                offset = if (newScale == 1f) Offset.Zero else clampOffset(newOffset, newScale, size)
                            }
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
            content = content,
        )
        overlay?.invoke(this, ZoomState(scale, offset, size))
    }
}

private fun IntSize.center(): Offset = Offset(width / 2f, height / 2f)

/** Keeps the zoomed content covering the box: it cannot be dragged so far that an edge comes into view. */
private fun clampOffset(offset: Offset, scale: Float, size: IntSize): Offset {
    val maxX = size.width * (scale - 1f) / 2f
    val maxY = size.height * (scale - 1f) / 2f
    return Offset(offset.x.coerceIn(-maxX, maxX), offset.y.coerceIn(-maxY, maxY))
}
