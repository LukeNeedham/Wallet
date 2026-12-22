package com.lukeneedham.wallet.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Builds the app's database. Koin only calls it. */
object TicketDatabaseFactory {
    private const val databaseName = "wallet.db"

    /** Version 2 adds the type of a ticket: the tickets saved before it are of the type Other. */
    private val addType = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE tickets ADD COLUMN type TEXT NOT NULL DEFAULT 'Other'")
        }
    }

    /** Version 3 adds the details of a ticket (platform, flight number, ...): the tickets saved before it have none. */
    private val addDetails = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE tickets ADD COLUMN details TEXT NOT NULL DEFAULT '{}'")
        }
    }

    fun create(context: Context): TicketDatabase =
        Room.databaseBuilder(context, TicketDatabase::class.java, databaseName).addMigrations(addType, addDetails).build()
}
