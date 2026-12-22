package com.lukeneedham.wallet.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The destinations of the app, one per page: [Upcoming] is `UpcomingPage`, and so on. */
@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Upcoming : Route

    @Serializable
    data object Previous : Route

    /** The tickets to swipe between, opened at the ticket with [ticketId]. */
    @Serializable
    data class Ticket(val ticketId: Long) : Route

    /** Edits the fields of the saved ticket with [ticketId]. */
    @Serializable
    data class Edit(val ticketId: Long) : Route

    /** Adds the file at [sourceUri], which another app shared with this one. */
    @Serializable
    data class Import(val sourceUri: String) : Route

    @Serializable
    data object Settings : Route

    @Serializable
    data object Debug : Route

    @Serializable
    data object Logs : Route

    @Serializable
    data object Crashes : Route

    @Serializable
    data object Network : Route
}
