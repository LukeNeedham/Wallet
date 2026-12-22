package com.lukeneedham.wallet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.lukeneedham.common.ui.navBackTransition
import com.lukeneedham.common.ui.navForwardTransition
import com.lukeneedham.common.ui.navPredictiveBackTransition
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * Saving the back stack needs every route registered: iOS and the web have no reflection to find them. A new [Route] member is
 * added here too (docs/app-shell.md in LukeNeedham/ci-workflows).
 */
private val backStackConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Route.Upcoming::class, Route.Upcoming.serializer())
            subclass(Route.Previous::class, Route.Previous.serializer())
            subclass(Route.Ticket::class, Route.Ticket.serializer())
            subclass(Route.Edit::class, Route.Edit.serializer())
            subclass(Route.Import::class, Route.Import.serializer())
            subclass(Route.Settings::class, Route.Settings.serializer())
            subclass(Route.Debug::class, Route.Debug.serializer())
            subclass(Route.Logs::class, Route.Logs.serializer())
            subclass(Route.Crashes::class, Route.Crashes.serializer())
            subclass(Route.Network::class, Route.Network.serializer())
        }
    }
}

/**
 * Owns the back stack and the [NavDisplay]. Called only by [Root]. Each address in [sharedUris] opens the page that adds that file,
 * and [onPickFile] opens the system file picker, whose answer comes back through [sharedUris] too.
 */
@Composable
fun AppNavigation(sharedUris: Flow<String>, onPickFile: () -> Unit) {
    val backStack = rememberNavBackStack(backStackConfig, Route.Upcoming)
    LaunchedEffect(backStack) {
        sharedUris.collect { uri -> backStack.add(Route.Import(uri)) }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        // The page transitions of the shared library: a slide, never a fade, and never a copy of our own
        transitionSpec = navForwardTransition(),
        popTransitionSpec = navBackTransition(),
        predictivePopTransitionSpec = navPredictiveBackTransition(),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = { key -> routeEntryProvider(backStack, key, onPickFile) },
    )
}

private fun routeEntryProvider(backStack: NavBackStack<NavKey>, key: NavKey, onPickFile: () -> Unit): NavEntry<NavKey> {
    val route = key as Route
    return NavEntry(route) {
        Router(backStack, route, onPickFile)
    }
}
