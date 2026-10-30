package com.bilatchuk.auctionhouse.ui.onboarding

sealed class OnboardingAction {
    data class OnPageChanged(val page: Int) : OnboardingAction()
    data object OnNext : OnboardingAction()
    data object OnSkip : OnboardingAction()
}
