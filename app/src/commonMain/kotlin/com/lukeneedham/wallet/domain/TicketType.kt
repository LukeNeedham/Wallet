package com.lukeneedham.wallet.domain

/**
 * What a ticket is for. Each type belongs to one [group]; [Other] is for what none of the others fits. [detailFields] are the extra
 * fields that the type has, in the order they are shown.
 */
enum class TicketType(val group: TicketGroup, val detailFields: List<TicketDetailField>) {
    Bus(TicketGroup.Travel, listOf(TicketDetailField.Operator, TicketDetailField.Duration)),
    Train(TicketGroup.Travel, listOf(TicketDetailField.Operator, TicketDetailField.Platform, TicketDetailField.Duration)),
    Flight(TicketGroup.Travel, listOf(TicketDetailField.Airline, TicketDetailField.FlightNumber, TicketDetailField.Duration)),
    Concert(TicketGroup.Show, listOf(TicketDetailField.Venue, TicketDetailField.Address, TicketDetailField.Duration)),
    Theatre(TicketGroup.Show, listOf(TicketDetailField.Venue, TicketDetailField.Address, TicketDetailField.Duration)),
    Cinema(TicketGroup.Show, listOf(TicketDetailField.Venue, TicketDetailField.Address, TicketDetailField.Duration)),
    Museum(TicketGroup.Attraction, listOf(TicketDetailField.Venue, TicketDetailField.Address)),
    Other(TicketGroup.Other, emptyList()),
    ;

    /** The type goes from one place to another: it has a journey, with the two places and the times at both ends. */
    val hasJourney: Boolean get() = group == TicketGroup.Travel

    /** The type has a place that it is at, which is shown with a pin that opens it in Google Maps. */
    val hasVenue: Boolean get() = TicketDetailField.Venue in detailFields

    /** The fields of the type that are kept with the ticket: its [detailFields], and the time zone of its venue. */
    val storedDetailFields: List<TicketDetailField>
        get() = if (hasVenue) detailFields + TicketDetailField.TimeZone else detailFields

    companion object {
        /** The types of [group], in the order of the menu. */
        fun of(group: TicketGroup): List<TicketType> = entries.filter { it.group == group }
    }
}
