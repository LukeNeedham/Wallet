package com.lukeneedham.wallet.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TicketLinkTest {

    private val uid = "3f2b8c1e-7d4a-4b9e-9a61-0c5d2e8f7a14"

    @Test
    fun theLinkIsUnderApplinkAndTheAppName() {
        assertEquals("https://www.lukeneedham.com/applink/wallet/ticket/$uid", TicketLink.url(uid))
    }

    @Test
    fun theUidIsReadBackFromTheLink() {
        assertEquals(uid, TicketLink.parseUid(TicketLink.url(uid)))
    }

    @Test
    fun aQueryAFragmentATrailingSlashAndCapitalsAreAccepted() {
        assertEquals(uid, TicketLink.parseUid("https://www.LukeNeedham.com/applink/wallet/ticket/${uid.uppercase()}/?utm=x#top"))
    }

    @Test
    fun otherLinksAreIgnored() {
        assertNull(TicketLink.parseUid(null))
        assertNull(TicketLink.parseUid("http://www.lukeneedham.com/applink/wallet/ticket/$uid"))
        assertNull(TicketLink.parseUid("https://example.com/applink/wallet/ticket/$uid"))
        assertNull(TicketLink.parseUid("https://evil.lukeneedham.com/applink/wallet/ticket/$uid"))
        assertNull(TicketLink.parseUid("https://www.lukeneedham.com/wallet/ticket/$uid"))
        assertNull(TicketLink.parseUid("https://www.lukeneedham.com/applink/apphub/ticket/$uid"))
        assertNull(TicketLink.parseUid("https://www.lukeneedham.com/applink/wallet/pr/$uid"))
        assertNull(TicketLink.parseUid("https://www.lukeneedham.com/applink/wallet/ticket/42"))
        assertNull(TicketLink.parseUid("https://www.lukeneedham.com/applink/wallet/ticket/$uid/extra"))
        assertNull(TicketLink.parseUid("https://www.lukeneedham.com/applink/wallet/ticket"))
    }

    @Test
    fun onlyAnHttpsLinkIsAWebLink() {
        assertTrue(TicketLink.isWebLink("https://www.lukeneedham.com/applink/wallet/ticket/$uid"))
        assertFalse(TicketLink.isWebLink("content://media/external/file/1"))
        assertFalse(TicketLink.isWebLink("file:///sdcard/ticket.pdf"))
        assertFalse(TicketLink.isWebLink(null))
    }
}
