package com.lukeneedham.wallet.domain

/** The people that a file's tickets are for. */
object TicketHolders {

    /** Each name once, in the order it first appears, with the number of tickets that carry it: two tickets for Luke Needham give one name and 2. */
    fun counts(passes: List<TicketPass>): List<Pair<String, Int>> {
        val counts = linkedMapOf<String, Int>()
        passes.forEach { pass -> pass.holder?.let { counts[it] = (counts[it] ?: 0) + 1 } }
        return counts.map { it.key to it.value }
    }
}
