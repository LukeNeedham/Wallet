package com.lukeneedham.wallet.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.EditPageContent
import com.lukeneedham.wallet.ui.EditPhase
import com.lukeneedham.wallet.ui.EditUiState
import com.lukeneedham.wallet.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-EditPage.png. */
@Preview
@Composable
private fun EditPageScreenshot() {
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
            onDateChange = {},
            onTimeChange = {},
            onReread = {},
            onSave = {},
            onBack = {},
        )
    }
}
