package com.bilatchuk.auctionhouse.ui.onboarding

import com.bilatchuk.auctionhouse.domain.onboarding.CompleteOnboardingUseCase
import com.bilatchuk.auctionhouse.testing.FakeOnboardingRepository
import com.bilatchuk.auctionhouse.testing.runViewModelTest
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingViewModelTest {

    private val repository = FakeOnboardingRepository()
    private val vm = OnboardingViewModel(CompleteOnboardingUseCase(repository))

    @Test
    fun nextMovesThroughPages() = runViewModelTest {
        vm.onAction(OnboardingAction.OnNext)
        vm.onAction(OnboardingAction.OnNext)

        assertEquals(2, vm.state.value.page)
        assertFalse(repository.completed)
    }

    @Test
    fun swipeSetsPage() = runViewModelTest {
        vm.onAction(OnboardingAction.OnPageChanged(3))

        assertTrue(vm.state.value.isLastPage)
    }

    @Test
    fun nextOnLastPageCompletesOnboarding() = runViewModelTest {
        vm.onAction(OnboardingAction.OnPageChanged(vm.state.value.pageCount - 1))

        vm.onAction(OnboardingAction.OnNext)

        assertTrue(repository.completed)
        assertEquals(OnboardingEvent.NavigateToAuth, vm.events.first())
    }

    @Test
    fun skipCompletesFromAnyPage() = runViewModelTest {
        vm.onAction(OnboardingAction.OnSkip)

        assertTrue(repository.completed)
        assertEquals(0, vm.state.value.page)
        assertEquals(OnboardingEvent.NavigateToAuth, vm.events.first())
    }
}
