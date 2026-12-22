package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.TicketPlace

/**
 * What the boxes of a journey say: the two places, and the arrival. The rest is worked out from them and from the date and the time of
 * the departure by [JourneyFieldsLogic].
 */
data class JourneyFields(
    val originName: String = "",
    val originAddress: String = "",
    /** The time zone of the origin (`Europe/Amsterdam`), null until it is found. */
    val originZone: String? = null,
    val destinationName: String = "",
    val destinationAddress: String = "",
    val destinationZone: String? = null,
    /** What the user sees in the arrival date box: `2026-12-23`. */
    val arrivalDateText: String = "",
    /** What the user sees in the arrival time box: `09:10`, in the time zone of the destination. */
    val arrivalTimeText: String = "",
    /** The user wrote the arrival date: it is not worked out from the times any more. */
    val isArrivalDateEdited: Boolean = false,
    val isArrivalDateInvalid: Boolean = false,
    val isArrivalTimeInvalid: Boolean = false,
    /** The time zone of the origin and its distance from UTC at the departure: `Europe/Amsterdam (UTC+01:00)`. */
    val originZoneLabel: String? = null,
    val destinationZoneLabel: String? = null,
    /** The length of the journey worked out from the two times and the two zones; null while something is missing. */
    val calculatedDuration: String? = null,
) {
    fun place(end: JourneyEnd): TicketPlace = when (end) {
        JourneyEnd.Origin -> TicketPlace(originName, originAddress, originZone)
        JourneyEnd.Destination -> TicketPlace(destinationName, destinationAddress, destinationZone)
    }

    fun withZone(end: JourneyEnd, zone: String?): JourneyFields = when (end) {
        JourneyEnd.Origin -> copy(originZone = zone)
        JourneyEnd.Destination -> copy(destinationZone = zone)
    }
}
