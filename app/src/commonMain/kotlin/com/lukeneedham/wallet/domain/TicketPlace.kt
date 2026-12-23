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

    /**
     * What to search for on a map, the most exact first. A journey searches the address, then the name (with `airport` for a flight). A
     * venue never searches its bare name, which can be the name of a place in another country (and so another time zone): after the
     * address it searches the postcode alone, then the name together with the address.
     */
    fun searchQueries(type: TicketType): List<String> {
        if (type.hasVenue) {
            val postcode = postcodePattern.find(address)?.value
            return listOfNotNull(address, postcode, "$name, $address".takeIf { name.isNotBlank() })
                .map { it.trim().trimEnd(',') }.filter { it.isNotEmpty() }.distinct()
        }
        val byName = if (type == TicketType.Flight && !name.contains("airport", ignoreCase = true)) "$name airport" else name
        return listOf(address, byName).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    private companion object {
        /** A UK postcode (`CH43 4UE`). */
        val postcodePattern = Regex("""\b[A-Z]{1,2}\d[A-Z\d]?\s*\d[A-Z]{2}\b""")
    }
}
