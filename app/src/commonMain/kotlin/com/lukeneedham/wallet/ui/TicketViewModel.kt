package com.lukeneedham.wallet.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.data.PdfPageRenderer
import com.lukeneedham.wallet.data.TicketCodeImages
import com.lukeneedham.wallet.data.TicketFiles
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.data.TodayProvider
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketSchedule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Loads the group of tickets that [ticketId] is in once, so that the pages do not move under the user's finger (when midnight
 * passes, say), and draws the PDFs as the user swipes to them.
 */
class TicketViewModel(
    private val ticketId: Long,
    private val repository: TicketRepository,
    private val todayProvider: TodayProvider,
    private val files: TicketFiles,
    private val pdfPageRenderer: PdfPageRenderer,
    private val codeImages: TicketCodeImages,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val drawingJobs = mutableMapOf<Long, Job>()
    private val codeJobs = mutableMapOf<Long, Job>()

    /** The index of the ticket that is shown. */
    private var shownIndex = 0

    init {
        viewModelScope.launch {
            load()
            keepTicketsUpToDate()
        }
    }

    /** A ticket that is edited keeps its place in the pager: only its details change. */
    private suspend fun keepTicketsUpToDate() {
        repository.observeAll().collect { tickets ->
            val byId = tickets.associateBy { it.id }
            // A ticket whose codes were read again: the pictures of the old ones are let go, and cut again for the new ones
            val reRead = _uiState.value.items.map { it.ticket }.filter { old -> byId[old.id]?.let { it.passes != old.passes } == true }.map { it.id }
            reRead.forEach { id -> codeJobs.remove(id)?.cancel() }
            _uiState.update { state ->
                state.copy(
                    items = state.items.map { item -> byId[item.ticket.id]?.let { item.copy(ticket = it) } ?: item },
                    codeImages = state.codeImages.filterKeys { it !in reRead },
                )
            }
            if (reRead.isNotEmpty()) onPageShown(shownIndex)
        }
    }

    private suspend fun load() {
        val tickets = repository.observeAll().first()
        val today = todayProvider.today.first()
        val opened = tickets.firstOrNull { it.id == ticketId }
        val group = when {
            opened == null -> emptyList()
            TicketSchedule.isPrevious(opened, today) -> TicketSchedule.previous(tickets, today)
            else -> TicketSchedule.upcoming(tickets, today)
        }
        val items = group.map { TicketPageItem(ticket = it, fileUri = files.uriOf(it)) }
        _uiState.update {
            it.copy(
                isLoading = false,
                items = items,
                initialPage = items.indexOfFirst { item -> item.ticket.id == ticketId }.coerceAtLeast(0),
            )
        }
    }

    fun onSectionChange(section: TicketSection) = _uiState.update { it.copy(section = section) }

    /** The user is looking at the ticket at [index]: draws its PDF, and the PDFs next to it so that a swipe finds them ready. */
    fun onPageShown(index: Int) {
        shownIndex = index
        val items = _uiState.value.items
        val nearby = (index - 1..index + 1).mapNotNull { items.getOrNull(it)?.ticket }
        drawCodes(nearby.filter { it.passCodes.isNotEmpty() })
        val wanted = nearby
            .filter { it.kind == TicketKind.Pdf }
            .map { it.id }
            .toSet()

        // The pages of the other PDFs are let go: they are big
        _uiState.update { state -> state.copy(pdfPages = state.pdfPages.filterKeys { it in wanted }) }
        drawingJobs.keys.filter { it !in wanted }.forEach { drawingJobs.remove(it)?.cancel() }

        items.map { it.ticket }
            .filter { it.id in wanted && it.id !in drawingJobs && it.id !in _uiState.value.pdfPages }
            .forEach { ticket ->
                drawingJobs[ticket.id] = viewModelScope.launch {
                    val pages = try {
                        pdfPageRenderer.render(ticket.fileName, pageWidthPx, maxPages)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Logger.e("Cannot draw the PDF of ticket ${ticket.id}", e)
                        emptyList()
                    }
                    _uiState.update { it.copy(pdfPages = it.pdfPages + (ticket.id to pages)) }
                }
            }
    }

    /** Cuts the codes out of the files of [tickets], and lets go of the pictures of the other tickets: they are big. */
    private fun drawCodes(tickets: List<Ticket>) {
        val wanted = tickets.map { it.id }.toSet()
        _uiState.update { state -> state.copy(codeImages = state.codeImages.filterKeys { it in wanted }) }
        codeJobs.keys.filter { it !in wanted }.forEach { codeJobs.remove(it)?.cancel() }

        tickets
            .filter { it.id !in codeJobs && it.id !in _uiState.value.codeImages }
            .forEach { ticket ->
                codeJobs[ticket.id] = viewModelScope.launch {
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
                    _uiState.update { it.copy(codeImages = it.codeImages + (ticket.id to pictures)) }
                }
            }
    }

    /** Draws the part [region] of a page of the PDF of ticket [ticketId] again, sharp, for a zoom that has settled. Null when it cannot. */
    suspend fun renderPdfRegion(ticketId: Long, pageIndex: Int, fullWidthPx: Int, region: Rect): ImageBitmap? {
        val ticket = _uiState.value.items.firstOrNull { it.ticket.id == ticketId }?.ticket ?: return null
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
