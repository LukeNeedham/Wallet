package com.lukeneedham.wallet.ui

import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.wallet.data.CalendarEventLauncher
import com.lukeneedham.wallet.data.TicketCodeImages
import com.lukeneedham.wallet.domain.CalendarEvent
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.fakes.FakePdfPageRenderer
import com.lukeneedham.wallet.fakes.FakeTicketFiles
import com.lukeneedham.wallet.fakes.FakeTicketRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModelTest {

    private val ticket = Ticket(7, "Bus", "file", TicketKind.Pdf, TicketType.Bus, LocalDate(2026, 12, 22), LocalTime(22, 0))
    private val other = Ticket(8, "Hamilton", "other", TicketKind.Pdf, TicketType.Theatre, LocalDate(2026, 12, 29), LocalTime(19, 30))
    private val repository = FakeTicketRepository(listOf(ticket, other))
    private val files = FakeTicketFiles()

    private fun viewModel() = TicketViewModel(
        ticketId = 7,
        repository = repository,
        files = files,
        pdfPageRenderer = FakePdfPageRenderer(),
        codeImages = object : TicketCodeImages {
            override suspend fun render(fileName: String, kind: TicketKind, code: TicketCode): ImageBitmap = error("No codes in the tests")
        },
        calendar = object : CalendarEventLauncher {
            override fun add(event: CalendarEvent): Boolean = true
        },
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun deletingATicketRemovesItAndItsFileButNotTheOthers() = runTest {
        val viewModel = viewModel()
        viewModel.delete()
        assertEquals(listOf(other), repository.observeAll().first())
        assertEquals(listOf("file"), files.deleted)
        assertTrue(viewModel.deleted.firstOrNull() != null)
    }
}
