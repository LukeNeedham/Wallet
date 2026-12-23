package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class TicketPlaceTest {

    @Test
    fun aVenueSearchesItsAddressThenItsPostcodeAndNeverItsBareName() {
        val place = TicketPlace("Williamson Art Gallery", "Slatey Rd, Oxton, Birkenhead, Prenton CH43 4UE")
        assertEquals(
            listOf(
                "Slatey Rd, Oxton, Birkenhead, Prenton CH43 4UE",
                "CH43 4UE",
                "Williamson Art Gallery, Slatey Rd, Oxton, Birkenhead, Prenton CH43 4UE",
            ),
            place.searchQueries(TicketType.Museum),
        )
    }

    @Test
    fun aJourneyPlaceSearchesItsAddressThenItsName() {
        val place = TicketPlace("Heathrow", "Longford TW6")
        assertEquals(listOf("Longford TW6", "Heathrow airport"), place.searchQueries(TicketType.Flight))
    }
}
