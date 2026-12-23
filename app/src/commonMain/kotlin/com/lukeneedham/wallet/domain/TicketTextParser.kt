package com.lukeneedham.wallet.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

/**
 * Finds the title, the date and the time of an event in the text of a ticket (read from the PDF or the image).
 *
 * It is a guess that the user checks and edits, so it only has to be right most of the time. It is pure, so [today] is passed in:
 * a date is taken from the dates that are today or later when there are some (a ticket also holds the date it was bought), and a
 * date with no year is the next time that day comes round.
 */
object TicketTextParser {

    private const val monthNames =
        "january|february|march|april|may|june|july|august|september|october|november|december|jan|feb|mar|apr|jun|jul|aug|sept|sep|oct|nov|dec"

    private val isoDate = Regex("""\b(\d{4})-(\d{1,2})-(\d{1,2})\b""")
    private val numericDate = Regex("""\b(\d{1,2})[/.\-](\d{1,2})[/.\-](\d{4}|\d{2})\b""")
    private val dayFirstDate = Regex(
        """\b(\d{1,2})(?:st|nd|rd|th)?[ \-]+(?:of\s+)?($monthNames)\b\.?(?:,?\s+(\d{4})\b)?""",
        RegexOption.IGNORE_CASE,
    )
    private val monthFirstDate = Regex(
        """\b($monthNames)\b\.?\s+(\d{1,2})(?:st|nd|rd|th)?\b(?:,?\s+(\d{4})\b)?""",
        RegexOption.IGNORE_CASE,
    )

    // The am or pm is a word of its own: the "Am" of "22:00 Amsterdam" is not a meridiem, which would make the time invalid and lose it
    private val clockTime = Regex("""(?<![\d:.])([01]?\d|2[0-3]):([0-5]\d)(?::[0-5]\d)?(?:\s*(am|pm)\b)?(?![\d:])""", RegexOption.IGNORE_CASE)
    private val hourTime = Regex("""(?<![\d:.])(1[0-2]|0?[1-9])\s*(am|pm)\b""", RegexOption.IGNORE_CASE)

    private val timeOrDateOnly = Regex("""^[\d\s:./\-,apm]*$""", RegexOption.IGNORE_CASE)

    /** How far from the date a time is still taken to belong to it. */
    private const val timeNearDate = 80

    private const val maxTitleLength = 80

    fun parse(text: String, today: LocalDate): ExtractedTicket {
        val dates = findDates(text, today)
        val type = TicketTypeDetector.detect(text)
        val upcoming = dates.firstOrNull { it.date >= today }
        val chosenDate = (if (type?.hasJourney == true) departureBefore(dates, upcoming) else null) ?: upcoming ?: dates.firstOrNull()
        val time = findTime(text, chosenDate?.position)
        return ExtractedTicket(
            title = findTitle(text, chosenDate?.position, type),
            date = chosenDate?.date,
            time = time,
            type = type,
            details = type?.let { TicketDetailExtractor.extract(text, it) }.orEmpty(),
            journey = type?.let { JourneyExtractor.extract(text, it, time) } ?: ExtractedJourney(),
        )
    }

    private class FoundDate(val date: LocalDate, val position: Int)

    /**
     * A journey that leaves one evening and arrives the next morning writes both days, and once the first day is over only the arrival
     * is "today or later": the departure is then the day written just before it. Null when the date before [upcoming] is not the day before.
     */
    private fun departureBefore(dates: List<FoundDate>, upcoming: FoundDate?): FoundDate? {
        if (upcoming == null) return null
        val before = dates.getOrNull(dates.indexOf(upcoming) - 1) ?: return null
        return before.takeIf { it.date.plus(1, DateTimeUnit.DAY) == upcoming.date }
    }

    private class FoundTime(val time: LocalTime, val position: Int)

    private fun findDates(text: String, today: LocalDate): List<FoundDate> {
        val found = mutableListOf<FoundDate>()

        isoDate.findAll(text).forEach { match ->
            val (year, month, day) = match.destructured
            dateOrNull(year.toInt(), month.toInt(), day.toInt())?.let { found += FoundDate(it, match.range.first) }
        }

        numericDate.findAll(text).forEach { match ->
            val (first, second, yearText) = match.destructured
            val year = if (yearText.length == 2) 2000 + yearText.toInt() else yearText.toInt()
            // Day first, as in the UK, unless only the other order can be a date (12/25/2026)
            val dayFirst = second.toInt() <= 12 || first.toInt() > 12
            val date = if (dayFirst) dateOrNull(year, second.toInt(), first.toInt()) else dateOrNull(year, first.toInt(), second.toInt())
            date?.let { found += FoundDate(it, match.range.first) }
        }

        dayFirstDate.findAll(text).forEach { match ->
            val (dayText, monthText, yearText) = match.destructured
            dateWithOptionalYear(dayText.toInt(), monthText, yearText, today)?.let { found += FoundDate(it, match.range.first) }
        }

        monthFirstDate.findAll(text).forEach { match ->
            val (monthText, dayText, yearText) = match.destructured
            dateWithOptionalYear(dayText.toInt(), monthText, yearText, today)?.let { found += FoundDate(it, match.range.first) }
        }

        return found.sortedBy { it.position }
    }

