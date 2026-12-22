package com.lukeneedham.wallet.fakes

import com.lukeneedham.wallet.data.LocatedPlace
import com.lukeneedham.wallet.data.PlaceLocator

/** Finds the places of [zones] (query to time zone), and records every query. */
class FakePlaceLocator(private val zones: Map<String, String> = emptyMap()) : PlaceLocator {

    val queries = mutableListOf<String>()

    override suspend fun locate(query: String): LocatedPlace? {
        queries += query
        return zones[query]?.let { LocatedPlace(0.0, 0.0, it) }
    }
}
