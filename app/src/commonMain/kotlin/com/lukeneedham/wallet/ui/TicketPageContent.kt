package com.lukeneedham.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.PageBox
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketCodeKind
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.edit_action
import com.lukeneedham.wallet.generated.resources.loading
import com.lukeneedham.wallet.generated.resources.ticket_not_found
import com.lukeneedham.wallet.generated.resources.ticket_type_when
import com.lukeneedham.wallet.ui.components.AppIcons
import com.lukeneedham.wallet.ui.components.IconAction
import com.lukeneedham.wallet.ui.components.JourneyPlaces
import com.lukeneedham.wallet.ui.components.PageTopBar
import com.lukeneedham.wallet.ui.components.TicketCodesViewer
import com.lukeneedham.wallet.ui.components.TicketSectionSwitch
import com.lukeneedham.wallet.ui.components.TicketVenue
import com.lukeneedham.wallet.ui.components.TicketViewer
import com.lukeneedham.wallet.ui.components.ticketDetailsText
import com.lukeneedham.wallet.ui.components.ticketPassesText
import com.lukeneedham.wallet.ui.components.ticketTypeText
import com.lukeneedham.wallet.ui.components.ticketWhenText
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun TicketPageContent(
    state: TicketUiState,
    onBack: () -> Unit,
    onEdit: (ticketId: Long) -> Unit,
    onOpenMap: (String) -> Unit,
    onSectionChange: (TicketSection) -> Unit,
    onRenderPdfRegion: suspend (pageIndex: Int, fullWidthPx: Int, region: Rect) -> ImageBitmap?,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding(),
    ) {
        val item = state.item
        if (item == null) {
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
            val ticket = item.ticket
            PageTopBar(
                title = ticket.title,
                onBack = onBack,
                actions = {
                    IconAction(
                        icon = AppIcons.edit,
                        contentDescription = stringResource(Res.string.edit_action),
                        onClick = { onEdit(ticket.id) },
                    )
                },
            )
            Info(text = stringResource(Res.string.ticket_type_when, ticketTypeText(ticket.type), ticketWhenText(ticket.date, ticket.time)))
            if (ticket.type.hasVenue) {
                TicketVenue(
                    name = ticket.details[TicketDetailField.Venue].orEmpty(),
                    address = ticket.details[TicketDetailField.Address].orEmpty(),
                    onOpenMap = onOpenMap,
                    modifier = Modifier.padding(start = 72.dp, end = 8.dp, bottom = 8.dp),
                )
            } else {
                val detailsText = ticketDetailsText(ticket.type, ticket.details)
                if (detailsText.isNotEmpty()) Info(text = detailsText)
            }
            val passesText = ticketPassesText(ticket.passes)
            if (passesText.isNotEmpty()) Info(text = passesText)
            if (ticket.type.hasJourney) {
                JourneyPlaces(
                    journey = ticket.journey,
                    departureDate = ticket.date,
                    departureTime = ticket.time,
                    onOpenMap = onOpenMap,
                    modifier = Modifier.padding(start = 72.dp, end = 8.dp, bottom = 8.dp),
                )
            }
            val hasCodes = ticket.passCodes.isNotEmpty()
            if (hasCodes) {
                TicketSectionSwitch(
                    section = state.section,
                    codeCount = ticket.passCodes.size,
                    onSelect = onSectionChange,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.colors.card),
            ) {
                if (hasCodes && state.section == TicketSection.Codes) {
                    TicketCodesViewer(codes = ticket.passCodes, images = state.codeImages)
                } else {
                    TicketViewer(
                        kind = ticket.kind,
                        fileUri = item.fileUri,
                        title = ticket.title,
                        pdfPages = if (ticket.kind == TicketKind.Pdf) state.pdfPages else emptyList(),
                        renderPdfRegion = onRenderPdfRegion,
                    )
                }
            }
        }
    }
}

/** A line of small text under the title. */
@Composable
private fun Info(text: String) {
    val theme = AppTheme.current
    BasicText(
        text = text,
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

/** For Android Studio while building the page: a ticket that is a PDF. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketPageContent(
            state = TicketUiState(
                isLoading = false,
                item = TicketPageItem(
                    Ticket(
                        1, "Hamilton", "a", TicketKind.Pdf, TicketType.Theatre, LocalDate(2026, 12, 29), LocalTime(19, 30),
                        details = mapOf(TicketDetailField.Duration to "2h 45m"),
                    ),
                    "",
                ),
            ),
            onBack = {},
            onEdit = {},
            onOpenMap = {},
            onSectionChange = {},
            onRenderPdfRegion = { _, _, _ -> null },
        )
    }
}

/** A museum ticket of two tickets, with its venue and its codes shown. */
@Preview
@Composable
private fun PreviewCodes() {
    val box = PageBox(0.1f, 0.15f, 0.3f, 0.25f)
    AppTheme {
        TicketPageContent(
            state = TicketUiState(
                isLoading = false,
                item = TicketPageItem(
                    Ticket(
                        1, "You Gotta Get A Gimmick: The Paul O'Grady Story", "a", TicketKind.Pdf, TicketType.Museum,
                        LocalDate(2026, 12, 29), LocalTime(14, 0),
                        details = mapOf(
                            TicketDetailField.Venue to "Williamson Art Gallery",
                            TicketDetailField.Address to "Slatey Rd, Oxton, Birkenhead, Prenton CH43 4UE",
                        ),
                        passes = listOf(
                            TicketPass("Luke Needham", listOf(TicketCode("one", TicketCodeKind.Qr, 0, box))),
                            TicketPass("Sam Needham", listOf(TicketCode("two", TicketCodeKind.Qr, 1, box))),
                        ),
                    ),
                    "",
                ),
                section = TicketSection.Codes,
                codeImages = listOf(null, null),
            ),
            onBack = {},
            onEdit = {},
            onOpenMap = {},
            onSectionChange = {},
            onRenderPdfRegion = { _, _, _ -> null },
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
            onSectionChange = {},
            onRenderPdfRegion = { _, _, _ -> null },
        )
    }
}
