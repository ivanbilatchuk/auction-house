package com.bilatchuk.auctionhouse

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.data.AppSettings
import com.bilatchuk.auctionhouse.navigation.Route
import com.bilatchuk.auctionhouse.navigation.RouteSavedStateConfiguration
import com.bilatchuk.auctionhouse.ui.auth.AuthScreen
import com.bilatchuk.auctionhouse.ui.components.ObserveEvents
import com.bilatchuk.auctionhouse.ui.main.MainEvent
import com.bilatchuk.auctionhouse.ui.main.MainScreen
import com.bilatchuk.auctionhouse.ui.main.MainViewModel
import com.bilatchuk.auctionhouse.ui.onboarding.OnboardingScreen
import com.bilatchuk.auctionhouse.ui.theme.AuctionTheme
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val log = Logger.withTag("AuctionHouse")

@Composable
fun App(viewModel: MainViewModel = koinViewModel()) {
    val settings = koinInject<AppSettings>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var language by remember {
        val saved = settings.language
        saved?.let { applyAppLanguage(it) }
        mutableStateOf(saved)
    }
    val backStack = rememberNavBackStack(RouteSavedStateConfiguration, state.startRoute)

    LaunchedEffect(Unit) { log.d { "App started, start=${state.startRoute}, language=$language" } }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            MainEvent.NavigateToAuth -> backStack.replaceWith(Route.Auth)
        }
    }

    key(language) {
        AuctionTheme {
            NavDisplay(
                backStack = backStack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<Route.Onboarding> {
                        OnboardingScreen(onNavigateToAuth = { backStack.replaceWith(Route.Auth) })
                    }
                    entry<Route.Auth> {
                        AuthScreen(onNavigateToMain = { backStack.replaceWith(Route.Main) })
                    }
                    entry<Route.Main> {
                        MainScreen(
                            currentLanguage = language,
                            onLanguageSelected = { tag ->
                                settings.language = tag
                                applyAppLanguage(tag)
                                language = tag
                            },
                            onNavigateToAuth = { backStack.replaceWith(Route.Auth) },
                        )
                    }
                },
            )
        }
    }
}

private fun NavBackStack<NavKey>.replaceWith(route: Route) {
    log.d { "Navigate to $route" }
    add(route)
    removeAll { it != route }
}
