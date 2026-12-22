package com.lukeneedham.wallet.data

import android.content.Context
import androidx.room.Room

/** Builds the app's database. Koin only calls it. */
object TicketDatabaseFactory {
    private const val databaseName = "wallet.db"

    fun create(context: Context): TicketDatabase =
        Room.databaseBuilder(context, TicketDatabase::class.java, databaseName).build()
}
