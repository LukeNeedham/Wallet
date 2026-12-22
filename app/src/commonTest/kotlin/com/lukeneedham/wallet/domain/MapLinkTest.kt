package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MapLinkTest {

    @Test
    fun theNameAndTheAddressAreTheSearch() {
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=Amsterdam%20Central%20Station%20%28Bus%20stop%20H%29%2C%20De%20Ruijterkade%2C%201012%20AB%20Amsterdam",
            MapLink.url("Amsterdam Central Station (Bus stop H)", "De Ruijterkade, 1012 AB Amsterdam"),
        )
    }

    @Test
    fun aLetterWithAnAccentIsEncodedAsUtf8() {
        assertEquals("https://www.google.com/maps/search/?api=1&query=Caf%C3%A9", MapLink.url("Caf\u00E9", ""))
    }

    @Test
    fun noNameAndNoAddressHaveNoLink() {
        assertNull(MapLink.url(" ", ""))
    }
}
