package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JourneyCalculatorTest {

    private val day = LocalDate(2026, 12, 22)

    @Test
    fun anArrivalThatIsEarlierThanTheDepartureIsOnTheNextDay() {
        val date = JourneyCalculator.arrivalDate(day, LocalTime(22, 0), "Europe/Amsterdam", LocalTime(9, 10), "Europe/London")
        assertEquals(LocalDate(2026, 12, 23), date)
    }

    @Test
    fun anArrivalLaterTheSameDayIsOnTheSameDay() {
        val date = JourneyCalculator.arrivalDate(day, LocalTime(8, 0), null, LocalTime(11, 30), null)
        assertEquals(day, date)
    }

    @Test
    fun theLengthBetweenTwoZonesIsTheRealOne() {
        // 22:00 in Amsterdam is 21:00 UTC, and 09:10 in London the next day is 09:10 UTC
        val length = JourneyCalculator.duration(day, LocalTime(22, 0), "Europe/Amsterdam", LocalDate(2026, 12, 23), LocalTime(9, 10), "Europe/London")
        assertEquals("12h 10m", length)
    }

    @Test
    fun aFlightIntoAnEarlierClockIsNotShorterThanItIs() {
        // 10:00 in London and 13:00 in Amsterdam are two hours apart
        val length = JourneyCalculator.duration(day, LocalTime(10, 0), "Europe/London", day, LocalTime(13, 0), "Europe/Amsterdam")
        assertEquals("2h", length)
    }

    @Test
    fun unknownZonesAreTakenToBeOneZone() {
        val length = JourneyCalculator.duration(day, LocalTime(22, 0), null, LocalDate(2026, 12, 23), LocalTime(9, 10), null)
        assertEquals("11h 10m", length)
    }

    @Test
    fun aNameThatIsNotAZoneIsAnUnknownZone() {
        val length = JourneyCalculator.duration(day, LocalTime(22, 0), "Not/AZone", LocalDate(2026, 12, 23), LocalTime(9, 10), null)
        assertEquals("11h 10m", length)
    }

    @Test
    fun anArrivalThatIsNotAfterTheDepartureHasNoLength() {
        assertNull(JourneyCalculator.duration(day, LocalTime(10, 0), null, day, LocalTime(9, 0), null))
    }

    @Test
    fun theZoneIsNamedWithItsDistanceFromUtcAtThatTime() {
        assertEquals("Europe/Amsterdam (UTC+01:00)", JourneyCalculator.zoneLabel("Europe/Amsterdam", day, LocalTime(22, 0)))
        assertEquals("Europe/London (UTC+01:00)", JourneyCalculator.zoneLabel("Europe/London", LocalDate(2026, 7, 1), LocalTime(12, 0)))
        assertNull(JourneyCalculator.zoneLabel(null, day, LocalTime(22, 0)))
    }
}
