package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TicketPassBuilderTest {

    private val bigBox = PageBox(0.09f, 0.20f, 0.30f, 0.34f)
    private val advertBox = PageBox(0.09f, 0.90f, 0.14f, 0.93f)
    private val nameBox = PageBox(0.08f, 0.41f, 0.26f, 0.42f)

    private fun code(content: String, box: PageBox, pageIndex: Int = 0) = TicketCode(content, TicketCodeKind.Qr, pageIndex, box)

    private fun page(pageIndex: Int, name: String) = ScannedPage(
        codes = listOf(code("ticket-$pageIndex", bigBox, pageIndex), code("advert", advertBox, pageIndex)),
        lines = listOf(ScannedLine("Free Admission - £0.00", PageBox(0.3f, 0.4f, 0.6f, 0.42f)), ScannedLine("$name - 26-7R-CZRL", nameBox)),
    )

    @Test
    fun eachPageWithACodeIsATicketWithItsOwnName() {
        val passes = TicketPassBuilder.build(listOf(page(0, "Luke Needham"), page(1, "Sam Needham")))
        assertEquals(listOf("Luke Needham", "Sam Needham"), passes.map { it.holder })
        assertEquals(listOf("ticket-0", "ticket-1"), passes.map { it.codes.single().content })
    }

    @Test
    fun theSmallCodeOfAnAdvertIsLeftOut() {
        val passes = TicketPassBuilder.build(listOf(page(0, "Luke Needham")))
        assertEquals(1, passes.single().codes.size)
        assertEquals("ticket-0", passes.single().codes.single().content)
    }

    @Test
    fun aPageWithoutACodeIsNotATicket() {
        val termsPage = ScannedPage(codes = emptyList(), lines = listOf(ScannedLine("Terms and conditions", nameBox)))
        assertEquals(1, TicketPassBuilder.build(listOf(page(0, "Luke Needham"), termsPage)).size)
    }

    @Test
    fun aTicketWithNoNameHasNoHolder() {
        val page = ScannedPage(codes = listOf(code("a", bigBox)), lines = emptyList())
        assertNull(TicketPassBuilder.build(listOf(page)).single().holder)
    }

    @Test
    fun aQrCodeAndABarcodeOfTheSameSizeOnOnePageAreOneTicket() {
        val barcode = TicketCode("b", TicketCodeKind.Barcode, 0, PageBox(0.4f, 0.2f, 0.6f, 0.34f))
        val page = ScannedPage(
            codes = listOf(code("a", bigBox), barcode),
            lines = listOf(ScannedLine("Luke Needham - 26-7R-CZRL", nameBox)),
        )
        val pass = TicketPassBuilder.build(listOf(page)).single()
        assertEquals(2, pass.codes.size)
        assertEquals("Luke Needham", pass.holder)
    }

    @Test
    fun twoCodesAndTwoNamesOnOnePageAreTwoTickets() {
        val left = code("left", PageBox(0.05f, 0.1f, 0.25f, 0.24f))
        val right = code("right", PageBox(0.55f, 0.1f, 0.75f, 0.24f))
        val page = ScannedPage(
            codes = listOf(right, left),
            lines = listOf(
                ScannedLine("Sam Needham - 99X7Q2", PageBox(0.55f, 0.26f, 0.75f, 0.27f)),
                ScannedLine("Luke Needham - 26-7R-CZRL", PageBox(0.05f, 0.26f, 0.25f, 0.27f)),
            ),
        )
        val passes = TicketPassBuilder.build(listOf(page))
        assertEquals(listOf("Luke Needham", "Sam Needham"), passes.map { it.holder })
        assertEquals(listOf("left", "right"), passes.map { it.codes.single().content })
    }

    @Test
    fun holdersAreCountedOncePerName() {
        val passes = TicketPassBuilder.build(listOf(page(0, "Luke Needham"), page(1, "Luke Needham"), page(2, "Sam Needham")))
        assertEquals(listOf("Luke Needham" to 2, "Sam Needham" to 1), TicketHolders.counts(passes))
        assertTrue(TicketHolders.counts(emptyList()).isEmpty())
    }
}
