package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.lukeneedham.common.ui.CrashesPage
import com.lukeneedham.common.ui.DebugPage
import com.lukeneedham.common.ui.LogsPage
import com.lukeneedham.common.ui.NetworkPage

/** Calls the page of [route], with the navigation as lambdas. The only place that calls a page. */
@Composable
fun Router(backStack: NavBackStack<NavKey>, route: Route, onPickFile: () -> Unit) {
    // The common actions are defined once here, never repeated in each branch
    fun navigateTo(target: Route) { backStack.add(target) }
    fun onBack() { backStack.removeLastOrNull() }

    when (route) { // exhaustive: no `else`
        Route.Upcoming -> UpcomingPage(
            onOpenTicket = { ticketId -> navigateTo(Route.Ticket(ticketId)) },
            onOpenPrevious = { navigateTo(Route.Previous) },
            onOpenSettings = { navigateTo(Route.Settings) },
            onAddTicket = onPickFile,
        )

        Route.Previous -> PreviousPage(
            onBack = ::onBack,
            onOpenTicket = { ticketId -> navigateTo(Route.Ticket(ticketId)) },
        )

        is Route.Ticket -> TicketPage(
            ticketId = route.ticketId,
            onBack = ::onBack,
            onEdit = { ticketId -> navigateTo(Route.Edit(ticketId)) },
        )

        is Route.Edit -> EditPage(ticketId = route.ticketId, onDone = ::onBack, onBack = ::onBack)

        is Route.Import -> ImportPage(sourceUri = route.sourceUri, onDone = ::onBack)

        Route.Settings -> SettingsPage(onOpenDebug = { navigateTo(Route.Debug) })

        Route.Debug -> DebugPage(
            onBack = ::onBack,
            onOpenLogs = { navigateTo(Route.Logs) },
            onOpenCrashes = { navigateTo(Route.Crashes) },
            onOpenNetwork = { navigateTo(Route.Network) },
        )

        Route.Logs -> LogsPage(onBack = ::onBack)

        Route.Crashes -> CrashesPage(onBack = ::onBack)

        Route.Network -> NetworkPage(onBack = ::onBack)
    }
}
