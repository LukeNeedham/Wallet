package com.lukeneedham.wallet.domain

/**
 * Finds the extra fields of a type of ticket in its text: the airline and the flight number of a flight, the operator and the
 * platform of a train, and so on. Each field is left out when nothing usable was found. It is a guess that the user checks and edits.
 */
object TicketDetailExtractor {

    fun extract(text: String, type: TicketType): Map<TicketDetailField, String> {
        val found = linkedMapOf<TicketDetailField, String>()
        for (field in type.detailFields) {
            val value = when (field) {
                TicketDetailField.Airline -> findAirline(text)
                TicketDetailField.FlightNumber -> findFlightNumber(text)
                TicketDetailField.Operator -> findOperator(text, type)
                TicketDetailField.Platform -> platform.find(text)?.groupValues?.get(1)
                TicketDetailField.Duration -> findDuration(text)
                TicketDetailField.Venue -> findVenueAndAddress(text)?.first
                TicketDetailField.Address -> findVenueAndAddress(text)?.second
                // Found from the venue by a map search, never from the text
                TicketDetailField.TimeZone -> null
            }
            if (value != null) found[field] = value
        }
        return found
    }

    private val airlineNames = listOf(
        "British Airways", "Virgin Atlantic", "Qatar Airways", "Turkish Airlines", "American Airlines", "Singapore Airlines",
        "Air France", "Aer Lingus", "Wizz Air", "Ryanair", "easyJet", "Jet2", "Lufthansa", "Emirates", "Etihad", "KLM", "Iberia",
        "Vueling", "Norwegian", "Finnair", "Delta", "United", "Qantas", "Loganair", "Eurowings", "TAP Portugal",
    )
    private val knownAirline = Regex("""\b(${airlineNames.joinToString("|") { Regex.escape(it) }})\b""", RegexOption.IGNORE_CASE)
    private val airlineSuffix = Regex("""\b((?:(?:[A-Z][a-z&]+|[A-Z]{2,})\s){1,2}(?:Airways|Airlines|AIRWAYS|AIRLINES))\b""")

    private val labelledFlightNumber =
        Regex("""(?i:flight)\s*(?i:no\.?|number|nr)?\s*[:#]?\s*([A-Z][A-Z0-9]|[0-9][A-Z])\s?(\d{1,4})\b""")
    private val plainFlightNumber = Regex("""\b([A-Z][A-Z0-9]|[0-9][A-Z])\s?(\d{3,4})\b""")

    private val platform = Regex("""(?i:platform|plat\.?)\s*(?i:no\.?|number)?\s*[:#]?\s*(\d{1,2}[A-Za-z]?)\b""")

    private val trainOperators = listOf(
        "Avanti West Coast", "Great Western Railway", "TransPennine Express", "East Midlands Railway", "Greater Anglia",
        "Chiltern Railways", "Caledonian Sleeper", "Grand Central", "Elizabeth line", "Deutsche Bahn", "CrossCountry", "Southeastern",
        "Thameslink", "Merseyrail", "Hull Trains", "Eurostar", "ScotRail", "Southern", "Northern", "Trenitalia", "Amtrak", "LNER", "GWR",
        "SNCF", "Lumo", "c2c",
    )
    private val busOperators = listOf(
        "National Express", "Stagecoach", "FlixBus", "Megabus", "Arriva", "First Bus", "Go-Ahead", "Lothian", "Citylink", "Greyhound",
        "Metrobus", "Transdev", "Whippet",
    )
    private val genericOperator =
        Regex("""(?i:operated by|operator|carrier|train company|operating company)\s*[:\-]?\s*([^\n,.;]{2,40})""")

    private val durationLabel =
        Regex("""(?i:duration|journey time|travel time|flight time|running time|run time|runtime)\s*[:\-]?\s*(?i:approx\.?|approximately|about)?\s*([^\n]{1,25})""")
    private val hoursMinutes = Regex("""(?i)(\d{1,2})\s*(?:h|hr|hrs|hour|hours)\b\.?\s*(?:(\d{1,2})\s*(?:m|min|mins|minute|minutes)\b)?""")
    private val minutesOnly = Regex("""(?i)(\d{1,3})\s*(?:min|mins|minutes)\b""")
    private val clockDuration = Regex("""(?i)(\d{1,2}):(\d{2})\s*(?:hrs?|h)\b""")

    /** A UK postcode (`CH43 4UE`). */
    private val postcode = Regex("""\b[A-Z]{1,2}\d[A-Z\d]?\s*\d[A-Z]{2}\b""")

    /**
     * The place of a venue ticket: the address is the line that ends in a postcode, or failing that has two commas (`Slatey Rd, Oxton,
     * Birkenhead`), and the venue is the name on the line above it. Null when there is no address.
     */
    private fun findVenueAndAddress(text: String): Pair<String?, String>? {
        val lines = text.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        val index = lines.indexOfFirst { postcode.containsMatchIn(it) }.takeIf { it >= 0 }
            ?: lines.indexOfFirst { line -> line.count { it == ',' } >= 2 && line.any(Char::isDigit) }.takeIf { it >= 0 }
            ?: return null
        val venue = lines.getOrNull(index - 1)?.takeIf { line -> line.count { it.isLetter() } >= 4 && !line.endsWith(":") && line.none(Char::isDigit) }
        return venue to lines[index]
    }

    private fun findAirline(text: String): String? {
        knownAirline.find(text)?.let { match ->
            return airlineNames.first { it.equals(match.value, ignoreCase = true) }
        }
        return airlineSuffix.find(text)?.groupValues?.get(1)?.trim()
    }

    private fun findFlightNumber(text: String): String? {
        val match = labelledFlightNumber.find(text) ?: plainFlightNumber.find(text) ?: return null
        val (code, number) = match.destructured
        return code.uppercase() + number
    }

    private fun findOperator(text: String, type: TicketType): String? {
        val names = if (type == TicketType.Train) trainOperators else busOperators
        val known = Regex("""\b(${names.joinToString("|") { Regex.escape(it) }})\b""", RegexOption.IGNORE_CASE).find(text)
        if (known != null) return names.first { it.equals(known.value, ignoreCase = true) }
        return genericOperator.find(text)?.groupValues?.get(1)?.trim()?.takeIf { it.any(Char::isLetter) }
    }

    /** The length written on the ticket. A journey that has no written length gets it worked out from its two times, by [JourneyCalculator]. */
    private fun findDuration(text: String): String? {
        durationLabel.find(text)?.let { label -> parseDuration(label.groupValues[1], allowMinutesOnly = true)?.let { return it } }
        return parseDuration(text, allowMinutesOnly = false)
    }

    /** `2h 30m`, `2h` or `45 min`; null when [text] holds no length of time. */
    private fun parseDuration(text: String, allowMinutesOnly: Boolean): String? {
        clockDuration.find(text)?.let { match ->
            val (hours, minutes) = match.destructured
            return if (minutes == "00") "${hours.toInt()}h" else "${hours.toInt()}h ${minutes.toInt()}m"
        }
        hoursMinutes.find(text)?.let { match ->
            val (hours, minutes) = match.destructured
            return if (minutes.isEmpty()) "${hours.toInt()}h" else "${hours.toInt()}h ${minutes.toInt()}m"
        }
        if (allowMinutesOnly) minutesOnly.find(text)?.let { return "${it.groupValues[1].toInt()} min" }
        return null
    }
}
