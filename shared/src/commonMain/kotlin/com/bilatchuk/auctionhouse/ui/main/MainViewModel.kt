package com.bilatchuk.auctionhouse.ui.main

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import com.bilatchuk.auctionhouse.domain.onboarding.IsOnboardingCompletedUseCase
import com.bilatchuk.auctionhouse.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Stable
class MainViewModel(
    isOnboardingCompleted: IsOnboardingCompletedUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        MainState(startRoute = if (isOnboardingCompleted()) Route.Auth else Route.Onboarding),
    )
    val state: StateFlow<MainState> = _state.asStateFlow()
}
