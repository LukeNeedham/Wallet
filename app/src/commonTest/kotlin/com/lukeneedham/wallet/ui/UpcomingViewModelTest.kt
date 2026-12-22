package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.fakes.FakeTicketRepository
import com.lukeneedham.wallet.fakes.FakeTodayProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class UpcomingViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun ticket(id: Long, date: LocalDate) = Ticket(id, "Ticket $id", "file$id", TicketKind.Image, TicketType.Other, date, null)

    private val repository = FakeTicketRepository(
        listOf(
            ticket(1, LocalDate(2026, 12, 25)),
            ticket(2, LocalDate(2026, 12, 21)),
            ticket(3, LocalDate(2026, 12, 22)),
        ),
    )

    @Test
    fun upcomingShowsTodayAndLaterSoonestFirst() = runTest {
        val viewModel = UpcomingViewModel(repository, FakeTodayProvider(LocalDate(2026, 12, 22)))
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(listOf(3L, 1L), state.tickets.map { it.id })
    }

    @Test
    fun previousShowsTheDaysBeforeTodayMostRecentFirst() = runTest {
        val viewModel = PreviousViewModel(repository, FakeTodayProvider(LocalDate(2026, 12, 25)))
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(listOf(3L, 2L), state.tickets.map { it.id })
    }
}
