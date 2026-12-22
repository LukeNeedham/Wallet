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
    fun theDurationWrittenOnTheTicketComesBeforeTheOneWorkedOut() {
        val text = "08:00 Leeds\n10:00 York\nDuration 1h 45m"
        assertEquals("1h 45m", TicketDetailExtractor.extract(text, TicketType.Train)[TicketDetailField.Duration])
    }

    @Test
    fun aBusGivesTheOperatorAndTheDuration() {
        val found = TicketDetailExtractor.extract("National Express\nDuration 45 mins", TicketType.Bus)
        assertEquals("National Express", found[TicketDetailField.Operator])
        assertEquals("45 min", found[TicketDetailField.Duration])
    }

    @Test
    fun anOperatorThatIsNotKnownIsReadAfterOperatedBy() {
        assertEquals("Acme Coaches", TicketDetailExtractor.extract("Operated by Acme Coaches", TicketType.Bus)[TicketDetailField.Operator])
    }

    @Test
    fun noDurationIsWorkedOutFromTimesAlone() {
        assertNull(TicketDetailExtractor.extract("22:00 Amsterdam\n09:10 London", TicketType.Bus)[TicketDetailField.Duration])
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

    @Test
    fun aMuseumTicketHasTheVenueAndTheAddressAboveItsPostcode() {
        val text = "Tuesday 29 December 2026 2:00 PM\nWilliamson Art Gallery\nSlatey Rd, Oxton, Birkenhead, Prenton CH43 4UE\nFlexible Timed Entry - 2:00 PM"
        val found = TicketDetailExtractor.extract(text, TicketType.Museum)
        assertEquals("Williamson Art Gallery", found[TicketDetailField.Venue])
        assertEquals("Slatey Rd, Oxton, Birkenhead, Prenton CH43 4UE", found[TicketDetailField.Address])
    }

    @Test
    fun anAddressWithNoPostcodeIsFoundByItsCommas() {
        val found = TicketDetailExtractor.extract("Museum of Science\n1 High Street, Leeds, Yorkshire", TicketType.Museum)
        assertEquals("Museum of Science", found[TicketDetailField.Venue])
        assertEquals("1 High Street, Leeds, Yorkshire", found[TicketDetailField.Address])
    }

    @Test
    fun aMuseumTicketWithNoAddressHasNoVenue() {
        assertEquals(emptyMap(), TicketDetailExtractor.extract("Museum of Science\n29 December 2026", TicketType.Museum))
    }
}
