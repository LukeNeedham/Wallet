package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.data.PlaceLocator
import com.lukeneedham.wallet.domain.TicketPlace
import com.lukeneedham.wallet.domain.TicketType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Finds the time zone of the places of a journey and of the venue of a ticket, one search at a time for each end: a new search for an end cancels the one that was
 * running for it. A search that follows typing waits for the user to stop first, so that a place is not searched letter by letter.
 */
class PlaceZoneLookup(
    private val scope: CoroutineScope,
    private val locator: PlaceLocator,
) {
    private val jobs = mutableMapOf<Any, Job>()

    /** Looks for the zone of [place] ([end] names the search: a [JourneyEnd], or the venue) and calls [onFound] with it, or with null when there is none. */
    fun start(end: Any, place: TicketPlace, type: TicketType, afterTyping: Boolean, onFound: (String?) -> Unit) {
        jobs.remove(end)?.cancel()
        if (place.isEmpty) {
            onFound(null)
            return
        }
        jobs[end] = scope.launch {
            if (afterTyping) delay(typingPauseMillis)
            var zone: String? = null
            // The address first: it is the most exact; the name when the address finds nothing
            for (query in place.searchQueries(type)) {
                zone = locator.locate(query)?.timeZone
                if (zone != null) break
            }
            onFound(zone)
        }
    }

    /** Drops the search for [end] that is running, if there is one. */
    fun cancel(end: JourneyEnd) {
        jobs.remove(end)?.cancel()
    }

    private companion object {
        const val typingPauseMillis = 700L
    }
}
