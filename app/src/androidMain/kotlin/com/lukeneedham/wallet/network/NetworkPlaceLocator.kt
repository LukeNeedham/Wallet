package com.lukeneedham.wallet.network

import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.data.LocatedPlace
import com.lukeneedham.wallet.data.PlaceLocator
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CancellationException

/**
 * [PlaceLocator] on the web: Nominatim (OpenStreetMap) finds where a place is, and Open-Meteo says which time zone those coordinates
 * are in. Only the text of the place is sent. A call that fails is logged and gives null.
 */
class NetworkPlaceLocator(private val client: HttpClient) : PlaceLocator {

    override suspend fun locate(query: String): LocatedPlace? {
        if (query.isBlank()) return null
        return try {
            val result = client.get(searchUrl) {
                header(HttpHeaders.UserAgent, userAgent)
                parameter("q", query)
                parameter("format", "jsonv2")
                parameter("limit", "1")
            }.body<List<SearchResultDto>>().firstOrNull()
            val latitude = result?.lat?.toDoubleOrNull() ?: return null
            val longitude = result.lon?.toDoubleOrNull() ?: return null
            val zone = client.get(timeZoneUrl) {
                parameter("latitude", latitude.toString())
                parameter("longitude", longitude.toString())
                parameter("current", "temperature_2m")
                parameter("timezone", "auto")
                parameter("forecast_days", "1")
            }.body<TimeZoneDto>().timezone
            if (zone.isNullOrBlank()) null else LocatedPlace(latitude, longitude, zone)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Cannot locate $query", e)
            null
        }
    }

    private companion object {
        const val searchUrl = "https://nominatim.openstreetmap.org/search"
        const val timeZoneUrl = "https://api.open-meteo.com/v1/forecast"

        // Nominatim asks every app to say who it is
        const val userAgent = "WalletApp/1.0 (Android ticket wallet)"
    }
}
