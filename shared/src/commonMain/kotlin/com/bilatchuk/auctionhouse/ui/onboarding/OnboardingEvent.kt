package com.bilatchuk.auctionhouse.ui.onboarding

sealed class OnboardingEvent {
    data object NavigateToAuth : OnboardingEvent()
}
