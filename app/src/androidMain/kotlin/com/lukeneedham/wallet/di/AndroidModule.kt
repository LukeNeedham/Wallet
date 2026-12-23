package com.lukeneedham.wallet.di

import com.lukeneedham.wallet.data.AndroidCalendarEventLauncher
import com.lukeneedham.wallet.data.AndroidPdfPageRenderer
import com.lukeneedham.wallet.data.AndroidTicketCodeImages
import com.lukeneedham.wallet.data.AndroidTicketCodeScanner
import com.lukeneedham.wallet.data.AndroidTicketFiles
import com.lukeneedham.wallet.data.AndroidTicketImages
import com.lukeneedham.wallet.data.AndroidTicketImporter
import com.lukeneedham.wallet.data.AndroidTicketTextExtractor
import com.lukeneedham.wallet.data.CalendarEventLauncher
import com.lukeneedham.wallet.data.PdfPageRenderer
import com.lukeneedham.wallet.data.RoomTicketRepository
import com.lukeneedham.wallet.data.TicketCodeImages
import com.lukeneedham.wallet.data.TicketCodeScanner
import com.lukeneedham.wallet.data.TicketDatabaseFactory
import com.lukeneedham.wallet.data.TicketFiles
import com.lukeneedham.wallet.data.TicketImporter
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.data.TicketTextExtractor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** The bindings of the Android target: [KoinModules] lists them through [platformModule]. */
object AndroidModule {

    val bindings = module {
        single { TicketDatabaseFactory.create(androidContext()) }
        single<TicketRepository> { RoomTicketRepository(get()) }
        single { AndroidTicketFiles(androidContext()) }
        single<TicketFiles> { get<AndroidTicketFiles>() }
        single<TicketImporter> { AndroidTicketImporter(androidContext(), get()) }
        single<PdfPageRenderer> { AndroidPdfPageRenderer(get()) }
        single<TicketTextExtractor> { AndroidTicketTextExtractor(androidContext(), get(), get()) }
        single { AndroidTicketImages(get()) }
        single<TicketCodeScanner> { AndroidTicketCodeScanner(get(), get()) }
        single<CalendarEventLauncher> { AndroidCalendarEventLauncher(androidContext()) }
        single<TicketCodeImages> { AndroidTicketCodeImages(get(), get()) }
    }
}
