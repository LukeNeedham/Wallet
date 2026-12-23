package com.lukeneedham.wallet.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** A row of the tickets table. The date is stored as ISO text (`2026-12-22`) and the time as `19:30`, null when there is none. */
@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val fileName: String,
    val kind: String,
    /** The name of a `TicketType`. */
    @ColumnInfo(defaultValue = "Other") val type: String = "Other",
    @ColumnInfo(defaultValue = "{}") val details: String = "{}",
    /** The journey of a bus, train or flight; null where there is none. The zones are `Europe/Amsterdam`, the arrival is `2026-12-23` and `09:10`. */
    val originName: String? = null,
    val originAddress: String? = null,
    val originZone: String? = null,
    val destinationName: String? = null,
    val destinationAddress: String? = null,
    val destinationZone: String? = null,
    val arrivalDate: String? = null,
    val arrivalTime: String? = null,
    /** The tickets of the file, with their codes, as JSON (see `TicketPassesCodec`). */
    @ColumnInfo(defaultValue = "[]") val passes: String = "[]",
    /** The `uid` of the ticket; null only before the migration to version 6 has given every row one. */
    val uid: String? = null,
    val date: String,
    val time: String?,
)
