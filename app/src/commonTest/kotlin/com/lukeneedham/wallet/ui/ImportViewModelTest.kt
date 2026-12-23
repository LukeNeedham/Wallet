package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.PageBox
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketCodeKind
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketPass
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.fakes.FakePdfPageRenderer
import com.lukeneedham.wallet.fakes.FakePlaceLocator
import com.lukeneedham.wallet.fakes.FakeTicketFiles
import com.lukeneedham.wallet.fakes.FakeTicketCodeScanner
import com.lukeneedham.wallet.fakes.FakeTicketImporter
import com.lukeneedham.wallet.fakes.FakeTicketRepository
import com.lukeneedham.wallet.fakes.FakeTicketTextExtractor
import com.lukeneedham.wallet.fakes.FakeTodayProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
    private val locator = FakePlaceLocator()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        text: String,
        importer: FakeTicketImporter = FakeTicketImporter(),
        locator: FakePlaceLocator = this.locator,
        scanner: FakeTicketCodeScanner = FakeTicketCodeScanner(),
    ) = ImportViewModel(
        sourceUri = "content://shared/ticket",
        importer = importer,
        textExtractor = FakeTicketTextExtractor(text),
        pdfPageRenderer = FakePdfPageRenderer(),
        repository = repository,
        todayProvider = FakeTodayProvider(LocalDate(2026, 12, 22)),
        files = FakeTicketFiles(),
        placeLocator = locator,
        codeScanner = scanner,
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
    fun thePlacesOfAJourneyAreReadAndTheirTimeZonesGiveTheRealLength() = runTest {
        val locator = FakePlaceLocator(
            mapOf("Amsterdam Central Station" to "Europe/Amsterdam", "London Victoria Coach Station" to "Europe/London"),
        )
        val viewModel = viewModel(
            "FlixBus\nBoarding pass\n26 December 2026\n22:00 Amsterdam Central Station\n09:10 London Victoria Coach Station",
            locator = locator,
        )
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(TicketType.Bus, state.type)
        assertEquals("Amsterdam Central Station", state.journey.originName)
        assertEquals("Europe/Amsterdam", state.journey.originZone)
        assertEquals("Europe/London", state.journey.destinationZone)
        assertEquals("09:10", state.journey.arrivalTimeText)
        assertEquals("2026-12-27", state.journey.arrivalDateText)
        assertEquals("12h 10m", state.details[TicketDetailField.Duration])

        viewModel.onSave()
        val saved = repository.added.single()
        assertEquals("London Victoria Coach Station", saved.journey.destination.name)
        assertEquals("Europe/London", saved.journey.destination.timeZone)
        assertEquals(LocalDate(2026, 12, 27), saved.journey.arrivalDate)
    }

    @Test
    fun aPlaceThatTheUserTypesIsLookedForOnceTheyStop() = runTest {
        val locator = FakePlaceLocator(mapOf("Leeds" to "Europe/London"))
        val viewModel = viewModel("Train\nPlatform 4\n26 December 2026", locator = locator)
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }

        viewModel.onOriginChange("Lee")
        viewModel.onOriginChange("Leeds")
        advanceUntilIdle()

        assertEquals(listOf("Leeds"), locator.queries)
        assertEquals("Europe/London", viewModel.uiState.value.journey.originZone)
    }

    @Test
    fun theLengthOfAJourneyIsAlwaysWorkedOutFromTheTwoTimes() = runTest {
        val viewModel = viewModel("Train\nPlatform 4\n26 December 2026\n08:00 Leeds\n10:00 York")
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        advanceUntilIdle()
        assertEquals("2h", viewModel.uiState.value.details[TicketDetailField.Duration])

        viewModel.onArrivalTimeChange("10:30")
        assertEquals("2h 30m", viewModel.uiState.value.details[TicketDetailField.Duration])
    }

    @Test
    fun aTimeZoneThatTheUserPicksReplacesTheOneThatWasFound() = runTest {
        val locator = FakePlaceLocator(mapOf("Leeds" to "Europe/London"))
        val viewModel = viewModel("Train\nPlatform 4\n26 December 2026\n08:00 Leeds", locator = locator)
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        advanceUntilIdle()

        viewModel.onZoneChange(JourneyEnd.Origin, "Europe/Paris")
        advanceUntilIdle()

        assertEquals("Europe/Paris", viewModel.uiState.value.journey.originZone)
    }

    @Test
    fun aTicketThatIsNotAJourneyFindsItsTimeZoneFromItsVenueAndSavesIt() = runTest {
        val locator = FakePlaceLocator(mapOf("Slatey Rd, Prenton" to "Europe/London"))
        val viewModel = viewModel("Gallery\n26 December 2026 14:00", locator = locator)
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        viewModel.onTypeChange(TicketType.Museum)
        viewModel.onDetailChange(TicketDetailField.Address, "Slatey Rd, Prenton")
        advanceUntilIdle()
        assertEquals("Europe/London", viewModel.uiState.value.journey.originZone)

        // The user can still change it, and it is what is saved
        viewModel.onZoneChange(JourneyEnd.Origin, "Europe/Paris")
        viewModel.onSave()
        advanceUntilIdle()
        assertEquals("Europe/Paris", repository.added.single().journey.origin.timeZone)
    }

    @Test
    fun anArrivalThatIsNotATimeCannotBeSaved() = runTest {
        val viewModel = viewModel("Train\nPlatform 4\n26 December 2026")
        viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        viewModel.onArrivalTimeChange("late")
        assertTrue(viewModel.uiState.value.journey.isArrivalTimeInvalid)
        assertFalse(viewModel.uiState.value.canSave)
    }

    @Test
    fun aTicketWithNoGuessIsOfTheTypeOther() = runTest {
        val state = viewModel("Mystery entry\n26 December 2026").uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals(TicketType.Other, state.type)
        assertFalse(state.isTypeDetected)
    }

    @Test
    fun aMuseumTicketIsOfTheTypeMuseumAndItsTitleIsTheNameAboveTheDate() = runTest {
        val state = viewModel("Join our membership scheme\nWilliamson Art Gallery\nYou Gotta Get A Gimmick:\nThe Paul O'Grady Story\nTuesday 29 December 2026 2:00 PM\nFlexible Timed Entry - 2:00 PM")
            .uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals(TicketType.Museum, state.type)
        assertEquals("You Gotta Get A Gimmick: The Paul O'Grady Story", state.title)
        assertEquals("2026-12-29", state.dateText)
        assertEquals("14:00", state.timeText)
    }

    private val code = TicketCode("abc", TicketCodeKind.Qr, 0, PageBox(0.1f, 0.1f, 0.3f, 0.2f))
    private val passes = listOf(TicketPass("Luke Needham", listOf(code)), TicketPass("Sam Needham", listOf(code.copy(content = "def", pageIndex = 1))))

    @Test
    fun theTicketsAndCodesThatWereFoundAreSaved() = runTest {
        val viewModel = viewModel("Hamilton\n26 December 2026", scanner = FakeTicketCodeScanner(passes))
        val state = viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        assertEquals(passes, state.passes)
        assertTrue(state.canSave)
        viewModel.onSave()
        advanceUntilIdle()
        assertEquals(passes, repository.added.single().passes)
    }

    @Test
    fun aFileWhoseCodesCannotBeReadCanStillBeSaved() = runTest {
        val viewModel = viewModel("Hamilton\n26 December 2026", scanner = FakeTicketCodeScanner(failure = IllegalStateException("No scanner")))
        val state = viewModel.uiState.first { it.extraction != ExtractionStatus.Reading }
        assertTrue(state.passes.isEmpty())
        assertTrue(state.canSave)
    }

    @Test
    fun aFileThatCannotBeImportedFails() = runTest {
        val state = viewModel("", FakeTicketImporter(failure = IllegalArgumentException("Not a ticket"))).uiState.value
        assertEquals(ImportPhase.Failed, state.phase)
    }
}
