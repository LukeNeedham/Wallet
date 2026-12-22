package com.lukeneedham.wallet.network

import com.lukeneedham.wallet.data.PlaceLocator
import org.koin.dsl.module

/** The bindings of the networking layer: `App` starts Koin with them next to [com.lukeneedham.wallet.di.KoinModules]. */
object NetworkModule {

    val bindings = module {
        single { HttpClientFactory.create() }
        single<PlaceLocator> { NetworkPlaceLocator(get()) }
    }
}
