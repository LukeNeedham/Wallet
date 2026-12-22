package com.lukeneedham.wallet.di

import com.lukeneedham.wallet.data.PlaceLocator
import com.lukeneedham.wallet.network.HttpClientFactory
import com.lukeneedham.wallet.network.NetworkPlaceLocator
import org.koin.dsl.module

/** The bindings of the networking layer: `App` starts Koin with them next to [KoinModules]. */
object NetworkModule {

    val bindings = module {
        single { HttpClientFactory.create() }
        single<PlaceLocator> { NetworkPlaceLocator(get()) }
    }
}
