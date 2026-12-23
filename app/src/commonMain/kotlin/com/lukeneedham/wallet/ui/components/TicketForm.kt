package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lukeneedham.wallet.domain.JourneyCalculator
import com.lukeneedham.wallet.domain.MapLink
import com.lukeneedham.wallet.domain.TicketInput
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
import com.lukeneedham.wallet.generated.resources.journey_duration_calculated
import com.lukeneedham.wallet.generated.resources.journey_zone
import com.lukeneedham.wallet.generated.resources.journey_zone_unknown
import com.lukeneedham.wallet.generated.resources.map_action
import com.lukeneedham.wallet.ui.JourneyEnd
import com.lukeneedham.wallet.ui.JourneyFields
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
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
    onZoneChange: (JourneyEnd, String) -> Unit,
    onOpenMap: (String) -> Unit,
    modifier: Modifier = Modifier,
    typeHint: String? = null,
) {
    // The length is below the times that it comes from
    val fields = type.detailFields.filter { it != TicketDetailField.Duration }
    val zoneIds = remember { TimeZone.availableZoneIds.sorted() }
    val departureDate = TicketInput.parseDate(dateText)
    val departureTime = TicketInput.parseTime(timeText)
    // Each zone is listed with its distance from UTC when the ticket leaves it, or arrives there
    val originZones = remember(zoneIds, departureDate, departureTime) { zoneOptions(zoneIds, departureDate, departureTime) }
    val arrivalDate = TicketInput.parseDate(journey.arrivalDateText) ?: departureDate
    val arrivalTime = TicketInput.parseTime(journey.arrivalTimeText)
    val destinationZones = remember(zoneIds, arrivalDate, arrivalTime) { zoneOptions(zoneIds, arrivalDate, arrivalTime) }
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
                zone = journey.originZone,
                zoneLabel = journey.originZoneLabel,
                zones = originZones,
                onNameChange = onOriginChange,
                onZoneChange = { onZoneChange(JourneyEnd.Origin, it) },
                onOpenMap = onOpenMap,
            )
        }
        LabeledField(
            label = stringResource(Res.string.import_field_date),
            value = dateText,
            onValueChange = onDateChange,
            error = if (isDateInvalid) stringResource(Res.string.import_date_invalid) else null,
        )
        TimeField(
            label = stringResource(Res.string.import_field_time),
            value = timeText,
            onValueChange = onTimeChange,
            error = if (isTimeInvalid) stringResource(Res.string.import_time_invalid) else null,
        )
        if (!type.hasJourney && (dateText.isNotBlank() || timeText.isNotBlank())) {
            // A ticket with a date or a time has the zone they are in, found from its venue when it has one and always to be changed
            ZoneField(
                label = stringResource(Res.string.journey_zone),
                selected = journey.originZone,
                selectedText = originZones.firstOrNull { it.id == journey.originZone }?.label
                    ?: journey.originZone ?: stringResource(Res.string.journey_zone_unknown),
                options = originZones,
                onSelect = { onZoneChange(JourneyEnd.Origin, it) },
            )
        }
        if (type.hasJourney) {
            PlaceField(
                label = stringResource(Res.string.journey_field_destination),
                name = journey.destinationName,
                address = journey.destinationAddress,
                zone = journey.destinationZone,
                zoneLabel = journey.destinationZoneLabel,
                zones = destinationZones,
                onNameChange = onDestinationChange,
                onZoneChange = { onZoneChange(JourneyEnd.Destination, it) },
                onOpenMap = onOpenMap,
            )
            LabeledField(
                label = stringResource(Res.string.journey_field_arrival_date),
                value = journey.arrivalDateText,
                onValueChange = onArrivalDateChange,
                error = if (journey.isArrivalDateInvalid) stringResource(Res.string.import_date_invalid) else null,
            )
            TimeField(
                label = stringResource(Res.string.journey_field_arrival_time),
                value = journey.arrivalTimeText,
                onValueChange = onArrivalTimeChange,
                error = if (journey.isArrivalTimeInvalid) stringResource(Res.string.import_time_invalid) else null,
            )
        }
        if (TicketDetailField.Duration in type.detailFields) {
            if (type.hasJourney) {
                // The length of a journey is always the distance between the departure and the arrival: it is shown, never written
                val duration = journey.calculatedDuration ?: details[TicketDetailField.Duration].orEmpty()
                if (duration.isNotBlank()) {
                    ComputedField(
                        label = ticketDetailLabel(TicketDetailField.Duration),
                        value = duration,
                        explanation = stringResource(Res.string.journey_duration_calculated),
                    )
                }
            } else {
                LabeledField(
                    label = ticketDetailLabel(TicketDetailField.Duration),
                    value = details[TicketDetailField.Duration].orEmpty(),
                    onValueChange = { onDetailChange(TicketDetailField.Duration, it) },
                )
            }
        }
    }
}

/** [zoneIds] as options, each with its distance from UTC on [date] at [time] (a day in winter at noon when the ticket has none). */
private fun zoneOptions(zoneIds: List<String>, date: LocalDate?, time: LocalTime?): List<ZoneOption> {
    val day = date ?: LocalDate(2026, 1, 1)
    val moment = time ?: LocalTime(12, 0)
    return zoneIds.map { ZoneOption(it, JourneyCalculator.zoneLabel(it, day, moment) ?: it) }
}

/**
 * A box for a place, with a pin at its end that opens the place in Google Maps, and under it the drop-down of the time zone the place
 * is in: the one that was found, or the one the user picks from all the zones when it is wrong.
 */
@Composable
private fun PlaceField(
    label: String,
    name: String,
    address: String,
    zone: String?,
    zoneLabel: String?,
    zones: List<ZoneOption>,
    onNameChange: (String) -> Unit,
    onZoneChange: (String) -> Unit,
    onOpenMap: (String) -> Unit,
) {
    val mapUrl = MapLink.url(name, address)
    val mapDescription = stringResource(Res.string.map_action)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LabeledField(
            label = label,
            value = name,
            onValueChange = onNameChange,
            trailing = {
                IconAction(
                    icon = AppIcons.pin,
                    contentDescription = mapDescription,
                    onClick = { mapUrl?.let(onOpenMap) },
                )
            },
        )
        ZoneField(
            label = stringResource(Res.string.journey_zone),
            selected = zone,
            // The label of the ticket's own date and time when it has them, else the offset on the day the list shows
            selectedText = zoneLabel ?: zones.firstOrNull { it.id == zone }?.label ?: zone ?: stringResource(Res.string.journey_zone_unknown),
            options = zones,
            onSelect = onZoneChange,
        )
    }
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
            onZoneChange = { _, _ -> },
            onOpenMap = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
