package com.lukeneedham.wallet.data

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.domain.TicketKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/** [TicketImporter] that copies the shared file into the tickets folder under a name of its own. */
class AndroidTicketImporter(
    private val context: Context,
    private val files: AndroidTicketFiles,
) : TicketImporter {

    override suspend fun stage(sourceUri: String): StagedTicket = withContext(Dispatchers.IO) {
        val uri = Uri.parse(sourceUri)
        val fileName = UUID.randomUUID().toString()
        val target = files.fileOf(fileName)
        try {
            val input = requireNotNull(context.contentResolver.openInputStream(uri)) { "Cannot open $sourceUri" }
            input.use { source -> target.outputStream().use { source.copyTo(it) } }
            // The kind comes from what the file holds, not from the type the sharing app claims: file managers often say it is just a file
            val kind = requireNotNull(kindOf(target)) { "Not an image or a PDF: $sourceUri" }
            StagedTicket(fileName = fileName, kind = kind, suggestedTitle = displayName(uri))
        } catch (e: Exception) {
            target.delete()
            throw e
        }
    }

    override fun discard(fileName: String) {
        if (!files.fileOf(fileName).delete()) Logger.w("Could not delete the unsaved ticket file $fileName")
    }

    private fun kindOf(file: File): TicketKind? {
        val start = ByteArray(pdfMarker.size)
        val read = file.inputStream().use { it.read(start) }
        if (read == start.size && start.contentEquals(pdfMarker)) return TicketKind.Pdf

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        return if (bounds.outWidth > 0 && bounds.outHeight > 0) TicketKind.Image else null
    }

    /** The name of the original file without its extension, when the sharing app says it. */
    private fun displayName(uri: Uri): String? = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0)?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } else null
        }
    } catch (e: Exception) {
        Logger.w("Cannot read the name of $uri", e)
        null
    }

    private companion object {
        val pdfMarker = "%PDF-".toByteArray(Charsets.US_ASCII)
    }
}
