package com.lukeneedham.wallet.network

import kotlinx.serialization.Serializable

/** One result of a search of Nominatim (OpenStreetMap): the coordinates come as text. */
@Serializable
data class SearchResultDto(
    val lat: String? = null,
    val lon: String? = null,
)

/** The answer of Open-Meteo: only the time zone of the coordinates is read. */
@Serializable
data class TimeZoneDto(
    val timezone: String? = null,
)