    private fun dateWithOptionalYear(day: Int, monthText: String, yearText: String, today: LocalDate): LocalDate? {
        val month = monthNumber(monthText) ?: return null
        if (yearText.isNotEmpty()) return dateOrNull(yearText.toInt(), month, day)
        val thisYear = dateOrNull(today.year, month, day) ?: return null
        return if (thisYear >= today) thisYear else dateOrNull(today.year + 1, month, day)
    }

    private fun monthNumber(name: String): Int? {
        val index = listOf("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec")
            .indexOf(name.lowercase().take(3))
        return if (index < 0) null else index + 1
    }

    private fun dateOrNull(year: Int, month: Int, day: Int): LocalDate? {
        if (year !in 1990..2100) return null
        return try {
            LocalDate(year, month, day)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun findTime(text: String, datePosition: Int?): LocalTime? {
        val found = mutableListOf<FoundTime>()

        clockTime.findAll(text).forEach { match ->
            val (hourText, minuteText, meridiem) = match.destructured
            toTime(hourText.toInt(), minuteText.toInt(), meridiem)?.let { found += FoundTime(it, match.range.first) }
        }
        hourTime.findAll(text).forEach { match ->
            val (hourText, meridiem) = match.destructured
            toTime(hourText.toInt(), 0, meridiem)?.let { found += FoundTime(it, match.range.first) }
        }

        val inOrder = found.sortedBy { it.position }
        if (datePosition != null) {
            val nearest = inOrder.filter { kotlin.math.abs(it.position - datePosition) <= timeNearDate }
                .minByOrNull { kotlin.math.abs(it.position - datePosition) }
            if (nearest != null) return nearest.time
        }
        return inOrder.firstOrNull()?.time
    }

    private fun toTime(hour: Int, minute: Int, meridiem: String): LocalTime? {
        val suffix = meridiem.lowercase()
        val hour24 = when {
            suffix == "pm" && hour in 1..11 -> hour + 12
            suffix == "am" && hour == 12 -> 0
            suffix.isNotEmpty() && hour !in 1..12 -> return null
            else -> hour
        }
        return try {
            LocalTime(hour24, minute)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /**
     * The title of the event. A museum or gallery ticket starts with the venue's own pages of advertising, so its title is the name just
     * above the date; any other ticket gets the first line that reads like a name.
     */
    private fun findTitle(text: String, datePosition: Int?, type: TicketType?): String? {
        if (type == TicketType.Museum && datePosition != null) titleAboveDate(text, datePosition)?.let { return it }
        return text.lineSequence()
            .map { it.trim() }
            .firstOrNull { isTitleLine(it) }
            ?.take(maxTitleLength)
    }

    /** The name written just above the line of the date. A name that ends with a colon goes on in the line after it (`Show:` and `Subtitle`). */
    private fun titleAboveDate(text: String, datePosition: Int): String? {
        val dateLine = text.substring(0, datePosition).count { it == '\n' }
        val above = text.split('\n').take(dateLine).map { it.trim() }.filter { it.isNotEmpty() }
        val last = above.lastOrNull()?.takeIf { isTitleLine(it) } ?: return null
        val first = above.getOrNull(above.size - 2)?.takeIf { it.endsWith(":") && isTitleLine(it) }
        return (if (first != null) "$first $last" else last).take(maxTitleLength)
    }

    /** A line that reads like a name: some letters, and not just a date, a time or a web address. */
    private fun isTitleLine(line: String): Boolean =
        line.count { it.isLetter() } >= 4 &&
            !timeOrDateOnly.matches(line) &&
            !line.startsWith("http", ignoreCase = true) &&
            !line.startsWith("www.", ignoreCase = true) &&
            !isDateLine(line)

    private fun isDateLine(line: String): Boolean =
        dayFirstDate.matches(line) || monthFirstDate.matches(line)
}
