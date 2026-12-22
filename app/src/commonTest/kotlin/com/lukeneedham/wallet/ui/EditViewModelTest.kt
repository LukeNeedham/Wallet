package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.fakes.FakeTicketRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EditViewModelTest {

    private val ticket = Ticket(7, "Hamilton", "file", TicketKind.Pdf, TicketType.Theatre, LocalDate(2026, 12, 29), LocalTime(19, 30))
    private val repository = FakeTicketRepository(listOf(ticket))

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun theFieldsStartAsTheSavedTicket() = runTest {
        val state = EditViewModel(7, repository).uiState.value
        assertEquals(EditPhase.Ready, state.phase)
        assertEquals("Hamilton", state.title)
        assertEquals(TicketType.Theatre, state.type)
        assertEquals("2026-12-29", state.dateText)
        assertEquals("19:30", state.timeText)
    }

    @Test
    fun aTicketThatIsNotThereIsNotFound() = runTest {
        assertEquals(EditPhase.NotFound, EditViewModel(99, repository).uiState.value.phase)
    }

    @Test
    fun saveReplacesEveryFieldAndKeepsTheFile() = runTest {
        val viewModel = EditViewModel(7, repository)
        viewModel.onTitleChange("Train to Leeds")
        viewModel.onTypeChange(TicketType.Train)
        viewModel.onDateChange("2027-02-01")
        viewModel.onTimeChange("")
        viewModel.onSave()
        assertEquals(
            Ticket(7, "Train to Leeds", "file", TicketKind.Pdf, TicketType.Train, LocalDate(2027, 2, 1), null),
            repository.updated.single(),
        )
    }

    @Test
    fun theDetailsOfTheTypeAreSavedAndTheOthersAreNot() = runTest {
        val viewModel = EditViewModel(7, repository)
        viewModel.onTypeChange(TicketType.Train)
        viewModel.onDetailChange(TicketDetailField.Platform, " 4 ")
        viewModel.onDetailChange(TicketDetailField.Stop, "High Street")
        viewModel.onSave()
        assertEquals(mapOf(TicketDetailField.Platform to "4"), repository.updated.single().details)
    }

    @Test
    fun anInvalidDateCannotBeSaved() = runTest {
        val viewModel = EditViewModel(7, repository)
        viewModel.onDateChange("26 Dec")
        assertTrue(viewModel.uiState.value.isDateInvalid)
        assertFalse(viewModel.uiState.value.canSave)
        viewModel.onSave()
        assertTrue(repository.updated.isEmpty())
    }
}
