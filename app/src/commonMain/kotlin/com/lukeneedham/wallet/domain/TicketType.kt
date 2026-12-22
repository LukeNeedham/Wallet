package com.lukeneedham.wallet.domain

/**
 * What a ticket is for. Each type belongs to one [group]; [Other] is for what none of the others fits. [detailFields] are the extra
 * fields that the type has, in the order they are shown.
 */
enum class TicketType(val group: TicketGroup, val detailFields: List<TicketDetailField>) {
    Bus(TicketGroup.Travel, listOf(TicketDetailField.Operator, TicketDetailField.Stop, TicketDetailField.Duration)),
    Train(TicketGroup.Travel, listOf(TicketDetailField.Operator, TicketDetailField.Platform, TicketDetailField.Duration)),
    Flight(TicketGroup.Travel, listOf(TicketDetailField.Airline, TicketDetailField.FlightNumber, TicketDetailField.Duration)),
    Concert(TicketGroup.Show, listOf(TicketDetailField.Duration)),
    Theatre(TicketGroup.Show, listOf(TicketDetailField.Duration)),
    Cinema(TicketGroup.Show, listOf(TicketDetailField.Duration)),
    Other(TicketGroup.Other, emptyList()),
    ;

    companion object {
        /** The types of [group], in the order of the menu. */
        fun of(group: TicketGroup): List<TicketType> = entries.filter { it.group == group }
    }
}
