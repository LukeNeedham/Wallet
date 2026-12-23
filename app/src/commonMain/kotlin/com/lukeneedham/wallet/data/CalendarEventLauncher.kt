package com.lukeneedham.wallet.data

import com.lukeneedham.wallet.domain.CalendarEvent

/** Opens the calendar app of the phone on a new [CalendarEvent], filled in, for the user to save. */
interface CalendarEventLauncher {
    /** Returns false when there is no calendar app to open. */
    fun add(event: CalendarEvent): Boolean
}
