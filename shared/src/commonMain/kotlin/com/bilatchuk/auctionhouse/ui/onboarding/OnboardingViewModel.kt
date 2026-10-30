package com.bilatchuk.auctionhouse.ui.onboarding

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import com.bilatchuk.auctionhouse.domain.onboarding.CompleteOnboardingUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

@Stable
class OnboardingViewModel(
    private val completeOnboarding: CompleteOnboardingUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val _events = Channel<OnboardingEvent>(capacity = Channel.BUFFERED)
    val events: Flow<OnboardingEvent> = _events.receiveAsFlow()

    fun onAction(action: OnboardingAction) {
        when (action) {
            is OnboardingAction.OnPageChanged -> _state.update { it.copy(page = action.page) }
            OnboardingAction.OnNext -> next()
            OnboardingAction.OnSkip -> finish()
        }
    }

    private fun next() {
        if (_state.value.isLastPage) finish() else _state.update { it.copy(page = it.page + 1) }
    }

    private fun finish() {
        completeOnboarding()
        _events.trySend(OnboardingEvent.NavigateToAuth)
    }
}
