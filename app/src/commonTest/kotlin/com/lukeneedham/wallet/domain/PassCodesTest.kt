package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PassCodesTest {

    private val box = PageBox(0.1f, 0.1f, 0.3f, 0.2f)

    private fun code(content: String, pageIndex: Int = 0) = TicketCode(content, TicketCodeKind.Qr, pageIndex, box)

    @Test
    fun theSameCodeOnTwoTicketsIsShownOnce() {
        val passes = listOf(TicketPass("Luke Needham", listOf(code("same", 0))), TicketPass("Luke Needham", listOf(code("same", 1))))
        val codes = PassCodes.distinct(passes)
        assertEquals(1, codes.size)
        assertEquals("Luke Needham", codes.single().holder)
        assertEquals(0, codes.single().code.pageIndex)
    }

    @Test
    fun aCodeOnTicketsOfTwoPeopleIsUnderBothNames() {
        val passes = listOf(TicketPass("Luke Needham", listOf(code("same"))), TicketPass("Sam Needham", listOf(code("same", 1))))
        assertEquals("Luke Needham, Sam Needham", PassCodes.distinct(passes).single().holder)
    }

    @Test
    fun differentCodesStayInTheOrderTheyAppear() {
        val passes = listOf(TicketPass("A B", listOf(code("one"))), TicketPass("C D", listOf(code("two", 1))), TicketPass("A B", listOf(code("one", 2))))
        assertEquals(listOf("one", "two"), PassCodes.distinct(passes).map { it.code.content })
    }

    @Test
    fun aCodeWithNoNameHasNoHolder() {
        assertNull(PassCodes.distinct(listOf(TicketPass(null, listOf(code("a"))))).single().holder)
    }
}
