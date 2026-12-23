package com.lukeneedham.wallet.domain

/**
 * A piece of information that only some types of ticket have: the platform of a train, the flight number of a flight, and so on.
 * [TimeZone] is the zone of the venue (`Europe/London`): it is found from the venue, never typed, so it is in no type's detail fields.
 */
enum class TicketDetailField { Airline, FlightNumber, Operator, Platform, Duration, Venue, Address, TimeZone }
