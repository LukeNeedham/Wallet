package com.lukeneedham.wallet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.data.PlaceLocator
import com.lukeneedham.wallet.data.StagedTicket
import com.lukeneedham.wallet.data.TicketCodeScanner
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.data.TicketTextExtractor
import com.lukeneedham.wallet.domain.JourneyExtractor
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketDetailExtractor
import com.lukeneedham.wallet.domain.TicketInput
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.domain.TicketTypeDetector
import com.lukeneedham.wallet.domain.TicketType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Edits every field of the saved ticket [ticketId]: the title, the type, the date and the time. The ticket's file stays as it is. */
class EditViewModel(
    private val ticketId: Long,
    private val repository: TicketRepository,
    private val textExtractor: TicketTextExtractor,
    placeLocator: PlaceLocator,
    private val codeScanner: TicketCodeScanner,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    private val zoneLookup = PlaceZoneLookup(viewModelScope, placeLocator)

    private val savedEvents = Channel<Unit>(Channel.BUFFERED)

    /** Emits once, when the changes are saved. */
    val saved: Flow<Unit> = savedEvents.receiveAsFlow()

    private var original: Ticket? = null

    /** The tickets of the file with their codes: as saved, or as found when the file is read again. */
    private var passes: List<TicketPass> = emptyList()

    init {
        viewModelScope.launch { load() }
    }

    fun onTitleChange(title: String) = edit { it.copy(title = title) }

    fun onTypeChange(type: TicketType) {
        edit { it.copy(type = type) }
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

    /**
     * Reads the ticket's file again and sets the type and the details from it, for a ticket that was saved before they were read, or
     * read wrongly. What is found replaces the boxes; the title, the date and the time are left as they are.
     */
    fun onReread() {
        val ticket = original ?: return
        if (_uiState.value.reread == RereadStatus.Reading) return
        edit { it.copy(reread = RereadStatus.Reading) }
        viewModelScope.launch {
            val staged = StagedTicket(fileName = ticket.fileName, kind = ticket.kind, suggestedTitle = null)
            val text = try {
                textExtractor.extractText(staged)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Cannot read ticket $ticketId again", e)
                ""
            }
            try {
                passes = codeScanner.scan(staged)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The tickets that are saved stay
                Logger.e("Cannot read the codes of ticket $ticketId again", e)
            }
            val detectedType = TicketTypeDetector.detect(text)
            edit { state ->
                val type = detectedType ?: state.type
                val found = TicketDetailExtractor.extract(text, type)
                val foundPlaces = JourneyExtractor.extract(text, type, TicketInput.parseTime(state.timeText)).let { it.origin != null || it.destination != null }
                state.copy(
                    type = type,
                    details = state.details + found,
                    journey = JourneyFieldsLogic.withFound(
                        state.journey,
                        JourneyExtractor.extract(text, type, TicketInput.parseTime(state.timeText)),
                        replace = true,
                    ),
                    reread = if (detectedType == null && found.isEmpty() && !foundPlaces) RereadStatus.NothingFound else RereadStatus.Done,
                )
            }
            lookupMissingZones()
        }
    }

    fun onSave() {
        val state = _uiState.value
        val ticket = original ?: return
        val date = TicketInput.parseDate(state.dateText)
        if (!state.canSave || date == null) return
        edit { it.copy(isSaving = true, hasSaveFailed = false) }
        viewModelScope.launch {
            try {
                repository.update(
                    ticket.copy(
                        title = state.title.trim(),
                        type = state.type,
                        journey = if (state.type.hasJourney) JourneyFieldsLogic.toJourney(state.journey) else JourneyFieldsLogic.toZoneOnly(state.journey),
                        details = state.type.detailFields
                            .mapNotNull { field -> state.details[field]?.trim()?.takeIf { it.isNotEmpty() }?.let { field to it } }
                            .toMap(),
                        passes = passes,
                        date = date,
                        time = TicketInput.parseTime(state.timeText),
                    ),
                )
                savedEvents.send(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Cannot save the changes to ticket $ticketId", e)
                edit { it.copy(isSaving = false, hasSaveFailed = true) }
            }
        }
    }

    private suspend fun load() {
        val ticket = repository.observeAll().first().firstOrNull { it.id == ticketId }
        if (ticket == null) {
            _uiState.update { it.copy(phase = EditPhase.NotFound) }
            return
        }
        original = ticket
        passes = ticket.passes
        edit {
            it.copy(
                phase = EditPhase.Ready,
                title = ticket.title,
                type = ticket.type,
                details = ticket.details,
                journey = JourneyFieldsLogic.from(ticket.journey),
                dateText = ticket.date.toString(),
                timeText = ticket.time?.toString().orEmpty(),
            )
        }
        lookupMissingZones()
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

    /** Applies [change], then works out again what the boxes say about the date and the time, and whether the changes can be saved. */
    private fun edit(change: (EditUiState) -> EditUiState) {
        _uiState.update { state ->
            val changed = change(state)
            val date = TicketInput.parseDate(changed.dateText)
            val time = TicketInput.parseTime(changed.timeText)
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
                canSave = changed.phase == EditPhase.Ready && !changed.isSaving &&
                    changed.title.isNotBlank() && date != null && !isTimeInvalid && !isJourneyInvalid,
            )
        }
    }
}
