package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HolderNameFinderTest {

    private val box = PageBox(0f, 0f, 0.1f, 0.1f)

    private fun names(vararg lines: String) = HolderNameFinder.find(lines.map { ScannedLine(it, box) }).map { it.name }

    @Test
    fun aNameFollowedByTheBookingReferenceIsFound() {
        assertEquals(listOf("Luke Needham"), names("Luke Needham - 26-7R-CZRL"))
    }

    @Test
    fun aNameWithAnApostropheOrAHyphenIsFound() {
        assertEquals(listOf("Sinead O'Connor", "Anne-Marie Smith"), names("Sinead O'Connor - AB12CD", "Anne-Marie Smith - 99X7Q2"))
    }

    @Test
    fun aNameAfterALabelIsFound() {
        assertEquals(listOf("Sam Needham"), names("Ticket holder: Sam Needham"))
    }

    @Test
    fun aPriceOrATimeIsNotAName() {
        assertTrue(names("Free Admission - £0.00", "Flexible Timed Entry - 2:00 PM", "Tuesday 29 December 2026 2:00 PM").isEmpty())
    }
}
