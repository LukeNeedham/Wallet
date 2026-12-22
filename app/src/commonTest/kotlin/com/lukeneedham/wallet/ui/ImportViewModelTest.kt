package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.fakes.FakePdfPageRenderer
import com.lukeneedham.wallet.fakes.FakeTicketFiles
import com.lukeneedham.wallet.fakes.FakeTicketImporter
import com.lukeneedham.wallet.fakes.FakeTicketRepository
import com.lukeneedham.wallet.fakes.FakeTicketTextExtractor
import com.lukeneedham.wallet.fakes.FakeTodayProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class ImportViewModelTest {

    private val repository = FakeTicketRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(text: String, importer: FakeTicketImporter = FakeTicketImporter()) = ImportViewModel(
        sourceUri = "content://shared/ticket",
        importer = importer,
        textExtractor = FakeTicketTextExtractor(text),
        pdfPageRenderer = FakePdfPageRenderer(),
        repository = repository,
        todayProvider = FakeTodayProvider(LocalDate(2026, 12, 22)),
        files = FakeTicketFiles(),
    )

    @Test
    fun whatIsReadFromTheTicketFillsTheFields() = runTest {
        val state = viewModel("Hamilton\n26 December 2026 19:30").uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals(ImportPhase.Ready, state.phase)
        assertEquals(TicketKind.Pdf, state.kind)
        assertEquals("Hamilton", state.title)
        assertEquals("2026-12-26", state.dateText)
        assertEquals("19:30", state.timeText)
        assertTrue(state.canSave)
    }

    @Test
    fun theNameOfTheFileIsTheTitleWhenTheTextHasNone() = runTest {
        val state = viewModel("26 December 2026").uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals("Original name", state.title)
    }

    @Test
    fun nothingReadMeansTheUserFillsInTheDate() = runTest {
        val viewModel = viewModel("")
        val state = viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals("Original name", state.title)
        assertEquals("", state.dateText)
        assertFalse(state.canSave)

        viewModel.onDateChange("2026-12-30")
        assertTrue(viewModel.uiState.value.canSave)
    }

    @Test
    fun aDateThatIsNotADateCannotBeSaved() = runTest {
        val viewModel = viewModel("Hamilton\n26 December 2026")
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }

        viewModel.onDateChange("26 Dec")
        assertTrue(viewModel.uiState.value.isDateInvalid)
        assertFalse(viewModel.uiState.value.canSave)
    }

    @Test
    fun savingKeepsTheEditedFieldsAndTheFile() = runTest {
        val viewModel = viewModel("Hamilton\n26 December 2026 19:30")
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }

        viewModel.onTitleChange("Hamilton, stalls")
        viewModel.onTimeChange("")
        viewModel.onSave()

        val saved = repository.added.single()
        assertEquals("Hamilton, stalls", saved.title)
        assertEquals("staged", saved.fileName)
        assertEquals(TicketKind.Pdf, saved.kind)
        assertEquals(LocalDate(2026, 12, 26), saved.date)
        assertEquals(null as LocalTime?, saved.time)
    }

    @Test
    fun theTypeIsGuessedFromTheTicket() = runTest {
        val state = viewModel("Hamilton\nVictoria Palace Theatre, Stalls\n26 December 2026 19:30")
            .uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals(TicketType.Theatre, state.type)
        assertTrue(state.isTypeDetected)
    }

    @Test
    fun aTypeThatTheUserPickedIsSavedAndNotReplacedByTheGuess() = runTest {
        val viewModel = viewModel("Hamilton\nVictoria Palace Theatre\n26 December 2026 19:30")
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }

        viewModel.onTypeChange(TicketType.Concert)
        assertEquals(TicketType.Concert, viewModel.uiState.value.type)
        assertFalse(viewModel.uiState.value.isTypeDetected)
        viewModel.onSave()

        assertEquals(TicketType.Concert, repository.added.single().type)
    }

    @Test
    fun theDetailsOfTheTypeAreReadFromTheTicketAndSaved() = runTest {
        val viewModel = viewModel("LNER\nTrain to Edinburgh\nPlatform 4\nJourney time 4h 30m\n26 December 2026 09:00")
        val state = viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals(TicketType.Train, state.type)
        assertEquals("4", state.details[TicketDetailField.Platform])
        viewModel.onSave()
        val details = repository.added.single().details
        assertEquals("LNER", details[TicketDetailField.Operator])
        assertEquals("4h 30m", details[TicketDetailField.Duration])
    }

    @Test
    fun changingTheTypeFillsTheEmptyBoxesOfTheNewTypeAndKeepsWhatWasTyped() = runTest {
        val viewModel = viewModel("LNER Platform 4 Duration 2h\n26 December 2026")
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        viewModel.onDetailChange(TicketDetailField.Duration, "3h")
        viewModel.onTypeChange(TicketType.Bus)
        assertEquals("3h", viewModel.uiState.value.details[TicketDetailField.Duration])
    }

    @Test
    fun aTicketWithNoGuessIsOfTheTypeOther() = runTest {
        val state = viewModel("Museum entry\n26 December 2026").uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals(TicketType.Other, state.type)
        assertFalse(state.isTypeDetected)
    }

    @Test
    fun aFileThatCannotBeImportedFails() = runTest {
        val state = viewModel("", FakeTicketImporter(failure = IllegalArgumentException("Not a ticket"))).uiState.value
        assertEquals(ImportPhase.Failed, state.phase)
    }
}
