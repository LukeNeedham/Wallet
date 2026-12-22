package com.lukeneedham.wallet.domain

/**
 * A place that a journey starts or ends at. [name] is what the ticket calls it (`Amsterdam Central Station (Bus stop H)`), [address]
 * its street address when the ticket has one, and [timeZone] the zone it is in (`Europe/Amsterdam`), null until it is found.
 */
data class TicketPlace(
    val name: String = "",
    val address: String = "",
    val timeZone: String? = null,
) {
    val isEmpty: Boolean get() = name.isBlank() && address.isBlank()

    /** What to search for on a map, the most exact first: the address, then the name (with `airport` for a flight). */
    fun searchQueries(type: TicketType): List<String> {
        val byName = if (type == TicketType.Flight && !name.contains("airport", ignoreCase = true)) "$name airport" else name
        return listOf(address, byName).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }
}
