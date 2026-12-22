package com.lukeneedham.wallet.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TicketEntity::class], version = TicketDatabase.version)
abstract class TicketDatabase : RoomDatabase() {
    abstract fun ticketDao(): TicketDao

    companion object {
        /** The version of the schema. A new version needs a migration up, and `TicketDowngrade` must still describe the table. */
        const val version = 4
    }
}
