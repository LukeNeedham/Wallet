package com.lukeneedham.wallet.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.EditPageContent
import com.lukeneedham.wallet.ui.EditPhase
import com.lukeneedham.wallet.ui.EditUiState
import com.lukeneedham.wallet.ui.JourneyFields
import com.lukeneedham.wallet.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-EditPage.png. */
@Preview
@Composable
private fun EditPageScreenshot() {
    AppTheme {
        EditPageContent(
            state = EditUiState(
                phase = EditPhase.Ready,
                title = "Bus Amsterdam to London",
                type = TicketType.Bus,
                details = mapOf(
                    TicketDetailField.Operator to "FlixBus",
                    TicketDetailField.Duration to "12h 10m",
                ),
                journey = JourneyFields(
                    originName = "Amsterdam Central Station (Bus stop H)",
                    originZone = "Europe/Amsterdam",
                    originZoneLabel = "Europe/Amsterdam (UTC+01:00)",
                    destinationName = "London Victoria Coach Station",
                    destinationZone = "Europe/London",
                    destinationZoneLabel = "Europe/London (UTC+00:00)",
                    arrivalDateText = "2026-12-23",
                    arrivalTimeText = "09:10",
                ),
                dateText = "2026-12-22",
                timeText = "22:00",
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
