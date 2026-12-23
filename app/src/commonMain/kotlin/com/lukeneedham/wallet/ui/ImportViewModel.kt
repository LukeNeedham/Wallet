package com.lukeneedham.wallet.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.data.PdfPageRenderer
import com.lukeneedham.wallet.data.PlaceLocator
import com.lukeneedham.wallet.data.StagedTicket
import com.lukeneedham.wallet.data.TicketCodeScanner
import com.lukeneedham.wallet.data.TicketFiles
import com.lukeneedham.wallet.data.TicketImporter
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.data.TicketTextExtractor
import com.lukeneedham.wallet.data.TodayProvider
import com.lukeneedham.wallet.domain.JourneyExtractor
import com.lukeneedham.wallet.domain.NewTicket
import com.lukeneedham.wallet.domain.TicketDetailExtractor
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketInput
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.domain.TicketTextParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalTime

/**
 * Takes the file that was shared, reads the title, the date, the time and the QR codes and barcodes from it, and saves the ticket once the user has checked them.
 * The copy of the file is deleted again when the user leaves without saving.
 */
class ImportViewModel(
    private val sourceUri: String,
    private val importer: TicketImporter,
    private val textExtractor: TicketTextExtractor,
    private val pdfPageRenderer: PdfPageRenderer,
    private val repository: TicketRepository,
    private val todayProvider: TodayProvider,
    private val files: TicketFiles,
    placeLocator: PlaceLocator,
    private val codeScanner: TicketCodeScanner,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    private val zoneLookup = PlaceZoneLookup(viewModelScope, placeLocator)

    private val savedEvents = Channel<Unit>(Channel.BUFFERED)

    /** Emits once, when the ticket is saved. */
    val saved: Flow<Unit> = savedEvents.receiveAsFlow()

    private var staged: StagedTicket? = null
    private var isSaved = false
    private var hasPickedType = false
    private var ticketText = ""

    init {
        viewModelScope.launch { copyAndRead() }
    }

    fun onTitleChange(title: String) = edit { it.copy(title = title) }

    /** The user picked a type: it is kept, and what is read from the ticket never replaces it. */
    fun onTypeChange(type: TicketType) {
        hasPickedType = true
        // The boxes still empty are filled from the ticket's text for the new type
        edit { state ->
            state.copy(
                type = type,
                isTypeDetected = false,
                details = withFound(state.details, type),
                journey = withFoundJourney(state, type),
            )
        }
        lookupMissingZones()
    }

    fun onDetailChange(field: TicketDetailField, value: String) {
        edit { it.copy(details = it.details + (field to value)) }
        // The venue of a ticket that is not a journey says where its time zone is: the zone found for the old venue is no longer right
        if (!_uiState.value.type.hasJourney && (field == TicketDetailField.Venue || field == TicketDetailField.Address)) {
            edit { it.copy(journey = it.journey.withZone(JourneyEnd.Origin, null)) }
            lookup(JourneyEnd.Origin, afterTyping = true)
        }
    }

    fun onOriginChange(name: String) {
        // The address and the zone were of the old name
        edit { it.copy(journey = it.journey.copy(originName = name, originAddress = "", originZone = null)) }
        lookup(JourneyEnd.Origin, afterTyping = true)
    }

    fun onDestinationChange(name: String) {
        edit { it.copy(journey = it.journey.copy(destinationName = name, destinationAddress = "", destinationZone = null)) }
        lookup(JourneyEnd.Destination, afterTyping = true)
    }

    /** The user picked the time zone of [end]: it replaces the one that was found, and a search that is still running is dropped. */
    fun onZoneChange(end: JourneyEnd, zone: String) {
        zoneLookup.cancel(end)
        edit { it.copy(journey = it.journey.withZone(end, zone)) }
    }

    fun onArrivalDateChange(text: String) =
        edit { it.copy(journey = it.journey.copy(arrivalDateText = text, isArrivalDateEdited = text.isNotBlank())) }

    fun onArrivalTimeChange(text: String) = edit { it.copy(journey = it.journey.copy(arrivalTimeText = text)) }

    fun onDateChange(dateText: String) = edit { it.copy(dateText = dateText) }

    fun onTimeChange(timeText: String) = edit { it.copy(timeText = timeText) }

    fun onSave() {
        val state = _uiState.value
        val ticket = staged ?: return
        val date = parseDate(state.dateText)
        if (!state.canSave || date == null) return
        edit { it.copy(isSaving = true, hasSaveFailed = false) }
        viewModelScope.launch {
            try {
                repository.add(
                    NewTicket(
                        title = state.title.trim(),
                        fileName = ticket.fileName,
                        kind = ticket.kind,
                        type = state.type,
                        date = date,
                        time = parseTime(state.timeText),
                        journey = if (state.type.hasJourney) JourneyFieldsLogic.toJourney(state.journey) else JourneyFieldsLogic.toZoneOnly(state.journey),
                        passes = state.passes,
                        details = state.type.detailFields
                            .mapNotNull { field -> state.details[field]?.trim()?.takeIf { it.isNotEmpty() }?.let { field to it } }
                            .toMap(),
                    ),
                )
                isSaved = true
                savedEvents.send(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Cannot save the ticket", e)
                edit { it.copy(isSaving = false, hasSaveFailed = true) }
            }
        }
    }

    /** Draws the part [region] of a page of the PDF again, sharp, for a zoom that has settled. Null when it cannot. */
    suspend fun renderPdfRegion(pageIndex: Int, fullWidthPx: Int, region: Rect): ImageBitmap? {
        val ticket = staged ?: return null
        return try {
            pdfPageRenderer.renderRegion(ticket.fileName, pageIndex, fullWidthPx, region)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Cannot draw the zoomed PDF", e)
            null
        }
    }

    override fun onCleared() {
        // The copy is the user's ticket for good only once it is saved
        if (!isSaved) staged?.let { importer.discard(it.fileName) }
    }

    private suspend fun copyAndRead() {
        val ticket = try {
            // Not cancelled half way: a copy that nobody knows about would stay in the storage for good
            withContext(NonCancellable) { importer.stage(sourceUri) }
        } catch (e: Exception) {
            Logger.e("Cannot import $sourceUri", e)
            _uiState.update { it.copy(phase = ImportPhase.Failed) }
            return
        }
        if (!currentCoroutineContext().isActive) {
            // The user left while the file was being copied: onCleared did not know of it yet
            importer.discard(ticket.fileName)
            return
        }
        staged = ticket
        _uiState.update {
            it.copy(
                phase = ImportPhase.Ready,
                kind = ticket.kind,
                fileUri = files.uriOf(ticket.fileName),
            )
        }
        if (ticket.kind == TicketKind.Pdf) viewModelScope.launch { drawPages(ticket) }
        viewModelScope.launch { readCodes(ticket) }

        val text = try {
            textExtractor.extractText(ticket)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Cannot read the text of the ticket", e)
            ""
        }
        ticketText = text
        val extracted = TicketTextParser.parse(text, todayProvider.today.first())
        val title = extracted.title ?: ticket.suggestedTitle
        val foundNothing = extracted.title == null && extracted.date == null && extracted.time == null && extracted.type == null
        // What the user has typed while the ticket was being read is kept: only the boxes still empty are filled
        edit { state ->
            state.copy(
                extraction = if (foundNothing) ExtractionStatus.NothingFound else ExtractionStatus.Done,
                type = if (hasPickedType) state.type else extracted.type ?: state.type,
                isTypeDetected = !hasPickedType && extracted.type != null,
                details = withFound(state.details, if (hasPickedType) state.type else extracted.type ?: state.type),
                journey = withFoundJourney(state, if (hasPickedType) state.type else extracted.type ?: state.type, extracted.time),
                title = state.title.ifBlank { title.orEmpty() },
                dateText = state.dateText.ifBlank { extracted.date?.toString().orEmpty() },
                timeText = state.timeText.ifBlank { extracted.time?.toString().orEmpty() },
            )
        }
        lookupMissingZones()
    }

    /** The journey boxes of [state] with the empty ones filled from the ticket's text for [type]; what the user typed is kept. */
    private fun withFoundJourney(state: ImportUiState, type: TicketType, readTime: LocalTime? = null): JourneyFields {
        val departure = parseTime(state.timeText) ?: readTime
        return JourneyFieldsLogic.withFound(state.journey, JourneyExtractor.extract(ticketText, type, departure), replace = false)
    }

    private fun lookup(end: JourneyEnd, afterTyping: Boolean) {
        val state = _uiState.value
        zoneLookup.start(end, JourneyFieldsLogic.placeOf(state.type, state.details, state.journey, end), state.type, afterTyping) { zone ->
            edit { it.copy(journey = it.journey.withZone(end, zone)) }
        }
    }

    /** Looks for the time zone of each place of the journey that has a name and no zone yet. */
    private fun lookupMissingZones() {
        val state = _uiState.value
        JourneyFieldsLogic.endsOf(state.type).forEach { end ->
            val place = JourneyFieldsLogic.placeOf(state.type, state.details, state.journey, end)
            if (!place.isEmpty && place.timeZone == null) lookup(end, afterTyping = false)
        }
    }

    /** [details] with the boxes of [type] that are empty filled from the ticket's text, so that what the user typed is kept. */
    private fun withFound(details: Map<TicketDetailField, String>, type: TicketType): Map<TicketDetailField, String> {
        val found = TicketDetailExtractor.extract(ticketText, type)
        return details + found.filter { (field, _) -> details[field].isNullOrBlank() }
    }

    /** Finds the tickets of the file and their codes. The ticket cannot be saved before this is done, or it would be saved without them. */
    private suspend fun readCodes(ticket: StagedTicket) {
        val passes = try {
            codeScanner.scan(ticket)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Cannot read the codes of the ticket", e)
            emptyList()
        }
        edit { it.copy(passes = passes, isReadingCodes = false) }
    }

    private suspend fun drawPages(ticket: StagedTicket) {
        val pages = try {
            pdfPageRenderer.render(ticket.fileName, pageWidthPx, maxPages)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Cannot draw the PDF", e)
            emptyList()
        }
        _uiState.update { it.copy(pdfPages = pages) }
    }

    /** Applies [change], then works out again what the boxes say about the date and the time, and whether the ticket can be saved. */
    private fun edit(change: (ImportUiState) -> ImportUiState) {
        _uiState.update { state ->
            val changed = change(state)
            val date = parseDate(changed.dateText)
            val time = parseTime(changed.timeText)
            val isTimeInvalid = changed.timeText.isNotBlank() && time == null
            val journey = if (changed.type.hasJourney) JourneyFieldsLogic.derive(changed.journey, date, time) else changed.journey
            val calculated = journey.calculatedDuration
            val details = if (changed.type.hasJourney && calculated != null) {
                changed.details + (TicketDetailField.Duration to calculated)
            } else {
                changed.details
            }
            val isJourneyInvalid = changed.type.hasJourney && (journey.isArrivalDateInvalid || journey.isArrivalTimeInvalid)
            changed.copy(
                journey = journey,
                details = details,
                isDateInvalid = changed.dateText.isNotBlank() && date == null,
                isTimeInvalid = isTimeInvalid,
                canSave = changed.phase == ImportPhase.Ready && !changed.isSaving && !changed.isReadingCodes &&
                    changed.title.isNotBlank() && date != null && !isTimeInvalid && !isJourneyInvalid,
            )
        }
    }

    private fun parseDate(text: String) = TicketInput.parseDate(text)

    private fun parseTime(text: String) = TicketInput.parseTime(text)

    private companion object {
        const val pageWidthPx = 1400
        const val maxPages = 5
    }
}
