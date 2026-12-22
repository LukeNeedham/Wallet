package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalTime

/** What [JourneyExtractor] found: each part is null when nothing usable was found. */
data class ExtractedJourney(
    val origin: TicketPlace? = null,
    val destination: TicketPlace? = null,
    val arrivalTime: LocalTime? = null,
)

/**
 * Finds where a bus, train or flight goes from and to, and when it arrives, in the text of its ticket. It is a guess that the user
 * checks and edits. The places are the text next to the departure time and the arrival time (`22:00 Amsterdam Central Station`, then a
 * `(Bus stop H)` line and the street address); failing that, the two ends of a line like `Amsterdam - London`, or the two airports of
 * a flight written as `Amsterdam (AMS)`.
 */
object JourneyExtractor {

    private val clock = Regex("""(?<![\d:.])(\d{1,2}):(\d{2})(?![\d:])""")
    private val labelledArrival = Regex("""(?i:arriv\w*|arr\.?)\D{0,15}?(\d{1,2}):(\d{2})""")
    private val platformOrGate = Regex("""(?i)\s+(?:platform|gate|terminal|stand|bay)\b.*$""")
    private val leadingNoise = Regex("""^[^\p{L}\p{N}(]+""")
    private val routeLine = Regex("""^(\p{Lu}[\p{L} .'’-]{1,38}?)\s+(?:-|–|—|→|>|(?i:to))\s+(\p{Lu}[\p{L} .'’-]{1,38})$""")
    private val airportCode = Regex("""(\p{Lu}[\p{L} .'’-]{2,30}?)\s*\((\p{Lu}{3})\)""")
    private val onlyClock = Regex("""^\d{1,2}:\d{2}$""")
    private val dayLine = Regex("""^\d{1,2}\s+\p{L}{3,9}\.?(?:\s+\d{4})?$""")
    private val labelledStop = Regex("""(?i)\b(?:bus\s+)?stop\s*[:\-]\s*([^\n,)]{1,40})""")

    /** `Direction London Victoria Coach Station`: where a bus is going, as the bus itself shows it. */
    private val direction = Regex("""(?i)\bdirection\s*:?\s+(\p{Lu}[^\n,(]{2,50}?)\s*$""", RegexOption.MULTILINE)

    private const val maxAddressLookAhead = 3

    /** The first words of lines like `Train to Edinburgh`, which say what the ticket is and not where it starts. */
    private val notAPlace = setOf("train", "bus", "coach", "flight", "ticket", "tickets", "journey", "trip", "return", "single", "back", "tour")

    private class TimeAt(val time: LocalTime, val line: Int, val end: Int)

    fun extract(text: String, type: TicketType, departure: LocalTime?): ExtractedJourney {
        if (!type.hasJourney) return ExtractedJourney()
        val lines = text.lines().map { it.trim() }
        val times = lines.flatMapIndexed { index, line ->
            clock.findAll(line).mapNotNull { match ->
                val hour = match.groupValues[1].toInt()
                val minute = match.groupValues[2].toInt()
                if (hour in 0..23 && minute in 0..59) TimeAt(LocalTime(hour, minute), index, match.range.last + 1) else null
            }.toList()
        }

        val departureAt = times.firstOrNull { it.time == departure } ?: times.firstOrNull()
        val arrivalTime = arrivalTimeOf(text, times, departureAt)
        val arrivalAt = times.firstOrNull { it !== departureAt && it.time == arrivalTime }

        var origin = departureAt?.let { placeAfter(lines, it) }
        var destination = arrivalAt?.let { placeAfter(lines, it) }
        // Both times can be written one under the other with both places under them: the same place is then found for both
        if (origin != null && destination != null && sameName(origin.name, destination.name)) destination = null
        if (type == TicketType.Bus && destination == null) {
            direction.find(text)?.groupValues?.get(1)?.trim()?.takeIf { letterCount(it) >= 3 && !sameName(it, origin?.name.orEmpty()) }
                ?.let { destination = TicketPlace(name = it) }
        }

        if (type == TicketType.Flight && (origin == null || destination == null)) {
            val airports = airportCode.findAll(text).map { TicketPlace(name = "${it.groupValues[1].trim()} (${it.groupValues[2]})") }.toList()
            origin = origin ?: airports.getOrNull(0)
            destination = destination ?: airports.getOrNull(1)
        }
        if (origin == null && type == TicketType.Bus) {
            labelledStop.find(text)?.groupValues?.get(1)?.trim()?.takeIf { it.any(Char::isLetterOrDigit) }
                ?.let { origin = TicketPlace(name = it) }
        }
        if (origin == null || destination == null) {
            lines.firstNotNullOfOrNull { line -> routeLine.matchEntire(line)?.takeIf { it.groupValues[1].lowercase() !in notAPlace } }?.let { route ->
                origin = origin ?: TicketPlace(name = route.groupValues[1].trim())
                destination = destination ?: TicketPlace(name = route.groupValues[2].trim())
            }
        }
        return ExtractedJourney(origin = origin, destination = destination, arrivalTime = arrivalTime)
    }

