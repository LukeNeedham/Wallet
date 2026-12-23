package com.lukeneedham.wallet.ui.components

import androidx.compose.runtime.Composable
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.detail_address
import com.lukeneedham.wallet.generated.resources.detail_airline
import com.lukeneedham.wallet.generated.resources.detail_duration
import com.lukeneedham.wallet.generated.resources.detail_duration_short
import com.lukeneedham.wallet.generated.resources.detail_flight_number
import com.lukeneedham.wallet.generated.resources.detail_format
import com.lukeneedham.wallet.generated.resources.detail_operator
import com.lukeneedham.wallet.generated.resources.detail_platform
import com.lukeneedham.wallet.generated.resources.detail_separator
import com.lukeneedham.wallet.generated.resources.detail_time_zone
import com.lukeneedham.wallet.generated.resources.detail_venue
import org.jetbrains.compose.resources.stringResource

/** The label of the box of [field]: `Platform`. */
@Composable
internal fun ticketDetailLabel(field: TicketDetailField): String = stringResource(
    when (field) {
        TicketDetailField.Airline -> Res.string.detail_airline
        TicketDetailField.FlightNumber -> Res.string.detail_flight_number
        TicketDetailField.Operator -> Res.string.detail_operator
        TicketDetailField.Platform -> Res.string.detail_platform
        TicketDetailField.Duration -> Res.string.detail_duration
        TicketDetailField.Venue -> Res.string.detail_venue
        TicketDetailField.Address -> Res.string.detail_address
        TicketDetailField.TimeZone -> Res.string.detail_time_zone
    },
)

/** The details of a ticket of [type] to read in one line: `Airline: Ryanair · Flight number: FR123`. Empty when there are none. */
@Composable
internal fun ticketDetailsText(type: TicketType, details: Map<TicketDetailField, String>): String {
    var text = ""
    // The venue has its own place on the ticket page
    for (field in type.detailFields - setOf(TicketDetailField.Venue, TicketDetailField.Address)) {
        val value = details[field]?.takeIf { it.isNotBlank() } ?: continue
        val label = if (field == TicketDetailField.Duration) stringResource(Res.string.detail_duration_short) else ticketDetailLabel(field)
        val part = stringResource(Res.string.detail_format, label, value)
        text = if (text.isEmpty()) part else stringResource(Res.string.detail_separator, text, part)
    }
    return text
}
