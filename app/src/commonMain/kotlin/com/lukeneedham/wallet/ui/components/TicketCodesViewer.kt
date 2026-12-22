package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.PageBox
import com.lukeneedham.wallet.domain.PassCode
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketCodeKind
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.code_description
import com.lukeneedham.wallet.generated.resources.code_failed
import com.lukeneedham.wallet.generated.resources.code_kind_barcode
import com.lukeneedham.wallet.generated.resources.code_kind_qr
import com.lukeneedham.wallet.generated.resources.code_position
import com.lukeneedham.wallet.generated.resources.loading
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Only the QR codes and barcodes of a ticket, one to a page (swipe up and down, with dots at the side), each under the name of the person it is for.
 * [images] are the pictures of [codes] in the same order: null while they are being cut out, and an entry is null when that one could not be.
 */
@Composable
internal fun TicketCodesViewer(
    codes: List<PassCode>,
    images: List<ImageBitmap?>?,
    modifier: Modifier = Modifier,
    /** The state of the pager of the codes: held by the caller to keep the code that is shown when the viewer leaves the screen. */
    pagerState: PagerState = rememberPagerState { codes.size },
) {
    Box(modifier = modifier.fillMaxSize()) {
        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
            CodePage(
                passCode = codes[index],
                image = images?.getOrNull(index),
                isLoading = images == null,
                position = stringResource(Res.string.code_position, index + 1, codes.size),
            )
        }
        if (codes.size > 1) {
            PagerDots(
                count = codes.size,
                current = pagerState.currentPage,
                isVertical = true,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun CodePage(passCode: PassCode, image: ImageBitmap?, isLoading: Boolean, position: String) {
    val theme = AppTheme.current
    val kind = stringResource(if (passCode.code.kind == TicketCodeKind.Qr) Res.string.code_kind_qr else Res.string.code_kind_barcode)
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(
            text = passCode.holder ?: kind,
            style = TextStyle(
                color = theme.colors.text.primary,
                fontFamily = theme.typefaces.body,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            ),
        )
        BasicText(
            text = if (passCode.holder != null) "$kind · $position" else position,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
            style = TextStyle(
                color = theme.colors.text.secondary,
                fontFamily = theme.typefaces.body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            ),
        )
        // White whatever the theme: a code is read on a light background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (image != null) image.width.toFloat() / image.height else 1f)
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            when {
                image != null -> Image(
                    bitmap = image,
                    contentDescription = stringResource(Res.string.code_description, kind, passCode.holder ?: position),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    // The squares of the code stay sharp when it is drawn bigger
                    filterQuality = FilterQuality.None,
                )

                isLoading -> BasicText(
                    text = stringResource(Res.string.loading),
                    style = TextStyle(color = Color.Black, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 24.sp),
                )

                else -> BasicText(
                    text = stringResource(Res.string.code_failed),
                    modifier = Modifier.padding(16.dp),
                    style = TextStyle(
                        color = Color.Black,
                        fontFamily = theme.typefaces.body,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        }
    }
}

private object PreviewData {
    fun code(holder: String?, kind: TicketCodeKind = TicketCodeKind.Qr) =
        PassCode(holder, TicketCode(content = "code", kind = kind, pageIndex = 0, box = PageBox(0.1f, 0.1f, 0.3f, 0.3f)))
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketCodesViewer(codes = listOf(PreviewData.code("Luke Needham"), PreviewData.code("Sam Needham")), images = listOf(null, null))
    }
}

@Preview
@Composable
private fun PreviewLoading() {
    AppTheme { TicketCodesViewer(codes = listOf(PreviewData.code(null, TicketCodeKind.Barcode)), images = null) }
}
