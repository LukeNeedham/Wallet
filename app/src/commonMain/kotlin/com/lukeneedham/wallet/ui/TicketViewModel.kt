package com.lukeneedham.wallet.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.data.CalendarEventLauncher
import com.lukeneedham.wallet.data.PdfPageRenderer
import com.lukeneedham.wallet.data.TicketCodeImages
import com.lukeneedham.wallet.data.TicketFiles
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketCalendarEvents
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketLink
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.calendar_event_description
import com.lukeneedham.wallet.generated.resources.calendar_event_local_time
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.getString

/**
 * Loads the ticket [ticketId], draws its PDF and cuts its QR codes and barcodes out of the file. A ticket that is edited updates in
 * place; when its codes were read again they are cut out again.
 */
class TicketViewModel(
    private val ticketId: Long,
    private val repository: TicketRepository,
    private val files: TicketFiles,
    private val pdfPageRenderer: PdfPageRenderer,
    private val codeImages: TicketCodeImages,
    private val calendar: CalendarEventLauncher,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private var codesJob: Job? = null

    private val deletedEvents = Channel<Unit>(Channel.BUFFERED)

    /** Emits once, when the ticket and its file are deleted. */
    val deleted: Flow<Unit> = deletedEvents.receiveAsFlow()

    init {
        viewModelScope.launch {
            load()
            keepTicketUpToDate()
        }
    }

    private suspend fun load() {
        val ticket = repository.observeAll().first().firstOrNull { it.id == ticketId }
        _uiState.update { it.copy(isLoading = false, item = ticket?.let { found -> itemOf(found) }) }
        if (ticket == null) return
        if (ticket.kind == TicketKind.Pdf) viewModelScope.launch { drawPages(ticket) }
        drawCodes(ticket)
    }

    private suspend fun keepTicketUpToDate() {
        repository.observeAll().collect { tickets ->
            val ticket = tickets.firstOrNull { it.id == ticketId } ?: return@collect
            val old = _uiState.value.item?.ticket
            _uiState.update { it.copy(item = itemOf(ticket)) }
            if (old != null && old.passes != ticket.passes) drawCodes(ticket)
        }
    }

    private fun itemOf(ticket: Ticket) = TicketPageItem(ticket = ticket, fileUri = files.uriOf(ticket))

    private suspend fun drawPages(ticket: Ticket) {
        val pages = try {
            pdfPageRenderer.render(ticket.fileName, pageWidthPx, maxPages)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Cannot draw the PDF of ticket ${ticket.id}", e)
            emptyList()
        }
        _uiState.update { it.copy(pdfPages = pages) }
    }

    /** Cuts the codes of [ticket] out of its file, one after the other; the pictures of the codes it had before are let go. */
    private fun drawCodes(ticket: Ticket) {
        codesJob?.cancel()
        _uiState.update { it.copy(codeImages = null) }
        if (ticket.passCodes.isEmpty()) return
        codesJob = viewModelScope.launch {
            val pictures = ticket.passCodes.map { passCode ->
                try {
                    codeImages.render(ticket.fileName, ticket.kind, passCode.code)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logger.e("Cannot cut a code out of ticket ${ticket.id}", e)
                    null
                }
            }
            _uiState.update { it.copy(codeImages = pictures) }
        }
    }

    /** Deletes the ticket and its file for good, so that the file can be imported again. */
    fun delete() {
        val ticket = _uiState.value.item?.ticket ?: return
        viewModelScope.launch {
            try {
                repository.delete(ticket.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Cannot delete ticket ${ticket.id}", e)
                return@launch
            }
            files.delete(ticket.fileName)
            deletedEvents.send(Unit)
        }
    }

    /** Opens the calendar app on an event for the ticket, with the link that opens the ticket in the app in its description. */
    fun addToCalendar() {
        val ticket = _uiState.value.item?.ticket ?: return
        viewModelScope.launch {
            val description = getString(Res.string.calendar_event_description, TicketLink.url(ticket.uid))
            val deviceZone = TimeZone.currentSystemDefault()
            // Some calendar apps show the event in the zone of the phone: the time at the place is written in the description
            val localTime = TicketCalendarEvents.localTimeText(ticket, deviceZone)
                ?.let { getString(Res.string.calendar_event_local_time, it) }
            val event = TicketCalendarEvents.of(ticket, listOfNotNull(localTime, description).joinToString("\n\n"), deviceZone)
            _uiState.update { it.copy(isCalendarMissing = !calendar.add(event)) }
        }
    }

    /** Draws the part [region] of a page of the PDF again, sharp, for a zoom that has settled. Null when it cannot. */
    suspend fun renderPdfRegion(pageIndex: Int, fullWidthPx: Int, region: Rect): ImageBitmap? {
        val ticket = _uiState.value.item?.ticket ?: return null
        return try {
            pdfPageRenderer.renderRegion(ticket.fileName, pageIndex, fullWidthPx, region)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Cannot draw the zoomed PDF of ticket $ticketId", e)
            null
        }
    }

    private companion object {
        const val pageWidthPx = 1400
        const val maxPages = 5
    }
}
