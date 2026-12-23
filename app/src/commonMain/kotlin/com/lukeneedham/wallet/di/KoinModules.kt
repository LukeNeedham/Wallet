package com.lukeneedham.wallet.di

import com.lukeneedham.common.DebugKit
import com.lukeneedham.wallet.data.SystemTodayProvider
import com.lukeneedham.wallet.data.TicketLinkResolver
import com.lukeneedham.wallet.data.TodayProvider
import com.lukeneedham.wallet.ui.EditViewModel
import com.lukeneedham.wallet.ui.ImportViewModel
import com.lukeneedham.wallet.ui.PreviousViewModel
import com.lukeneedham.wallet.ui.SettingsViewModel
import com.lukeneedham.wallet.ui.TicketViewModel
import com.lukeneedham.wallet.ui.UpcomingViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** All of the app's Koin modules: `App` starts Koin with [modules]. A feature with many bindings gets an object of its own that this one lists. */
object KoinModules {

    private val app = module {
        single<TodayProvider> { SystemTodayProvider() }
        single { TicketLinkResolver(get()) }
        viewModel { SettingsViewModel(isDebugEnabled = DebugKit.enabled) }
        viewModel { UpcomingViewModel(get(), get()) }
        viewModel { PreviousViewModel(get(), get()) }
        viewModel { (ticketId: Long) -> TicketViewModel(ticketId, get(), get(), get(), get(), get()) }
        viewModel { (ticketId: Long) -> EditViewModel(ticketId, get(), get(), get(), get()) }
        viewModel { (sourceUri: String) -> ImportViewModel(sourceUri, get(), get(), get(), get(), get(), get(), get(), get()) }
    }

    val modules: List<Module> = listOf(app, platformModule())
}
