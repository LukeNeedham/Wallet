package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TicketDetailExtractorTest {

    @Test
    fun aBoardingPassGivesTheAirlineTheFlightNumberAndTheDuration() {
        val found = TicketDetailExtractor.extract("BOARDING PASS\nBritish Airways\nFlight BA117 Gate 14\nDuration: 7h 25m", TicketType.Flight)
        assertEquals("British Airways", found[TicketDetailField.Airline])
        assertEquals("BA117", found[TicketDetailField.FlightNumber])
        assertEquals("7h 25m", found[TicketDetailField.Duration])
    }

    @Test
    fun aFlightNumberWithASpaceIsWrittenWithout() {
        assertEquals("FR 1234".replace(" ", ""), TicketDetailExtractor.extract("Ryanair FR 1234", TicketType.Flight)[TicketDetailField.FlightNumber])
    }

    @Test
    fun aTrainGivesTheOperatorAndThePlatform() {
        val found = TicketDetailExtractor.extract("LNER\nLondon to Edinburgh\nPlatform 4\nJourney time 4h 30m", TicketType.Train)
        assertEquals("LNER", found[TicketDetailField.Operator])
        assertEquals("4", found[TicketDetailField.Platform])
        assertEquals("4h 30m", found[TicketDetailField.Duration])
    }

    @Test
    fun aBusGivesTheOperatorAndTheStop() {
        val found = TicketDetailExtractor.extract("National Express\nBus stop: Victoria Coach Station\nDuration 45 mins", TicketType.Bus)
        assertEquals("National Express", found[TicketDetailField.Operator])
        assertEquals("Victoria Coach Station", found[TicketDetailField.Stop])
        assertEquals("45 min", found[TicketDetailField.Duration])
    }

    @Test
    fun aStandIsKeptWithItsWord() {
        assertEquals("Stand A", TicketDetailExtractor.extract("Departs from stand A", TicketType.Bus)[TicketDetailField.Stop])
    }

    @Test
    fun anOperatorThatIsNotKnownIsReadAfterOperatedBy() {
        assertEquals("Acme Coaches", TicketDetailExtractor.extract("Operated by Acme Coaches\nStop 12", TicketType.Bus)[TicketDetailField.Operator])
    }

    @Test
    fun aConcertGivesTheDuration() {
        val found = TicketDetailExtractor.extract("Live in concert\nRunning time 2h 15m with interval", TicketType.Concert)
        assertEquals(mapOf(TicketDetailField.Duration to "2h 15m"), found)
    }

    @Test
    fun onlyTheFieldsOfTheTypeAreLookedFor() {
        assertEquals(emptyMap(), TicketDetailExtractor.extract("Platform 4 LNER 2h", TicketType.Other))
    }

    @Test
    fun nothingFoundGivesNoField() {
        assertNull(TicketDetailExtractor.extract("Hello", TicketType.Train)[TicketDetailField.Platform])
    }
}
