package com.lukeneedham.wallet.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The migrations that open a database of a newer version than the app's, which happens when a build of another branch (with a newer
 * schema) was installed first. The newer schema is not known here, so every migration from one of the next [versionsAhead] versions
 * down to [TicketDatabase.version] rebuilds the tickets table as this build knows it: the columns it does not know are dropped, and
 * their data with them. The tickets, and the files of the tickets, stay. Only a debug build registers it ([TicketDatabaseFactory]), and
 * [TicketDatabaseBackup] has copied the database aside first.
 *
 * **Keep [createTicketsTable] the same as the table of `TicketEntity`** whenever the entity changes: Room checks it after the migration.
 */
object TicketDowngrade {
    private const val versionsAhead = 20
    private const val table = "tickets"

    fun migrations(): Array<Migration> =
        ((TicketDatabase.version + 1)..(TicketDatabase.version + versionsAhead)).map { from ->
            object : Migration(from, TicketDatabase.version) {
                override fun migrate(db: SupportSQLiteDatabase) = rebuild(db)
            }
        }.toTypedArray()

    private fun rebuild(db: SupportSQLiteDatabase) {
        val known = columns.map { it.substringBefore(' ') }
        val existing = db.query("PRAGMA table_info($table)").use { cursor ->
            val names = mutableListOf<String>()
            while (cursor.moveToNext()) names += cursor.getString(cursor.getColumnIndexOrThrow("name"))
            names
        }
        val kept = known.filter { it in existing }.joinToString(", ")
        db.execSQL("DROP TABLE IF EXISTS ${table}_old")
        db.execSQL("ALTER TABLE $table RENAME TO ${table}_old")
        db.execSQL(createTicketsTable)
        db.execSQL("INSERT INTO $table ($kept) SELECT $kept FROM ${table}_old")
        db.execSQL("DROP TABLE ${table}_old")
    }

    /** The names of the columns of the table, for the test that keeps them the same as the entity's. */
    internal val columnNames: List<String> get() = columns.map { it.substringBefore(' ') }

    private val columns = listOf(
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL",
        "title TEXT NOT NULL",
        "fileName TEXT NOT NULL",
        "kind TEXT NOT NULL",
        "type TEXT NOT NULL DEFAULT 'Other'",
        "details TEXT NOT NULL DEFAULT '{}'",
        "originName TEXT",
        "originAddress TEXT",
        "originZone TEXT",
        "destinationName TEXT",
        "destinationAddress TEXT",
        "destinationZone TEXT",
        "arrivalDate TEXT",
        "arrivalTime TEXT",
        "passes TEXT NOT NULL DEFAULT '[]'",
        "uid TEXT",
        "date TEXT NOT NULL",
        "time TEXT",
    )

    private val createTicketsTable = "CREATE TABLE $table (${columns.joinToString(", ")})"
}
