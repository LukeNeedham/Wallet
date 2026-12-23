package com.lukeneedham.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.edit_reread_action
import com.lukeneedham.wallet.generated.resources.edit_reread_done
import com.lukeneedham.wallet.generated.resources.edit_reread_nothing
import com.lukeneedham.wallet.generated.resources.edit_reread_reading
import com.lukeneedham.wallet.generated.resources.edit_save
import com.lukeneedham.wallet.generated.resources.edit_save_failed
import com.lukeneedham.wallet.generated.resources.edit_title
import com.lukeneedham.wallet.generated.resources.loading
import com.lukeneedham.wallet.generated.resources.ticket_not_found
import com.lukeneedham.wallet.ui.components.AppIcons
import com.lukeneedham.wallet.ui.components.FilledButton
import com.lukeneedham.wallet.ui.components.IconAction
import com.lukeneedham.wallet.ui.components.PageTopBar
import com.lukeneedham.wallet.ui.components.ReadingIndicator
import com.lukeneedham.wallet.ui.components.TicketForm
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI: every field of the ticket, to change, and Save below them. `internal`: the screenshots of the app use it too. */
@Composable
internal fun EditPageContent(
    state: EditUiState,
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
    onReread: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .imePadding(),
    ) {
        PageTopBar(
            title = stringResource(Res.string.edit_title),
            onBack = onBack,
            actions = {
                if (state.phase == EditPhase.Ready) {
                    IconAction(
                        icon = AppIcons.refresh,
                        contentDescription = stringResource(Res.string.edit_reread_action),
                        onClick = onReread,
                    )
                }
            },
        )
        when (state.phase) {
            EditPhase.Loading -> Message(text = stringResource(Res.string.loading), modifier = Modifier.weight(1f))
            EditPhase.NotFound -> Message(text = stringResource(Res.string.ticket_not_found), modifier = Modifier.weight(1f))
            EditPhase.Ready -> if (state.reread == RereadStatus.Reading) {
                // The form is not shown while the ticket is read again, so that nothing typed is replaced by what is read
                ReadingIndicator(text = stringResource(Res.string.edit_reread_reading), modifier = Modifier.weight(1f))
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    rereadText(state.reread)?.let { hint ->
                        BasicText(
                            text = hint,
                            modifier = Modifier.padding(bottom = 12.dp),
                            style = TextStyle(
                                color = if (state.reread == RereadStatus.NothingFound) theme.colors.status.warning else theme.colors.text.secondary,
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
                    )
                    if (state.hasSaveFailed) {
                        BasicText(
                            text = stringResource(Res.string.edit_save_failed),
                            modifier = Modifier.padding(top = 12.dp),
                            style = TextStyle(
                                color = theme.colors.status.failed,
                                fontFamily = theme.typefaces.body,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            ),
                        )
                    }
                }
                FilledButton(
                    text = stringResource(Res.string.edit_save),
                    onClick = onSave,
                    isEnabled = state.canSave,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun rereadText(status: RereadStatus): String? = when (status) {
    RereadStatus.Idle -> null
    RereadStatus.Reading -> null
    RereadStatus.Done -> stringResource(Res.string.edit_reread_done)
    RereadStatus.NothingFound -> stringResource(Res.string.edit_reread_nothing)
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

/** For Android Studio while building the page: a ticket to edit. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        EditPageContent(
            state = EditUiState(
                phase = EditPhase.Ready,
                title = "Train to Edinburgh",
                type = TicketType.Train,
                details = mapOf(
                    TicketDetailField.Operator to "LNER",
                    TicketDetailField.Platform to "4",
                    TicketDetailField.Duration to "4h 30m",
                ),
                dateText = "2027-01-03",
                timeText = "08:15",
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
            onReread = {},
            onSave = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewRead() {
    AppTheme {
        EditPageContent(
            state = EditUiState(
                phase = EditPhase.Ready,
                title = "Bus Ams to London",
                type = TicketType.Bus,
                details = mapOf(TicketDetailField.Operator to "FlixBus", TicketDetailField.Duration to "12h 10m"),
                journey = JourneyFields(
                    originName = "Amsterdam Central Station (Bus stop H)",
                    originZoneLabel = "Europe/Amsterdam (UTC+01:00)",
                    destinationName = "London Victoria Coach Station",
                    destinationZoneLabel = "Europe/London (UTC+00:00)",
                    arrivalDateText = "2026-12-23",
                    arrivalTimeText = "09:10",
                ),
                dateText = "2026-12-22",
                timeText = "22:00",
                reread = RereadStatus.Done,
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
            onReread = {},
            onSave = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewReading() {
    AppTheme {
        EditPageContent(
            state = EditUiState(phase = EditPhase.Ready, title = "Bus Ams to London", reread = RereadStatus.Reading),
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
            onReread = {},
            onSave = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewNotFound() {
    AppTheme {
        EditPageContent(
            state = EditUiState(phase = EditPhase.NotFound),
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
            onReread = {},
            onSave = {},
            onBack = {},
        )
    }
}
