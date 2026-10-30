package com.bilatchuk.auctionhouse.data

import com.bilatchuk.auctionhouse.domain.onboarding.OnboardingRepository

class AppOnboardingRepository(
    private val settings: AppSettings,
) : OnboardingRepository {
    override fun isOnboardingCompleted(): Boolean = settings.onboardingCompleted

    override fun setOnboardingCompleted() {
        settings.onboardingCompleted = true
    }
}
