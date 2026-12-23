package com.lukeneedham.wallet.domain

/** A piece of information that only some types of ticket have: the platform of a train, the flight number of a flight, and so on. */
enum class TicketDetailField { Airline, FlightNumber, Operator, Platform, Duration, Venue, Address }
