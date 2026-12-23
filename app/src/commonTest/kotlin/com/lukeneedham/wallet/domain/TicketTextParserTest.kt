package com.lukeneedham.wallet.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// Names without spaces: a test of commonTest also runs on the targets that do not allow them
class TicketTextParserTest {

    private val today = LocalDate(2026, 12, 22)

    @Test
    fun theTitleTheDateAndTheTimeAreFoundInAWrittenOutDate() {
        val found = TicketTextParser.parse("Hamilton\nSaturday 26 December 2026 at 19:30", today)
        assertEquals("Hamilton", found.title)
        assertEquals(LocalDate(2026, 12, 26), found.date)
        assertEquals(LocalTime(19, 30), found.time)
    }

    @Test
    fun anOvernightJourneyIsReadFromItsDepartureOnceTheFirstDayIsOver() {
        val text = "FlixBus\nBoarding pass\n22 December 2026\n22:00 Amsterdam Central Station\n23 December 2026\n09:10 London Victoria Coach Station"
        // The evening it leaves
        TicketTextParser.parse(text, today).let { found ->
            assertEquals(LocalDate(2026, 12, 22), found.date)
            assertEquals(LocalTime(22, 0), found.time)
            assertEquals(LocalTime(9, 10), found.journey.arrivalTime)
        }
        // The next day, with the bus on its way: the departure is still the ticket's date, not the arrival
        TicketTextParser.parse(text, LocalDate(2026, 12, 23)).let { found ->
            assertEquals(LocalDate(2026, 12, 22), found.date)
            assertEquals(LocalTime(22, 0), found.time)
            assertEquals(LocalTime(9, 10), found.journey.arrivalTime)
        }
    }

    @Test
    fun aDateThatIsNotTheDayBeforeIsStillSkipped() {
        val found = TicketTextParser.parse("FlixBus\nBought on 20 December 2026\n29 December 2026 22:00 Amsterdam\n09:10 London", today.plus(2, DateTimeUnit.DAY))
        assertEquals(LocalDate(2026, 12, 29), found.date)
    }

    @Test
    fun anIsoDateIsFound() {
        val found = TicketTextParser.parse("Concert\n2026-12-29 20:00", today)
        assertEquals(LocalDate(2026, 12, 29), found.date)
        assertEquals(LocalTime(20, 0), found.time)
    }

    @Test
    fun aNumericDateIsDayFirstUnlessOnlyMonthFirstIsADate() {
        assertEquals(LocalDate(2027, 6, 5), TicketTextParser.parse("05/06/2027", today).date)
        assertEquals(LocalDate(2026, 12, 29), TicketTextParser.parse("29/12/2026", today).date)
        assertEquals(LocalDate(2026, 12, 25), TicketTextParser.parse("12/25/2026", today).date)
    }

    @Test
    fun theFirstDateOfTodayOrLaterIsTakenOverTheDateOfPurchase() {
        val found = TicketTextParser.parse("Bought on 1 Dec 2026\nEvent: 29 Dec 2026 20:00", today)
        assertEquals(LocalDate(2026, 12, 29), found.date)
        assertEquals(LocalTime(20, 0), found.time)
    }

    @Test
    fun aDateWithNoYearIsTheNextTimeThatDayComesRound() {
        assertEquals(LocalDate(2027, 1, 2), TicketTextParser.parse("Sat 2 Jan", today).date)
        assertEquals(LocalDate(2026, 12, 30), TicketTextParser.parse("December 30th", today).date)
    }

    @Test
    fun aTimeWithPmIsOnA24HourClock() {
        assertEquals(LocalTime(19, 30), TicketTextParser.parse("29 Dec 2026, 7:30 PM", today).time)
        assertEquals(LocalTime(19, 0), TicketTextParser.parse("29 Dec 2026, doors 7pm", today).time)
        assertEquals(LocalTime(0, 15), TicketTextParser.parse("29 Dec 2026, 12:15 am", today).time)
    }

    @Test
    fun aPriceIsNotATime() {
        assertNull(TicketTextParser.parse("Adult ticket 12.50", today).time)
    }

    @Test
    fun anImpossibleDateIsLeftOut() {
        assertNull(TicketTextParser.parse("31/02/2027", today).date)
    }

    @Test
    fun textWithNothingToFindGivesNothing() {
        val found = TicketTextParser.parse("", today)
        assertNull(found.title)
        assertNull(found.date)
        assertNull(found.time)
    }

    private val museumText = """
        Be part of the inner circle by joining our new membership scheme:
        Plus exclusive offers at other local attractions, including
        Williamson Art Gallery, Birkenhead Priory and Royden Cafe
        TICKETS WIRRAL
        YOUR E-TICKET
        You Gotta Get A Gimmick:
        The Paul O'Grady Story
        Tuesday 29 December 2026 2:00 PM
        Williamson Art Gallery
        Flexible Timed Entry - 2:00 PM
        Free Admission - 0.00
    """.trimIndent()

    @Test
    fun aMuseumTicketTitleIsTheNameAboveTheDateAndNotTheAdvertAtTheTop() {
        val found = TicketTextParser.parse(museumText, today)
        assertEquals(TicketType.Museum, found.type)
        assertEquals("You Gotta Get A Gimmick: The Paul O'Grady Story", found.title)
        assertEquals(LocalDate(2026, 12, 29), found.date)
        assertEquals(LocalTime(14, 0), found.time)
    }

    @Test
    fun aMuseumTicketWithASingleLineNameAboveTheDateUsesIt() {
        val found = TicketTextParser.parse("Museum of London\nSpecial exhibition\n29 December 2026 10:00", today)
        assertEquals("Special exhibition", found.title)
    }
}
