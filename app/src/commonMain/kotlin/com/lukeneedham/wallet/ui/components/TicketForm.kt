package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lukeneedham.wallet.domain.MapLink
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.import_date_invalid
import com.lukeneedham.wallet.generated.resources.import_field_date
import com.lukeneedham.wallet.generated.resources.import_field_time
import com.lukeneedham.wallet.generated.resources.import_field_title
import com.lukeneedham.wallet.generated.resources.import_field_type
import com.lukeneedham.wallet.generated.resources.import_time_invalid
import com.lukeneedham.wallet.generated.resources.journey_field_arrival_date
import com.lukeneedham.wallet.generated.resources.journey_field_arrival_time
import com.lukeneedham.wallet.generated.resources.journey_field_destination
import com.lukeneedham.wallet.generated.resources.journey_field_origin
import com.lukeneedham.wallet.generated.resources.journey_zone
import com.lukeneedham.wallet.generated.resources.map_action
import com.lukeneedham.wallet.ui.JourneyFields
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The fields of a ticket, to check and edit: the title, the type, the fields of the type, the date and the time. A bus, a train or a
 * flight also has the two places (each with a pin that opens it in Google Maps, through [onOpenMap]) and the arrival. Used to add a
 * ticket and to edit one.
 */
@Composable
internal fun TicketForm(
    title: String,
    type: TicketType,
    dateText: String,
    timeText: String,
    isDateInvalid: Boolean,
    isTimeInvalid: Boolean,
    details: Map<TicketDetailField, String>,
    journey: JourneyFields,
    onTitleChange: (String) -> Unit,
    onTypeChange: (TicketType) -> Unit,
    onDetailChange: (TicketDetailField, String) -> Unit,
    onOriginChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onArrivalDateChange: (String) -> Unit,
    onArrivalTimeChange: (String) -> Unit,
    onOpenMap: (String) -> Unit,
    modifier: Modifier = Modifier,
    typeHint: String? = null,
) {
    // The length is below the times that it comes from
    val fields = type.detailFields.filter { it != TicketDetailField.Duration }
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
        fields.forEach { field ->
            LabeledField(
                label = ticketDetailLabel(field),
                value = details[field].orEmpty(),
                onValueChange = { onDetailChange(field, it) },
            )
        }
        if (type.hasJourney) {
            PlaceField(
                label = stringResource(Res.string.journey_field_origin),
                name = journey.originName,
                address = journey.originAddress,
                zoneLabel = journey.originZoneLabel,
                onNameChange = onOriginChange,
                onOpenMap = onOpenMap,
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
        if (type.hasJourney) {
            PlaceField(
                label = stringResource(Res.string.journey_field_destination),
                name = journey.destinationName,
                address = journey.destinationAddress,
                zoneLabel = journey.destinationZoneLabel,
                onNameChange = onDestinationChange,
                onOpenMap = onOpenMap,
            )
            LabeledField(
                label = stringResource(Res.string.journey_field_arrival_date),
                value = journey.arrivalDateText,
                onValueChange = onArrivalDateChange,
                error = if (journey.isArrivalDateInvalid) stringResource(Res.string.import_date_invalid) else null,
            )
            LabeledField(
                label = stringResource(Res.string.journey_field_arrival_time),
                value = journey.arrivalTimeText,
                onValueChange = onArrivalTimeChange,
                error = if (journey.isArrivalTimeInvalid) stringResource(Res.string.import_time_invalid) else null,
            )
        }
        if (TicketDetailField.Duration in type.detailFields) {
            LabeledField(
                label = ticketDetailLabel(TicketDetailField.Duration),
                value = details[TicketDetailField.Duration].orEmpty(),
                onValueChange = { onDetailChange(TicketDetailField.Duration, it) },
            )
        }
    }
}

/** A box for a place, with the time zone it is in under it, and a pin at its end that opens the place in Google Maps. */
@Composable
private fun PlaceField(
    label: String,
    name: String,
    address: String,
    zoneLabel: String?,
    onNameChange: (String) -> Unit,
    onOpenMap: (String) -> Unit,
) {
    val mapUrl = MapLink.url(name, address)
    val mapDescription = stringResource(Res.string.map_action)
    LabeledField(
        label = label,
        value = name,
        onValueChange = onNameChange,
        hint = zoneLabel?.let { stringResource(Res.string.journey_zone, it) },
        trailing = {
            IconAction(
                icon = AppIcons.pin,
                contentDescription = mapDescription,
                onClick = { mapUrl?.let(onOpenMap) },
            )
        },
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketForm(
            title = "Bus Ams to London",
            type = TicketType.Bus,
            dateText = "2026-12-22",
            timeText = "22:00",
            isDateInvalid = false,
            isTimeInvalid = false,
            details = mapOf(TicketDetailField.Operator to "FlixBus", TicketDetailField.Duration to "12h 10m"),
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
            onTitleChange = {},
            onTypeChange = {},
            onDetailChange = { _, _ -> },
            onOriginChange = {},
            onDestinationChange = {},
            onDateChange = {},
            onTimeChange = {},
            onArrivalDateChange = {},
            onArrivalTimeChange = {},
            onOpenMap = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
