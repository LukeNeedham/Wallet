package com.lukeneedham.wallet.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlin.math.abs
import kotlin.time.ExperimentalTime

/**
 * What can be worked out about a journey from its two times and the time zones of its two ends: the day of the arrival, and the real
 * length, which is not the difference of the clocks when the ends are in different zones. A zone that is not known is taken to be the
 * zone of the other end; when neither is known both are taken to be the same.
 */
@OptIn(ExperimentalTime::class)
object JourneyCalculator {

    private const val maxDays = 3
    private const val maxMinutes = 7 * 24 * 60

    /** The first day, from the day of the departure on, when the arrival is after the departure. */
    fun arrivalDate(
        departureDate: LocalDate,
        departureTime: LocalTime,
        originZone: String?,
        arrivalTime: LocalTime,
        destinationZone: String?,
    ): LocalDate {
        val (origin, destination) = zones(originZone, destinationZone)
        val departure = LocalDateTime(departureDate, departureTime).toInstant(origin)
        var date = departureDate
        repeat(maxDays) {
            if (LocalDateTime(date, arrivalTime).toInstant(destination) > departure) return date
            date = date.plus(1, DateTimeUnit.DAY)
        }
        return departureDate
    }

    /** The length from the departure to the arrival as `11h 10m`, `2h` or `45 min`; null when the arrival is not after the departure. */
    fun duration(
        departureDate: LocalDate,
        departureTime: LocalTime,
        originZone: String?,
        arrivalDate: LocalDate,
        arrivalTime: LocalTime,
        destinationZone: String?,
    ): String? {
        val (origin, destination) = zones(originZone, destinationZone)
        val departure = LocalDateTime(departureDate, departureTime).toInstant(origin)
        val arrival = LocalDateTime(arrivalDate, arrivalTime).toInstant(destination)
        val minutes = (arrival - departure).inWholeMinutes
        if (minutes <= 0 || minutes > maxMinutes) return null
        return formatMinutes(minutes.toInt())
    }

    /** The zone and its distance from UTC at that moment: `Europe/Amsterdam (UTC+01:00)`. Null when there is no such zone. */
    fun zoneLabel(zoneId: String?, date: LocalDate, time: LocalTime): String? {
        val zone = zoneOrNull(zoneId) ?: return null
        val seconds = zone.offsetAt(LocalDateTime(date, time).toInstant(zone)).totalSeconds
        val sign = if (seconds < 0) "-" else "+"
        val hours = (abs(seconds) / 3600).toString().padStart(2, '0')
        val minutes = (abs(seconds) % 3600 / 60).toString().padStart(2, '0')
        return "$zoneId (UTC$sign$hours:$minutes)"
    }

    fun formatMinutes(minutes: Int): String {
        val hours = minutes / 60
        val rest = minutes % 60
        return when {
            hours == 0 -> "$rest min"
            rest == 0 -> "${hours}h"
            else -> "${hours}h ${rest}m"
        }
    }

    private fun zones(originZone: String?, destinationZone: String?): Pair<TimeZone, TimeZone> {
        val origin = zoneOrNull(originZone) ?: zoneOrNull(destinationZone) ?: TimeZone.UTC
        val destination = zoneOrNull(destinationZone) ?: origin
        return origin to destination
    }

    private fun zoneOrNull(id: String?): TimeZone? {
        if (id.isNullOrBlank()) return null
        return try {
            TimeZone.of(id)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
