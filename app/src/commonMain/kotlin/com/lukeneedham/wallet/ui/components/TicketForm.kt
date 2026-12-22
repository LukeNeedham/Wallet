package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.import_date_invalid
import com.lukeneedham.wallet.generated.resources.import_field_date
import com.lukeneedham.wallet.generated.resources.import_field_time
import com.lukeneedham.wallet.generated.resources.import_field_title
import com.lukeneedham.wallet.generated.resources.import_field_type
import com.lukeneedham.wallet.generated.resources.import_time_invalid
import com.lukeneedham.wallet.ui.theme.AppTheme
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The fields of a ticket, to check and edit: the title, the type, the date and the time. Used to add a ticket and to edit one. */
@Composable
internal fun TicketForm(
    title: String,
    type: TicketType,
    dateText: String,
    timeText: String,
    isDateInvalid: Boolean,
    isTimeInvalid: Boolean,
    onTitleChange: (String) -> Unit,
    onTypeChange: (TicketType) -> Unit,
    details: Map<TicketDetailField, String>,
    onDetailChange: (TicketDetailField, String) -> Unit,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    typeHint: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LabeledField(
            label = stringResource(Res.string.import_field_title),
            value = title,
            onValueChange = onTitleChange,
        )
        TicketTypeField(
            label = stringResource(Res.string.import_field_type),
            selected = type,
            onSelect = onTypeChange,
            hint = typeHint,
        )
        // The fields of the type: they come and go as the type is changed
        type.detailFields.forEach { field ->
            LabeledField(
                label = ticketDetailLabel(field),
                value = details[field].orEmpty(),
                onValueChange = { onDetailChange(field, it) },
            )
        }
        LabeledField(
            label = stringResource(Res.string.import_field_date),
            value = dateText,
            onValueChange = onDateChange,
            error = if (isDateInvalid) stringResource(Res.string.import_date_invalid) else null,
        )
        LabeledField(
            label = stringResource(Res.string.import_field_time),
            value = timeText,
            onValueChange = onTimeChange,
            error = if (isTimeInvalid) stringResource(Res.string.import_time_invalid) else null,
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketForm(
            title = "Hamilton",
            type = TicketType.Theatre,
            dateText = "2026-12-29",
            timeText = "19:30",
            isDateInvalid = false,
            isTimeInvalid = false,
            onTitleChange = {},
            onTypeChange = {},
            details = mapOf(TicketDetailField.Duration to "2h 45m"),
            onDetailChange = { _, _ -> },
            onDateChange = {},
            onTimeChange = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
