package com.bilatchuk.auctionhouse.domain.onboarding

class IsOnboardingCompletedUseCase(
    private val repository: OnboardingRepository,
) {
    operator fun invoke(): Boolean = repository.isOnboardingCompleted()
}
