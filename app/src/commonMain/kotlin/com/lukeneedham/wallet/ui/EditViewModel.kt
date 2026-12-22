package com.lukeneedham.wallet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.data.StagedTicket
import com.lukeneedham.wallet.data.TicketRepository
import com.lukeneedham.wallet.data.TicketTextExtractor
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketDetailExtractor
import com.lukeneedham.wallet.domain.TicketInput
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
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    private val savedEvents = Channel<Unit>(Channel.BUFFERED)

    /** Emits once, when the changes are saved. */
    val saved: Flow<Unit> = savedEvents.receiveAsFlow()

    private var original: Ticket? = null

    init {
        viewModelScope.launch { load() }
    }

    fun onTitleChange(title: String) = edit { it.copy(title = title) }

    fun onTypeChange(type: TicketType) = edit { it.copy(type = type) }

    fun onDetailChange(field: TicketDetailField, value: String) = edit { it.copy(details = it.details + (field to value)) }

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
            val text = try {
                textExtractor.extractText(StagedTicket(fileName = ticket.fileName, kind = ticket.kind, suggestedTitle = null))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Cannot read ticket $ticketId again", e)
                ""
            }
            val detectedType = TicketTypeDetector.detect(text)
            edit { state ->
                val type = detectedType ?: state.type
                val found = TicketDetailExtractor.extract(text, type)
                state.copy(
                    type = type,
                    details = state.details + found,
                    reread = if (detectedType == null && found.isEmpty()) RereadStatus.NothingFound else RereadStatus.Done,
                )
            }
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
                        details = state.type.detailFields
                            .mapNotNull { field -> state.details[field]?.trim()?.takeIf { it.isNotEmpty() }?.let { field to it } }
                            .toMap(),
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
        edit {
            it.copy(
                phase = EditPhase.Ready,
                title = ticket.title,
                type = ticket.type,
                details = ticket.details,
                dateText = ticket.date.toString(),
                timeText = ticket.time?.toString().orEmpty(),
            )
        }
    }

    /** Applies [change], then works out again what the boxes say about the date and the time, and whether the changes can be saved. */
    private fun edit(change: (EditUiState) -> EditUiState) {
        _uiState.update { state ->
            val changed = change(state)
            val date = TicketInput.parseDate(changed.dateText)
            val isTimeInvalid = changed.timeText.isNotBlank() && TicketInput.parseTime(changed.timeText) == null
            changed.copy(
                isDateInvalid = changed.dateText.isNotBlank() && date == null,
                isTimeInvalid = isTimeInvalid,
                canSave = changed.phase == EditPhase.Ready && !changed.isSaving &&
                    changed.title.isNotBlank() && date != null && !isTimeInvalid,
            )
        }
    }
}
