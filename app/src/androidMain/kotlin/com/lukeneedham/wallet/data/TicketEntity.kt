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
    val date: String,
    val time: String?,
)
