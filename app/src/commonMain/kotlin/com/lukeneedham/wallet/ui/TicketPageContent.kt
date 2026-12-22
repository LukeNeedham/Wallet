package com.lukeneedham.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.PageBox
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketCodeKind
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.edit_action
import com.lukeneedham.wallet.generated.resources.loading
import com.lukeneedham.wallet.generated.resources.ticket_type_when
import com.lukeneedham.wallet.generated.resources.ticket_not_found
import com.lukeneedham.wallet.ui.components.AppIcons
import com.lukeneedham.wallet.ui.components.IconAction
import com.lukeneedham.wallet.ui.components.JourneyPlaces
import com.lukeneedham.wallet.ui.components.PageTopBar
import com.lukeneedham.wallet.ui.components.PagerDots
import com.lukeneedham.wallet.ui.components.TicketCodesViewer
import com.lukeneedham.wallet.ui.components.TicketSectionSwitch
import com.lukeneedham.wallet.ui.components.TicketViewer
import com.lukeneedham.wallet.ui.components.ticketPassesText
import com.lukeneedham.wallet.ui.components.ticketDetailsText
import com.lukeneedham.wallet.ui.components.ticketTypeText
import com.lukeneedham.wallet.ui.components.ticketWhenText
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun TicketPageContent(
    state: TicketUiState,
    onBack: () -> Unit,
    onEdit: (ticketId: Long) -> Unit,
    onOpenMap: (String) -> Unit,
    onPageShown: (Int) -> Unit,
    onSectionChange: (TicketSection) -> Unit,
    onRenderPdfRegion: suspend (ticketId: Long, pageIndex: Int, fullWidthPx: Int, region: Rect) -> ImageBitmap?,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding(),
    ) {
        if (state.items.isEmpty()) {
            PageTopBar(title = "", onBack = onBack)
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                BasicText(
                    text = stringResource(if (state.isLoading) Res.string.loading else Res.string.ticket_not_found),
                    style = TextStyle(
                        color = theme.colors.text.secondary,
                        fontFamily = theme.typefaces.body,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                    ),
                )
            }
        } else {
            val pagerState = rememberPagerState(initialPage = state.initialPage) { state.items.size }
            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.currentPage }.collect { onPageShown(it) }
            }
            val shown = state.items[pagerState.currentPage.coerceIn(0, state.items.lastIndex)]

            PageTopBar(
                title = shown.ticket.title,
                onBack = onBack,
                actions = {
                    IconAction(
                        icon = AppIcons.edit,
                        contentDescription = stringResource(Res.string.edit_action),
                        onClick = { onEdit(shown.ticket.id) },
                    )
                },
            )
            BasicText(
                text = stringResource(
                    Res.string.ticket_type_when,
                    ticketTypeText(shown.ticket.type),
                    ticketWhenText(shown.ticket.date, shown.ticket.time),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 72.dp, end = 16.dp, bottom = 12.dp),
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
            )
            val detailsText = ticketDetailsText(shown.ticket.type, shown.ticket.details)
            if (detailsText.isNotEmpty()) {
                BasicText(
                    text = detailsText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 72.dp, end = 16.dp, bottom = 12.dp),
                    style = TextStyle(
                        color = theme.colors.text.secondary,
                        fontFamily = theme.typefaces.body,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }
            val passesText = ticketPassesText(shown.ticket.passes)
            if (passesText.isNotEmpty()) {
                BasicText(
                    text = passesText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 72.dp, end = 16.dp, bottom = 12.dp),
                    style = TextStyle(
                        color = theme.colors.text.secondary,
                        fontFamily = theme.typefaces.body,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }
            if (shown.ticket.type.hasJourney) {
                JourneyPlaces(
                    journey = shown.ticket.journey,
                    departureDate = shown.ticket.date,
                    departureTime = shown.ticket.time,
                    onOpenMap = onOpenMap,
                    modifier = Modifier.padding(start = 72.dp, end = 8.dp, bottom = 8.dp),
                )
            }
            if (shown.ticket.passCodes.isNotEmpty()) {
                TicketSectionSwitch(
                    section = state.section,
                    codeCount = shown.ticket.passCodes.size,
                    onSelect = onSectionChange,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                )
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                pageSpacing = 12.dp,
                key = { state.items[it].ticket.id },
            ) { index ->
                val item = state.items[index]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(theme.colors.card),
                ) {
                    // A ticket that has no code shows its document whatever was chosen
                    if (state.section == TicketSection.Codes && item.ticket.passCodes.isNotEmpty()) {
                        TicketCodesViewer(codes = item.ticket.passCodes, images = state.codeImages[item.ticket.id])
                    } else {
                        TicketViewer(
                            kind = item.ticket.kind,
                            fileUri = item.fileUri,
                            title = item.ticket.title,
                            pdfPages = if (item.ticket.kind == TicketKind.Pdf) state.pdfPages[item.ticket.id] else null,
                            renderPdfRegion = { page, width, region -> onRenderPdfRegion(item.ticket.id, page, width, region) },
                        )
                    }
                }
            }
            if (state.items.size in 2..maxDots) {
                PagerDots(
                    count = state.items.size,
                    current = pagerState.currentPage,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp),
                )
            }
        }
    }
}

private const val maxDots = 10

/** For Android Studio while building the page: two tickets, the first one shown. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketPageContent(
            state = TicketUiState(
                isLoading = false,
                items = listOf(
                    TicketPageItem(Ticket(
                            1, "Hamilton", "a", TicketKind.Pdf, TicketType.Theatre, LocalDate(2026, 12, 29), LocalTime(19, 30),
                            details = mapOf(TicketDetailField.Duration to "2h 45m"),
                        ), ""),
                    TicketPageItem(Ticket(2, "Train to Edinburgh", "b", TicketKind.Image, TicketType.Train, LocalDate(2027, 1, 3), null), ""),
                ),
            ),
            onBack = {},
            onEdit = {},
            onOpenMap = {},
            onPageShown = {},
            onSectionChange = {},
            onRenderPdfRegion = { _, _, _, _ -> null },
        )
    }
}

@Preview
@Composable
private fun PreviewCodes() {
    val box = PageBox(0.1f, 0.15f, 0.3f, 0.25f)
    val first = TicketCode("one", TicketCodeKind.Qr, 0, box)
    val second = TicketCode("two", TicketCodeKind.Qr, 1, box)
    AppTheme {
        TicketPageContent(
            state = TicketUiState(
                isLoading = false,
                items = listOf(
                    TicketPageItem(
                        Ticket(
                            1, "You Gotta Get A Gimmick: The Paul O'Grady Story", "a", TicketKind.Pdf, TicketType.Museum,
                            LocalDate(2026, 12, 29), LocalTime(14, 0),
                            passes = listOf(
                                TicketPass("Luke Needham", listOf(first)),
                                TicketPass("Sam Needham", listOf(second)),
                            ),
                        ),
                        "",
                    ),
                ),
                section = TicketSection.Codes,
                codeImages = mapOf(1L to listOf(null, null)),
            ),
            onBack = {},
            onEdit = {},
            onOpenMap = {},
            onPageShown = {},
            onSectionChange = {},
            onRenderPdfRegion = { _, _, _, _ -> null },
        )
    }
}

@Preview
@Composable
private fun PreviewLoading() {
    AppTheme {
        TicketPageContent(
            state = TicketUiState(),
            onBack = {},
            onEdit = {},
            onOpenMap = {},
            onPageShown = {},
            onSectionChange = {},
            onRenderPdfRegion = { _, _, _, _ -> null },
        )
    }
}
