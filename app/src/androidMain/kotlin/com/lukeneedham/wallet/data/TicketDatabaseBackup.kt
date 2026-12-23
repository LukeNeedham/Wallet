package com.lukeneedham.wallet.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.lukeneedham.common.logger.Logger
import java.io.File

/**
 * Copies the database aside before a build of an older version opens it. [TicketDowngrade] drops what the older build does not know, so
 * the copy is the way back: `wallet-v7.db.bak` holds the database as the build of version 7 left it, with its WAL files, and replaces the
 * copy of an earlier downgrade from the same version. It never throws: a backup that fails is logged, and the app opens as it would.
 */
object TicketDatabaseBackup {

    /** Copies the files of [databaseName] when its version is higher than [appVersion]; true when it did. */
    fun backUpIfNewer(context: Context, databaseName: String, appVersion: Int): Boolean = try {
        val file = context.getDatabasePath(databaseName)
        val version = if (file.exists()) versionOf(file) else 0
        if (version > appVersion) {
            copy(file, version)
            Logger.w("The database is of version $version and the app of $appVersion: it was copied to ${backupOf(file, version, "").name} before it is opened")
            true
        } else {
            false
        }
    } catch (e: Exception) {
        Logger.e("Cannot copy the database before it is opened", e)
        false
    }

    private fun versionOf(file: File): Int {
        val db = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
        return db.use { it.version }
    }

    /** The database, and its WAL and shared-memory files that hold what was written last, copied together so that they stay consistent. */
    private fun copy(file: File, version: Int) {
        for (suffix in listOf("", "-wal", "-shm")) {
            val source = File(file.path + suffix)
            val target = backupOf(file, version, suffix)
            if (source.exists()) source.copyTo(target, overwrite = true) else target.delete()
        }
    }

    private fun backupOf(file: File, version: Int, suffix: String) =
        File(file.parentFile, "${file.nameWithoutExtension}-v$version.${file.extension}.bak$suffix")
}
