package com.lukeneedham.wallet.domain

/**
 * Works out the tickets of a file from what was found on its pages: a page that has a code is a ticket, and the name written near the
 * code is the person it is for. A page that has several codes and as many names is several tickets, each code with the name nearest to it.
 *
 * A page can also hold codes that are not for getting in, such as the QR code of an advert for a membership. They are much smaller than
 * the code of the ticket, so only the codes that are at least [minRelativeArea] of the area of the biggest one on the page are kept.
 */
object TicketPassBuilder {

    private const val minRelativeArea = 0.5f

    fun build(pages: List<ScannedPage>): List<TicketPass> = pages.flatMap { passesOf(it) }

    private fun passesOf(page: ScannedPage): List<TicketPass> {
        val codes = ticketCodes(page.codes)
        if (codes.isEmpty()) return emptyList()
        val holders = HolderNameFinder.find(page.lines)
        if (codes.size > 1 && holders.size == codes.size) {
            return codes.map { code -> TicketPass(nearestHolder(holders, code)?.name, listOf(code)) }
        }
        return listOf(TicketPass(nearestHolder(holders, codes.first())?.name, codes))
    }

    /** The codes that are meant to get somebody in: no repeats, none much smaller than the biggest, from the top of the page down. */
    private fun ticketCodes(codes: List<TicketCode>): List<TicketCode> {
        val distinct = codes.distinctBy { it.content }
        val biggest = distinct.maxOfOrNull { it.box.area } ?: return emptyList()
        return distinct
            .filter { it.box.area >= biggest * minRelativeArea }
            .sortedWith(compareBy({ it.box.top }, { it.box.left }))
    }

    private fun nearestHolder(holders: List<HolderName>, code: TicketCode): HolderName? =
        holders.minByOrNull { it.box.distanceTo(code.box) }
}
