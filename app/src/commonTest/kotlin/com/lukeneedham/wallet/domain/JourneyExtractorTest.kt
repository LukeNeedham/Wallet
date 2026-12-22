package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JourneyExtractorTest {

    private val busTicket = """
        FLIX
        BOOKING NUMBER 342 377 2583
        BOARDING PASS
        Amsterdam - London
        Tuesday, 22 Dec 2026
        22:00
        Amsterdam Central Station
        Platform H
        (Bus stop H)
        De Ruijterkade, 1012 AB Amsterdam
        Route N824 FlixBus
        09:10
        23 Dec
        London Victoria Coach Station
        164 Buckingham Palace Road, SW1W9TP London
    """.trimIndent()

    @Test
    fun thePlacesAreTheTextNextToTheTwoTimesWithTheirStopAndAddress() {
        val found = JourneyExtractor.extract(busTicket, TicketType.Bus, LocalTime(22, 0))
        assertEquals(
            TicketPlace("Amsterdam Central Station (Bus stop H)", "De Ruijterkade, 1012 AB Amsterdam"),
            found.origin,
        )
        assertEquals(TicketPlace("London Victoria Coach Station", "164 Buckingham Palace Road, SW1W9TP London"), found.destination)
        assertEquals(LocalTime(9, 10), found.arrivalTime)
    }

    @Test
    fun twoTimesOneUnderTheOtherWithThePlacesUnderThemStillGiveTwoPlaces() {
        val text = """
            Amsterdam - London
            22:00
            09:10
            Amsterdam Central Station Platform H
            (Bus stop H)
            De Ruijterkade, 1012 AB Amsterdam
            Route N824 FlixBus Direction London Victoria Coach Station
        """.trimIndent()
        val found = JourneyExtractor.extract(text, TicketType.Bus, LocalTime(22, 0))
        assertEquals(
            TicketPlace("Amsterdam Central Station (Bus stop H)", "De Ruijterkade, 1012 AB Amsterdam"),
            found.origin,
        )
        assertEquals("London Victoria Coach Station", found.destination?.name)
        assertEquals(LocalTime(9, 10), found.arrivalTime)
    }

    @Test
    fun aPlaceOnTheSameLineAsItsTimeIsFound() {
        val found = JourneyExtractor.extract("08:15 Leeds\n10:40 London Kings Cross", TicketType.Train, LocalTime(8, 15))
        assertEquals("Leeds", found.origin?.name)
        assertEquals("London Kings Cross", found.destination?.name)
        assertEquals(LocalTime(10, 40), found.arrivalTime)
    }

    @Test
    fun theArrivalTimeAfterArrivesIsTheArrival() {
        val found = JourneyExtractor.extract("Boarding 10:05\nDeparts 10:55\nArrives 12:15", TicketType.Flight, LocalTime(10, 55))
        assertEquals(LocalTime(12, 15), found.arrivalTime)
    }

    @Test
    fun theAirportsOfAFlightAreFoundByTheirCodes() {
        val found = JourneyExtractor.extract("Amsterdam (AMS)\nLondon Heathrow (LHR)", TicketType.Flight, null)
        assertEquals("Amsterdam (AMS)", found.origin?.name)
        assertEquals("London Heathrow (LHR)", found.destination?.name)
    }

    @Test
    fun aRouteLineGivesTheTwoEndsWhenThereAreNoTimes() {
        val found = JourneyExtractor.extract("Amsterdam - London", TicketType.Bus, null)
        assertEquals("Amsterdam", found.origin?.name)
        assertEquals("London", found.destination?.name)
    }

    @Test
    fun aLineThatSaysWhatTheTicketIsIsNotARoute() {
        assertNull(JourneyExtractor.extract("Train to Edinburgh", TicketType.Train, null).origin)
    }

    @Test
    fun aTypeWithNoJourneyHasNone() {
        assertEquals(ExtractedJourney(), JourneyExtractor.extract(busTicket, TicketType.Concert, LocalTime(22, 0)))
    }
}
