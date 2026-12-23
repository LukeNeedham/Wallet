package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TicketCalendarEventsTest {

    private val amsterdam = TimeZone.of("Europe/Amsterdam")
    private val london = TimeZone.of("Europe/London")

    private fun ticket(
        type: TicketType,
        time: LocalTime?,
        details: Map<TicketDetailField, String> = emptyMap(),
        journey: Journey = Journey(),
    ) = Ticket(1, "Ticket", "file", TicketKind.Pdf, type, LocalDate(2026, 12, 22), time, details = details, journey = journey, uid = "uid")

    @Test
    fun aShowStartsAtItsTimeInTheZoneOfThePhoneAndLastsAnHour() {
        val event = TicketCalendarEvents.of(ticket(TicketType.Theatre, LocalTime(19, 30)), "text", amsterdam)
        // 19:30 in Amsterdam in December is 18:30 UTC
        assertEquals(1_797_964_200_000L, event.startMillis)
        assertEquals(event.startMillis + 3_600_000L, event.endMillis)
        assertEquals("Europe/Amsterdam", event.timeZone)
        assertFalse(event.isAllDay)
        assertEquals("text", event.description)
    }

    @Test
    fun aShowThatHasATimeZoneStartsInIt() {
        val journey = Journey(origin = TicketPlace(timeZone = "Europe/London"))
        val event = TicketCalendarEvents.of(ticket(TicketType.Theatre, LocalTime(19, 30), journey = journey), "text", amsterdam)
        // 19:30 in London in December is 19:30 UTC
        assertEquals("Europe/London", event.timeZone)
        assertEquals(1_797_967_800_000L, event.startMillis)
    }

    @Test
    fun aTicketWithNoTimeIsAnAllDayEventInUtc() {
        val event = TicketCalendarEvents.of(ticket(TicketType.Other, null), "text", amsterdam)
        assertTrue(event.isAllDay)
        assertEquals("UTC", event.timeZone)
        assertEquals(24 * 3_600_000L, event.endMillis - event.startMillis)
        assertEquals(0L, event.startMillis % (24 * 3_600_000L))
    }

    @Test
    fun aJourneyStartsInTheZoneOfItsOriginAndEndsAtItsArrival() {
        val journey = Journey(
            origin = TicketPlace("Amsterdam Central Station", "De Ruijterkade", "Europe/Amsterdam"),
            destination = TicketPlace("London Victoria Coach Station", "", "Europe/London"),
            arrivalDate = LocalDate(2026, 12, 23),
            arrivalTime = LocalTime(9, 10),
        )
        val event = TicketCalendarEvents.of(ticket(TicketType.Bus, LocalTime(22, 0), journey = journey), "text", london)
        assertEquals("Europe/Amsterdam", event.timeZone)
        // 22:00 in Amsterdam is 21:00 UTC and 09:10 in London is 09:10 UTC the next day: 12h 10m
        assertEquals((12 * 60 + 10) * 60_000L, event.endMillis - event.startMillis)
        assertEquals("Amsterdam Central Station, De Ruijterkade", event.location)
    }

    @Test
    fun aJourneyWithoutAnArrivalLastsAnHourAndAnUnknownZoneFallsBackToThePhone() {
        val journey = Journey(origin = TicketPlace("Leeds", "", "Not/AZone"))
        val event = TicketCalendarEvents.of(ticket(TicketType.Train, LocalTime(8, 15), journey = journey), "text", london)
        assertEquals("Europe/London", event.timeZone)
        assertEquals(3_600_000L, event.endMillis - event.startMillis)
    }

    @Test
    fun anArrivalBeforeTheStartIsIgnored() {
        val journey = Journey(arrivalDate = LocalDate(2026, 12, 21), arrivalTime = LocalTime(9, 0))
        val event = TicketCalendarEvents.of(ticket(TicketType.Train, LocalTime(8, 15), journey = journey), "text", london)
        assertEquals(3_600_000L, event.endMillis - event.startMillis)
    }

    @Test
    fun theLocationOfAVenueTicketIsTheVenueAndItsAddress() {
        val details = mapOf(
            TicketDetailField.Venue to "Williamson Art Gallery",
            TicketDetailField.Address to "Slatey Rd, Oxton, Birkenhead CH43 4UE",
        )
        val event = TicketCalendarEvents.of(ticket(TicketType.Museum, LocalTime(14, 0), details), "text", london)
        assertEquals("Williamson Art Gallery, Slatey Rd, Oxton, Birkenhead CH43 4UE", event.location)
    }

    @Test
    fun aVenueTicketStartsInTheZoneOfItsVenueNotOfThePhone() {
        val journey = Journey(origin = TicketPlace(timeZone = "Europe/London"))
        val event = TicketCalendarEvents.of(ticket(TicketType.Concert, LocalTime(19, 30), journey = journey), "text", amsterdam)
        assertEquals("Europe/London", event.timeZone)
        // 19:30 in London in December is 19:30 UTC
        assertEquals(1_797_967_800_000L, event.startMillis)
    }

    @Test
    fun aVenueWithAnUnknownZoneFallsBackToThePhone() {
        val event = TicketCalendarEvents.of(ticket(TicketType.Cinema, LocalTime(20, 0)), "text", amsterdam)
        assertEquals("Europe/Amsterdam", event.timeZone)
    }

    @Test
    fun theLocalTimeAtTheVenueIsWrittenOnlyWhenThePhoneIsInAnotherZone() {
        val ticket = ticket(TicketType.Concert, LocalTime(19, 30), journey = Journey(origin = TicketPlace(timeZone = "Europe/London")))
        assertEquals("19:30 Europe/London", TicketCalendarEvents.localTimeText(ticket, amsterdam))
        assertEquals(null, TicketCalendarEvents.localTimeText(ticket, london))
    }
}
