package com.lukeneedham.wallet.data

import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketLink
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.fakes.FakeTicketRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TicketLinkResolverTest {

    private val uid = "3f2b8c1e-7d4a-4b9e-9a61-0c5d2e8f7a14"
    private val other = "9a1c4d70-2b3e-4f58-8c96-1d7e0a5b6c32"

    private fun ticket(id: Long, uid: String) =
        Ticket(id, "Ticket $id", "file$id", TicketKind.Pdf, TicketType.Other, LocalDate(2026, 12, 22), null, uid = uid)

    private val resolver = TicketLinkResolver(FakeTicketRepository(listOf(ticket(7, other), ticket(9, uid))))

    @Test
    fun theLinkOpensTheTicketThatHasItsUid() = runTest {
        assertEquals(9L, resolver.ticketIdOf(TicketLink.url(uid)))
        assertEquals(7L, resolver.ticketIdOf(TicketLink.url(other)))
    }

    @Test
    fun aTicketThatIsNotOnThePhoneOpensNothing() = runTest {
        assertNull(resolver.ticketIdOf(TicketLink.url("11111111-2222-4333-8444-555555555555")))
    }

    @Test
    fun aLinkThatIsNotATicketLinkOpensNothing() = runTest {
        assertNull(resolver.ticketIdOf("https://www.lukeneedham.com/applink/wallet/ticket/9"))
    }
}
