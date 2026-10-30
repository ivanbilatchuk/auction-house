package com.bilatchuk.auctionhouse.domain.onboarding

class CompleteOnboardingUseCase(
    private val repository: OnboardingRepository,
) {
    operator fun invoke() = repository.setOnboardingCompleted()
}
