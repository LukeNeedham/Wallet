package com.lukeneedham.wallet.network

import com.lukeneedham.common.network.NetworkLogInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Builds the app's one HTTP client. Koin only calls it. */
object HttpClientFactory {

    /** Lenient, so that no answer of a web API can crash the app. */
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    fun create(): HttpClient = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(json) }
        // Mandatory on every client: the network page of the debug pages shows these calls
        engine { addInterceptor(NetworkLogInterceptor()) }
    }
}
