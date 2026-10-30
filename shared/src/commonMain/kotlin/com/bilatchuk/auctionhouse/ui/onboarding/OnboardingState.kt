package com.bilatchuk.auctionhouse.ui.onboarding

import androidx.compose.runtime.Immutable

@Immutable
data class OnboardingState(
    val page: Int = 0,
    val pageCount: Int = 4,
) {
    val isLastPage: Boolean get() = page == pageCount - 1
}
