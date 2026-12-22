package com.lukeneedham.wallet.data

/** Where a place is on the map, and which time zone that is in (`Europe/Amsterdam`). */
data class LocatedPlace(
    val latitude: Double,
    val longitude: Double,
    val timeZone: String,
)

/** Finds a place from the words that name it, to know its time zone. */
interface PlaceLocator {
    /** The best match for [query], or null when there is none or the search failed (it never throws, apart from being cancelled). */
    suspend fun locate(query: String): LocatedPlace?
}
