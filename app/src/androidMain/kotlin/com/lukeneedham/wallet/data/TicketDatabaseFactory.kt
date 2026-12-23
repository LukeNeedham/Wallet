package com.lukeneedham.wallet.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lukeneedham.wallet.BuildConfig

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

    /** Version 4 adds the journey of a ticket (the two places, their time zones and the arrival): the tickets saved before it have none. */
    private val addJourney = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            listOf("originName", "originAddress", "originZone", "destinationName", "destinationAddress", "destinationZone", "arrivalDate", "arrivalTime")
                .forEach { column -> db.execSQL("ALTER TABLE tickets ADD COLUMN $column TEXT") }
        }
    }

    /** Version 5 adds the tickets of a file (one per person) with their QR codes and barcodes: the tickets saved before it have none. */
    private val addPasses = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE tickets ADD COLUMN passes TEXT NOT NULL DEFAULT '[]'")
        }
    }

    /** Version 6 gives every ticket a random id (a UUID) for its link, so the tickets saved before it each get one here. */
    private val addUid = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE tickets ADD COLUMN uid TEXT")
            // randomblob gives a new value for every row; the 4 and the 8, 9, a or b are the version and variant digits of a UUID
            db.execSQL(
                "UPDATE tickets SET uid = lower(hex(randomblob(4))) || '-' || lower(hex(randomblob(2))) || '-4' || substr(lower(hex(randomblob(2))), 2) " +
                    "|| '-' || substr('89ab', abs(random()) % 4 + 1, 1) || substr(lower(hex(randomblob(2))), 2) || '-' || lower(hex(randomblob(6)))",
            )
        }
    }

    /**
     * The downgrade is for testing branches that were installed one over the other, so only a debug build has it: a release build that meets
     * a newer database keeps Room's crash, which loses nothing, instead of dropping the data that it does not know. A debug build copies the
     * database aside before it drops anything ([TicketDatabaseBackup]).
     */
    fun create(context: Context): TicketDatabase {
        val builder = Room.databaseBuilder(context, TicketDatabase::class.java, databaseName)
            .addMigrations(addType, addDetails, addJourney, addPasses, addUid)
        if (BuildConfig.DEBUG) {
            TicketDatabaseBackup.backUpIfNewer(context, databaseName, TicketDatabase.version)
            builder.addMigrations(*TicketDowngrade.migrations())
        }
        return builder.build()
    }
}
