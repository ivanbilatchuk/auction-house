package com.bilatchuk.auctionhouse.ui.main

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bilatchuk.auctionhouse.domain.auth.IsLoggedInUseCase
import com.bilatchuk.auctionhouse.domain.auth.ObserveSessionExpiredUseCase
import com.bilatchuk.auctionhouse.domain.onboarding.IsOnboardingCompletedUseCase
import com.bilatchuk.auctionhouse.navigation.Route
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@Stable
class MainViewModel(
    isOnboardingCompleted: IsOnboardingCompletedUseCase,
    isLoggedIn: IsLoggedInUseCase,
    observeSessionExpired: ObserveSessionExpiredUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        MainState(
            startRoute = when {
                !isOnboardingCompleted() -> Route.Onboarding
                isLoggedIn() -> Route.Main
                else -> Route.Auth
            },
        ),
    )
    val state: StateFlow<MainState> = _state.asStateFlow()

    private val _events = Channel<MainEvent>(capacity = Channel.BUFFERED)
    val events: Flow<MainEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeSessionExpired().collect { _events.send(MainEvent.NavigateToAuth) }
        }
    }
}

sealed class MainEvent {
    data object NavigateToAuth : MainEvent()
}
