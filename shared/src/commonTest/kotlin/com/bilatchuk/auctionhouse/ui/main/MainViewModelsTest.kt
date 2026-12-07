package com.bilatchuk.auctionhouse.ui.main

import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.auth.GetCurrentUserUseCase
import com.bilatchuk.auctionhouse.domain.auth.IsLoggedInUseCase
import com.bilatchuk.auctionhouse.domain.auth.LogoutUseCase
import com.bilatchuk.auctionhouse.domain.auth.ObserveSessionExpiredUseCase
import com.bilatchuk.auctionhouse.domain.onboarding.IsOnboardingCompletedUseCase
import com.bilatchuk.auctionhouse.navigation.Route
import com.bilatchuk.auctionhouse.testing.FakeAuthRepository
import com.bilatchuk.auctionhouse.testing.FakeOnboardingRepository
import com.bilatchuk.auctionhouse.testing.runViewModelTest
import com.bilatchuk.auctionhouse.testing.testUser
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MainViewModelTest {

    private fun viewModel(onboarded: Boolean, auth: FakeAuthRepository) = MainViewModel(
        IsOnboardingCompletedUseCase(FakeOnboardingRepository(onboarded)),
        IsLoggedInUseCase(auth),
        ObserveSessionExpiredUseCase(auth),
    )

    @Test
    fun startRouteDependsOnOnboardingAndSession() = runViewModelTest {
        assertEquals(Route.Onboarding, viewModel(onboarded = false, FakeAuthRepository(loggedIn = true)).state.value.startRoute)
        assertEquals(Route.Auth, viewModel(onboarded = true, FakeAuthRepository(loggedIn = false)).state.value.startRoute)
        assertEquals(Route.Main, viewModel(onboarded = true, FakeAuthRepository(loggedIn = true)).state.value.startRoute)
    }

    @Test
    fun expiredSessionSendsUserToAuth() = runViewModelTest {
        val auth = FakeAuthRepository(loggedIn = true)
        val vm = viewModel(onboarded = true, auth)

        auth.expired.emit(Unit)

        assertEquals(MainEvent.NavigateToAuth, vm.events.first())
    }
}

class AccountViewModelTest {

    private val auth = FakeAuthRepository()

    private fun viewModel() = AccountViewModel(IsLoggedInUseCase(auth), GetCurrentUserUseCase(auth), LogoutUseCase(auth))

    @Test
    fun guestDoesNotLoadUser() = runViewModelTest {
        val vm = viewModel()

        assertTrue(vm.state.value.isGuest)
        assertNull(vm.state.value.user)
        assertEquals(emptyList(), auth.calls)
    }

    @Test
    fun signedInUserIsLoaded() = runViewModelTest {
        auth.loggedIn = true

        val vm = viewModel()

        assertFalse(vm.state.value.isGuest)
        assertEquals(testUser, vm.state.value.user)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun failedUserLoadStopsLoading() = runViewModelTest {
        auth.loggedIn = true
        auth.currentUserResult = AuthResult.Failure(AuthError.Network)

        val vm = viewModel()

        assertNull(vm.state.value.user)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun signOutLogsOutAndNavigates() = runViewModelTest {
        auth.loggedIn = true
        val vm = viewModel()

        vm.onAction(AccountAction.OnSignOut)

        assertEquals(AccountEvent.NavigateToAuth, vm.events.first())
        assertTrue(vm.state.value.isGuest)
        assertEquals(listOf("currentUser", "logout"), auth.calls)
    }

    @Test
    fun signInNavigatesWithoutRequests() = runViewModelTest {
        val vm = viewModel()

        vm.onAction(AccountAction.OnSignIn)

        assertEquals(AccountEvent.NavigateToAuth, vm.events.first())
        assertEquals(emptyList(), auth.calls)
    }
}
