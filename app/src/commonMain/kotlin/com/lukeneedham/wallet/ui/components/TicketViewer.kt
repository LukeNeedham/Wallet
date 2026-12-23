package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.size.Size
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.loading
import com.lukeneedham.wallet.generated.resources.ticket_pdf_description
import com.lukeneedham.wallet.generated.resources.ticket_pdf_failed
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** The biggest side, in pixels, an image is loaded at: enough to zoom in to a QR code, without a photo filling the memory. */
private const val maxImageSidePx = 2048

/**
 * A ticket's file, to look at and zoom: the picture of an image ticket, or the pages of a PDF ticket one under the other (swipe
 * up and down). [pdfPages] are the pages of a PDF drawn as images: null while they are being drawn, empty when they could not be.
 * [renderPdfRegion] draws a part of a PDF page again, sharp, once a zoom has settled.
 */
@Composable
internal fun TicketViewer(
    kind: TicketKind,
    fileUri: String,
    title: String,
    pdfPages: List<ImageBitmap>?,
    renderPdfRegion: suspend (pageIndex: Int, fullWidthPx: Int, region: Rect) -> ImageBitmap?,
    modifier: Modifier = Modifier,
    /** The state of the pager of the PDF's pages: held by the caller to keep the page that is shown when the viewer leaves the screen. */
    pagerState: PagerState = rememberPagerState { pdfPages?.size ?: 0 },
) {
    when (kind) {
        TicketKind.Image -> {
            val context = LocalPlatformContext.current
            val request = remember(fileUri) {
                ImageRequest.Builder(context)
                    .data(fileUri)
                    .size(Size(maxImageSidePx, maxImageSidePx))
                    // A hardware bitmap zoomed far in can turn black when the GPU drops its texture
                    .allowHardware(false)
                    .build()
            }
            ZoomableBox(modifier = modifier.fillMaxSize()) {
                AsyncImage(
                    model = request,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }
        }

        TicketKind.Pdf -> when {
            pdfPages == null -> Message(text = stringResource(Res.string.loading), modifier = modifier)
            pdfPages.isEmpty() -> Message(text = stringResource(Res.string.ticket_pdf_failed), modifier = modifier)
            else -> {
                Box(modifier = modifier.fillMaxSize()) {
                    VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
                        val page = pdfPages[index]
                        ZoomableBox(
                            modifier = Modifier.fillMaxSize(),
                            overlay = { zoom ->
                                PdfSharpLayer(
                                    zoom = zoom,
                                    pageAspect = page.width.toFloat() / page.height,
                                    pageIndex = index,
                                    renderRegion = renderPdfRegion,
                                )
                            },
                        ) {
                            Image(
                                bitmap = page,
                                contentDescription = stringResource(Res.string.ticket_pdf_description, title, index + 1),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                            )
                        }
                    }
                    if (pdfPages.size > 1) {
                        PagerDots(
                            count = pdfPages.size,
                            current = pagerState.currentPage,
                            isVertical = true,
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Message(text: String, modifier: Modifier) {
    val theme = AppTheme.current
    Box(modifier = modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        BasicText(
            text = text,
            style = TextStyle(
                color = theme.colors.text.secondary,
                fontFamily = theme.typefaces.body,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { TicketViewer(kind = TicketKind.Pdf, fileUri = "", title = "Hamilton", pdfPages = null, renderPdfRegion = { _, _, _ -> null }) }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme { TicketViewer(kind = TicketKind.Pdf, fileUri = "", title = "Hamilton", pdfPages = emptyList(), renderPdfRegion = { _, _, _ -> null }) }
}