    /** The time written after `arrives`, else the first time after the departure that is not the departure's own. */
    private fun arrivalTimeOf(text: String, times: List<TimeAt>, departureAt: TimeAt?): LocalTime? {
        labelledArrival.find(text)?.let { match ->
            val hour = match.groupValues[1].toInt()
            val minute = match.groupValues[2].toInt()
            if (hour in 0..23 && minute in 0..59) return LocalTime(hour, minute)
        }
        if (departureAt == null) return null
        return times.drop(times.indexOf(departureAt) + 1).firstOrNull { it.time != departureAt.time }?.time
    }

    /**
     * The place that is written after the time [at]: the rest of its line, or else the next line, then a `(Bus stop H)` line that
     * belongs to its name, and the street address that follows.
     */
    private fun placeAfter(lines: List<String>, at: TimeAt): TicketPlace? {
        val rest = lines[at.line].substring(at.end).trim(' ', '-', '–', '·', '|', ':')
        var nameLine = at.line
        var name = cleanName(rest)
        if (letterCount(name) < 3) {
            // The time is alone on its line, with the day under it (`09:10`, `23 Dec`) or not: the place is the next line that is not a day
            var next = nextNonBlank(lines, at.line + 1)
            // The other time can also be under this one (`22:00`, `09:10`, then both places)
            while (next != null && (dayLine.matches(lines[next]) || onlyClock.matches(lines[next]))) next = nextNonBlank(lines, next + 1)
            nameLine = next ?: return null
            if (clock.containsMatchIn(lines[nameLine])) return null
            name = cleanName(lines[nameLine])
        }
        if (letterCount(name) < 3) return null

        var address = ""
        var cursor = nameLine
        repeat(maxAddressLookAhead) {
            cursor = nextNonBlank(lines, cursor + 1) ?: return@repeat
            val line = lines[cursor]
            when {
                line.startsWith("(") && !name.contains("(") -> name = "$name $line"
                looksLikeAddress(line) && address.isEmpty() -> address = line.replace(leadingNoise, "").trim()
            }
        }
        return TicketPlace(name = name, address = address)
    }

    private fun sameName(a: String, b: String): Boolean =
        a.filter(Char::isLetterOrDigit).equals(b.filter(Char::isLetterOrDigit), ignoreCase = true)

    private fun cleanName(line: String): String = line.replace(platformOrGate, "").replace(leadingNoise, "").trim()

    private fun letterCount(text: String): Int = text.count { it.isLetter() }

    private fun looksLikeAddress(line: String): Boolean = line.any { it.isDigit() } && line.contains(',') && letterCount(line) >= 3

    private fun nextNonBlank(lines: List<String>, from: Int): Int? = (from until lines.size).firstOrNull { lines[it].isNotEmpty() }
}
