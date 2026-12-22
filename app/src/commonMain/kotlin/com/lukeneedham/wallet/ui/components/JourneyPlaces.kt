package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.Journey
import com.lukeneedham.wallet.domain.JourneyCalculator
import com.lukeneedham.wallet.domain.MapLink
import com.lukeneedham.wallet.domain.TicketPlace
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.detail_separator
import com.lukeneedham.wallet.generated.resources.journey_arrives
import com.lukeneedham.wallet.generated.resources.journey_departs
import com.lukeneedham.wallet.generated.resources.map_action
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The two ends of a journey, to read: each place with when the ticket leaves it or arrives there, in the time zone of the place, and
 * a pin that opens the place in Google Maps through [onOpenMap]. A place that the ticket does not name is left out.
 */
@Composable
internal fun JourneyPlaces(
    journey: Journey,
    departureDate: LocalDate,
    departureTime: LocalTime?,
    onOpenMap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrivalDate = journey.arrivalDate
    val arrivalTime = journey.arrivalTime
    Column(modifier = modifier.fillMaxWidth()) {
        PlaceRow(
            place = journey.origin,
            whenText = stringResource(
                Res.string.journey_departs,
                ticketWhenText(departureDate, departureTime),
            ),
            zoneLabel = departureTime?.let { JourneyCalculator.zoneLabel(journey.origin.timeZone, departureDate, it) },
            onOpenMap = onOpenMap,
        )
        PlaceRow(
            place = journey.destination,
            whenText = if (arrivalDate != null && arrivalTime != null) {
                stringResource(Res.string.journey_arrives, ticketWhenText(arrivalDate, arrivalTime))
            } else {
                null
            },
            zoneLabel = if (arrivalDate != null && arrivalTime != null) {
                JourneyCalculator.zoneLabel(journey.destination.timeZone, arrivalDate, arrivalTime)
            } else {
                null
            },
            onOpenMap = onOpenMap,
        )
    }
}

@Composable
private fun PlaceRow(
    place: TicketPlace,
    whenText: String?,
    zoneLabel: String?,
    onOpenMap: (String) -> Unit,
) {
    if (place.isEmpty) return
    val theme = AppTheme.current
    val mapUrl = MapLink.url(place.name, place.address)
    val mapDescription = stringResource(Res.string.map_action)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
            BasicText(
                text = place.name.ifBlank { place.address },
                style = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            val whenLine = when {
                whenText != null && zoneLabel != null -> stringResource(Res.string.detail_separator, whenText, zoneLabel)
                else -> whenText ?: zoneLabel
            }
            if (whenLine != null) {
                BasicText(
                    text = whenLine,
                    style = TextStyle(
                        color = theme.colors.text.secondary,
                        fontFamily = theme.typefaces.body,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }
        }
        IconAction(
            icon = AppIcons.pin,
            contentDescription = mapDescription,
            onClick = { mapUrl?.let(onOpenMap) },
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        JourneyPlaces(
            journey = Journey(
                origin = TicketPlace("Amsterdam Central Station (Bus stop H)", "De Ruijterkade, 1012 AB Amsterdam", "Europe/Amsterdam"),
                destination = TicketPlace("London Victoria Coach Station", "164 Buckingham Palace Road, London", "Europe/London"),
                arrivalDate = LocalDate(2026, 12, 23),
                arrivalTime = LocalTime(9, 10),
            ),
            departureDate = LocalDate(2026, 12, 22),
            departureTime = LocalTime(22, 0),
            onOpenMap = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
