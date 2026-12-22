package com.lukeneedham.wallet.domain

/** What a ticket is for. Each type belongs to one [group]; [Other] is for what none of the others fits. */
enum class TicketType(val group: TicketGroup) {
    Bus(TicketGroup.Travel),
    Train(TicketGroup.Travel),
    Flight(TicketGroup.Travel),
    Concert(TicketGroup.Show),
    Theatre(TicketGroup.Show),
    Cinema(TicketGroup.Show),
    Other(TicketGroup.Other),
    ;

    companion object {
        /** The types of [group], in the order of the menu. */
        fun of(group: TicketGroup): List<TicketType> = entries.filter { it.group == group }
    }
}
