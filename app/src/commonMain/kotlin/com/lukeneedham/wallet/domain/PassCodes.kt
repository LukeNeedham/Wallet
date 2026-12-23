package com.lukeneedham.wallet.domain

/** The codes of a file's tickets, as they are shown. */
object PassCodes {

    /**
     * Every code once: a code that is on several tickets (the same QR code on both pages) is one entry, in the order it first appears. It
     * is under the names of all the people it is on, written together, and has no name when none of them has one.
     */
    fun distinct(passes: List<TicketPass>): List<PassCode> =
        passes.flatMap { pass -> pass.codes.map { PassCode(pass.holder, it) } }
            .groupBy { it.code.content }
            .map { (_, same) ->
                PassCode(
                    holder = same.mapNotNull { it.holder }.distinct().joinToString(", ").ifEmpty { null },
                    code = same.first().code,
                )
            }
}
