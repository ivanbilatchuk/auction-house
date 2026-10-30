package com.bilatchuk.auctionhouse.domain.onboarding

interface OnboardingRepository {
    fun isOnboardingCompleted(): Boolean
    fun setOnboardingCompleted()
}
