package com.lukeneedham.wallet.domain

import kotlin.math.sqrt

/** A rectangle on a page of a ticket, as fractions from 0 to 1 of the page's width and height, so that it holds at any size. */
data class PageBox(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val area: Float get() = width * height
    val centerX: Float get() = (left + right) / 2
    val centerY: Float get() = (top + bottom) / 2

    /** The distance between the centre of this box and the centre of [other]. */
    fun distanceTo(other: PageBox): Float {
        val dx = centerX - other.centerX
        val dy = centerY - other.centerY
        return sqrt(dx * dx + dy * dy)
    }

    /** The box grown by [fraction] of its own size on each side, and kept inside the page. Used to cut a code out with the blank border it needs to be scanned. */
    fun padded(fraction: Float): PageBox = PageBox(
        left = (left - width * fraction).coerceAtLeast(0f),
        top = (top - height * fraction).coerceAtLeast(0f),
        right = (right + width * fraction).coerceAtMost(1f),
        bottom = (bottom + height * fraction).coerceAtMost(1f),
    )
}
