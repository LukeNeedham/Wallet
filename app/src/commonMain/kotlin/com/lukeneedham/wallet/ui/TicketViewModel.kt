package com.lukeneedham.wallet.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.data.PdfPageRenderer
import com.lukeneedham.wallet.data.TicketFiles
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.data.TodayProvider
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
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val drawingJobs = mutableMapOf<Long, Job>()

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
            _uiState.update { state ->
                state.copy(items = state.items.map { item -> byId[item.ticket.id]?.let { item.copy(ticket = it) } ?: item })
            }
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

    /** The user is looking at the ticket at [index]: draws its PDF, and the PDFs next to it so that a swipe finds them ready. */
    fun onPageShown(index: Int) {
        val items = _uiState.value.items
        val wanted = (index - 1..index + 1)
            .mapNotNull { items.getOrNull(it)?.ticket }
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
