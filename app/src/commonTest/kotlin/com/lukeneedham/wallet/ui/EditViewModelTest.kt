package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.PageBox
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketCodeKind
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.fakes.FakePlaceLocator
import com.lukeneedham.wallet.fakes.FakeTicketRepository
import com.lukeneedham.wallet.fakes.FakeTicketCodeScanner
import com.lukeneedham.wallet.fakes.FakeTicketTextExtractor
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
    private val locator = FakePlaceLocator()
    private val foundPasses = listOf(TicketPass("Luke Needham", listOf(TicketCode("abc", TicketCodeKind.Qr, 0, PageBox(0.1f, 0.1f, 0.3f, 0.2f)))))

    private fun viewModel(ticketId: Long, text: String = "") = EditViewModel(ticketId, repository, FakeTicketTextExtractor(text), locator, FakeTicketCodeScanner(foundPasses))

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
        val state = viewModel(7).uiState.value
        assertEquals(EditPhase.Ready, state.phase)
        assertEquals("Hamilton", state.title)
        assertEquals(TicketType.Theatre, state.type)
        assertEquals("2026-12-29", state.dateText)
        assertEquals("19:30", state.timeText)
    }

    @Test
    fun aTicketThatIsNotThereIsNotFound() = runTest {
        assertEquals(EditPhase.NotFound, viewModel(99).uiState.value.phase)
    }

    @Test
    fun saveReplacesEveryFieldAndKeepsTheFile() = runTest {
        val viewModel = viewModel(7)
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
        val viewModel = viewModel(7)
        viewModel.onTypeChange(TicketType.Train)
        viewModel.onDetailChange(TicketDetailField.Platform, " 4 ")
        viewModel.onDetailChange(TicketDetailField.Airline, "Ryanair")
        viewModel.onSave()
        assertEquals(mapOf(TicketDetailField.Platform to "4"), repository.updated.single().details)
    }

    @Test
    fun readingTheTicketAgainSetsTheTypeAndTheDetailsAndKeepsTheRest() = runTest {
        val viewModel = viewModel(7, "FlixBus\nBoarding pass\nPlatform H\n22:00 Amsterdam Coach Station\n09:10 London")
        viewModel.onReread()
        val state = viewModel.uiState.value
        assertEquals(RereadStatus.Done, state.reread)
        assertEquals(TicketType.Bus, state.type)
        assertEquals("FlixBus", state.details[TicketDetailField.Operator])
        assertEquals("Amsterdam Coach Station", state.journey.originName)
        assertEquals("London", state.journey.destinationName)
        assertEquals("09:10", state.journey.arrivalTimeText)
        // From the ticket's 19:30 on 2026-12-29 to 09:10 the next day, the zones not being known
        assertEquals("13h 40m", state.details[TicketDetailField.Duration])
        assertEquals("Hamilton", state.title)
        assertEquals("2026-12-29", state.dateText)
    }

    @Test
    fun readingTheTicketAgainFindsItsCodesAndSavingKeepsThem() = runTest {
        val viewModel = viewModel(7, "Hamilton")
        viewModel.onReread()
        viewModel.onSave()
        assertEquals(foundPasses, repository.updated.single().passes)
    }

    @Test
    fun savingWithoutReadingAgainKeepsTheSavedTickets() = runTest {
        val saved = ticket.copy(passes = foundPasses)
        val repository = FakeTicketRepository(listOf(saved))
        val viewModel = EditViewModel(7, repository, FakeTicketTextExtractor(""), locator, FakeTicketCodeScanner())
        viewModel.onTitleChange("Hamilton 2")
        viewModel.onSave()
        assertEquals(foundPasses, repository.updated.single().passes)
    }

    @Test
    fun readingATicketThatSaysNothingChangesNothing() = runTest {
        val viewModel = viewModel(7, "Hello")
        viewModel.onReread()
        assertEquals(RereadStatus.NothingFound, viewModel.uiState.value.reread)
        assertEquals(TicketType.Theatre, viewModel.uiState.value.type)
    }

    @Test
    fun anInvalidDateCannotBeSaved() = runTest {
        val viewModel = viewModel(7)
        viewModel.onDateChange("26 Dec")
        assertTrue(viewModel.uiState.value.isDateInvalid)
        assertFalse(viewModel.uiState.value.canSave)
        viewModel.onSave()
        assertTrue(repository.updated.isEmpty())
    }
}
