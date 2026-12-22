package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TicketTypeDetectorTest {

    @Test
    fun aBoardingPassIsAFlight() {
        assertEquals(TicketType.Flight, TicketTypeDetector.detect("BOARDING PASS\nBritish Airways flight BA117 Gate 14"))
    }

    @Test
    fun aRailTicketIsATrain() {
        assertEquals(TicketType.Train, TicketTypeDetector.detect("LNER\nTrain to Edinburgh, Platform 4, Coach C"))
    }

    @Test
    fun aCoachTicketIsABus() {
        assertEquals(TicketType.Bus, TicketTypeDetector.detect("National Express coach to Bristol"))
    }

    @Test
    fun aGigIsAConcert() {
        assertEquals(TicketType.Concert, TicketTypeDetector.detect("Live in concert, world tour, O2 Arena"))
    }

    @Test
    fun aMusicalIsTheatre() {
        assertEquals(TicketType.Theatre, TicketTypeDetector.detect("Hamilton the musical, Victoria Palace Theatre, Stalls"))
    }

    @Test
    fun aFilmIsCinema() {
        assertEquals(TicketType.Cinema, TicketTypeDetector.detect("Odeon Cinema, Screen 4, film: Dune"))
    }

    @Test
    fun aWordInsideAnotherWordDoesNotCount() {
        assertNull(TicketTypeDetector.detect("Business class lounge, subway"))
    }

    @Test
    fun aTextThatMatchesNothingGivesNull() {
        assertNull(TicketTypeDetector.detect("Adult entry, one person"))
    }

    @Test
    fun aMuseumOrGalleryIsAMuseum() {
        assertEquals(TicketType.Museum, TicketTypeDetector.detect("Museum of London, adult entry"))
        assertEquals(TicketType.Museum, TicketTypeDetector.detect("Williamson Art Gallery\nFlexible Timed Entry - 2:00 PM\nFree Admission - £0.00"))
    }
}
