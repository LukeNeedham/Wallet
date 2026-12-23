package com.lukeneedham.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.wallet.domain.PassCodes
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.import_analyzing
import com.lukeneedham.wallet.generated.resources.import_check
import com.lukeneedham.wallet.generated.resources.import_codes_found
import com.lukeneedham.wallet.generated.resources.import_failed
import com.lukeneedham.wallet.generated.resources.import_nothing_found
import com.lukeneedham.wallet.generated.resources.import_save
import com.lukeneedham.wallet.generated.resources.import_save_failed
import com.lukeneedham.wallet.generated.resources.import_title
import com.lukeneedham.wallet.generated.resources.import_type_detected
import com.lukeneedham.wallet.generated.resources.loading
import com.lukeneedham.wallet.ui.components.TicketForm
import com.lukeneedham.wallet.ui.components.ticketPassesText
import com.lukeneedham.wallet.ui.components.PageTopBar
import com.lukeneedham.wallet.ui.components.FilledButton
import com.lukeneedham.wallet.ui.components.TicketViewer
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * All of the page's UI: the ticket at the top, to zoom and compare, and below it what was read from it, to check and fix.
 * `internal`: the screenshots of the app use it too.
 */
@Composable
internal fun ImportPageContent(
    state: ImportUiState,
    onTitleChange: (String) -> Unit,
    onTypeChange: (TicketType) -> Unit,
    onDetailChange: (TicketDetailField, String) -> Unit,
    onOriginChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onArrivalDateChange: (String) -> Unit,
    onArrivalTimeChange: (String) -> Unit,
    onZoneChange: (JourneyEnd, String) -> Unit,
    onOpenMap: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onRenderPdfRegion: suspend (pageIndex: Int, fullWidthPx: Int, region: Rect) -> ImageBitmap?,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .imePadding(),
    ) {
        PageTopBar(title = stringResource(Res.string.import_title), onBack = onBack)
        when (state.phase) {
            ImportPhase.Copying -> Message(text = stringResource(Res.string.loading), modifier = Modifier.weight(1f))
            ImportPhase.Failed -> Message(text = stringResource(Res.string.import_failed), modifier = Modifier.weight(1f))
            ImportPhase.Ready -> if (state.extraction == ExtractionStatus.Reading) {
                // The form is not shown, so that nothing is typed into it and then replaced by what is read
                Reading(modifier = Modifier.weight(1f))
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(theme.colors.card),
                ) {
                    TicketViewer(
                        kind = state.kind ?: TicketKind.Image,
                        fileUri = state.fileUri,
                        title = state.title,
                        pdfPages = state.pdfPages,
                        renderPdfRegion = onRenderPdfRegion,
                    )
                }
                Fields(
                    state = state,
                    onTitleChange = onTitleChange,
                    onTypeChange = onTypeChange,
                    onDetailChange = onDetailChange,
                    onOriginChange = onOriginChange,
                    onDestinationChange = onDestinationChange,
                    onArrivalDateChange = onArrivalDateChange,
                    onArrivalTimeChange = onArrivalTimeChange,
                    onZoneChange = onZoneChange,
                    onOpenMap = onOpenMap,
                    onDateChange = onDateChange,
                    onTimeChange = onTimeChange,
                    modifier = Modifier.weight(1f, fill = false),
                )
                FilledButton(
                    text = stringResource(Res.string.import_save),
                    onClick = onSave,
                    isEnabled = state.canSave,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun Fields(
    state: ImportUiState,
    onTitleChange: (String) -> Unit,
    onTypeChange: (TicketType) -> Unit,
    onDetailChange: (TicketDetailField, String) -> Unit,
    onOriginChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onArrivalDateChange: (String) -> Unit,
    onArrivalTimeChange: (String) -> Unit,
    onZoneChange: (JourneyEnd, String) -> Unit,
    onOpenMap: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    modifier: Modifier,
) {
    val theme = AppTheme.current
    val hint = when (state.extraction) {
        ExtractionStatus.Reading -> stringResource(Res.string.import_analyzing)
        ExtractionStatus.Done -> stringResource(Res.string.import_check)
        ExtractionStatus.NothingFound -> stringResource(Res.string.import_nothing_found)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(
            text = hint,
            style = TextStyle(
                color = if (state.extraction == ExtractionStatus.NothingFound) theme.colors.status.warning else theme.colors.text.secondary,
                fontFamily = theme.typefaces.body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        )
        val passesText = ticketPassesText(state.passes)
        if (state.passes.isNotEmpty()) {
            BasicText(
                text = listOf(passesText, stringResource(Res.string.import_codes_found, PassCodes.distinct(state.passes).size))
                    .filter { it.isNotEmpty() }
                    .joinToString(" · "),
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
            )
        }
        TicketForm(
            title = state.title,
            type = state.type,
            dateText = state.dateText,
            timeText = state.timeText,
            isDateInvalid = state.isDateInvalid,
            isTimeInvalid = state.isTimeInvalid,
            onTitleChange = onTitleChange,
            onTypeChange = onTypeChange,
            details = state.details,
            journey = state.journey,
            onDetailChange = onDetailChange,
            onOriginChange = onOriginChange,
            onDestinationChange = onDestinationChange,
            onArrivalDateChange = onArrivalDateChange,
            onArrivalTimeChange = onArrivalTimeChange,
            onZoneChange = onZoneChange,
            onOpenMap = onOpenMap,
            onDateChange = onDateChange,
            onTimeChange = onTimeChange,
            typeHint = if (state.isTypeDetected) stringResource(Res.string.import_type_detected) else null,
        )
        if (state.hasSaveFailed) {
            BasicText(
                text = stringResource(Res.string.import_save_failed),
                style = TextStyle(
                    color = theme.colors.status.failed,
                    fontFamily = theme.typefaces.body,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
            )
        }
    }
}

/** The ticket is being read: its text and a spinner, with no form. */
@Composable
private fun Reading(modifier: Modifier) {
    val theme = AppTheme.current
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = theme.colors.accent.background)
        BasicText(
            text = stringResource(Res.string.import_analyzing),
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

@Composable
private fun Message(text: String, modifier: Modifier) {
    val theme = AppTheme.current
    Box(modifier = modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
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

/** For Android Studio while building the page: the ticket was read. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        ImportPageContent(
            state = ImportUiState(
                phase = ImportPhase.Ready,
                kind = TicketKind.Pdf,
                pdfPages = emptyList(),
                extraction = ExtractionStatus.Done,
                title = "Hamilton",
                type = TicketType.Theatre,
                isTypeDetected = true,
                dateText = "2026-12-29",
                timeText = "19:30",
                canSave = true,
            ),
            onTitleChange = {},
            onTypeChange = {},
            onDetailChange = { _, _ -> },
            onOriginChange = {},
            onDestinationChange = {},
            onArrivalDateChange = {},
            onArrivalTimeChange = {},
            onZoneChange = { _, _ -> },
            onOpenMap = {},
            onDateChange = {},
            onTimeChange = {},
            onSave = {},
            onBack = {},
            onRenderPdfRegion = { _, _, _ -> null },
        )
    }
}

@Preview
@Composable
private fun PreviewReading() {
    AppTheme {
        ImportPageContent(
            state = ImportUiState(phase = ImportPhase.Ready, kind = TicketKind.Pdf, extraction = ExtractionStatus.Reading),
            onTitleChange = {},
            onTypeChange = {},
            onDetailChange = { _, _ -> },
            onOriginChange = {},
            onDestinationChange = {},
            onArrivalDateChange = {},
            onArrivalTimeChange = {},
            onZoneChange = { _, _ -> },
            onOpenMap = {},
            onDateChange = {},
            onTimeChange = {},
            onSave = {},
            onBack = {},
            onRenderPdfRegion = { _, _, _ -> null },
        )
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        ImportPageContent(
            state = ImportUiState(phase = ImportPhase.Failed),
            onTitleChange = {},
            onTypeChange = {},
            onDetailChange = { _, _ -> },
            onOriginChange = {},
            onDestinationChange = {},
            onArrivalDateChange = {},
            onArrivalTimeChange = {},
            onZoneChange = { _, _ -> },
            onOpenMap = {},
            onDateChange = {},
            onTimeChange = {},
            onSave = {},
            onBack = {},
            onRenderPdfRegion = { _, _, _ -> null },
        )
    }
}
