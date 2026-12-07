package com.bilatchuk.auctionhouse.ui.auth

import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.auth.LoginUseCase
import com.bilatchuk.auctionhouse.domain.auth.RegisterUseCase
import com.bilatchuk.auctionhouse.domain.auth.RequestPasswordResetUseCase
import com.bilatchuk.auctionhouse.domain.auth.ResendVerificationUseCase
import com.bilatchuk.auctionhouse.testing.FakeAuthRepository
import com.bilatchuk.auctionhouse.testing.runViewModelTest
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AuthViewModelTest {

    private val repository = FakeAuthRepository()

    private fun viewModel() = AuthViewModel(
        LoginUseCase(repository),
        RegisterUseCase(repository),
        RequestPasswordResetUseCase(repository),
        ResendVerificationUseCase(repository),
    )

    private fun AuthViewModel.type(vararg actions: AuthAction) = actions.forEach(::onAction)

    @Test
    fun invalidLoginFormShowsErrorsWithoutRequest() = runViewModelTest {
        val vm = viewModel()

        vm.type(AuthAction.OnEmailChanged("not-an-email"), AuthAction.OnPasswordChanged("short"), AuthAction.OnSubmit)

        assertTrue(vm.state.value.isEmailError)
        assertTrue(vm.state.value.isPasswordError)
        assertEquals(emptyList(), repository.calls)
    }

    @Test
    fun editingFieldClearsItsError() = runViewModelTest {
        val vm = viewModel()
        vm.type(AuthAction.OnSubmit)
        assertTrue(vm.state.value.isEmailError)

        vm.type(AuthAction.OnEmailChanged("ivan@"))

        assertFalse(vm.state.value.isEmailError)
        assertTrue(vm.state.value.isPasswordError)
    }

    @Test
    fun successfulLoginNavigatesAndClearsPassword() = runViewModelTest {
        val vm = viewModel()

        vm.type(AuthAction.OnEmailChanged(" ivan@example.com "), AuthAction.OnPasswordChanged("password123"), AuthAction.OnSubmit)

        assertEquals(AuthEvent.NavigateToMain, vm.events.first())
        assertEquals(listOf("login:ivan@example.com"), repository.calls, "email is trimmed by the use case")
        assertEquals("", vm.state.value.password)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun failedLoginEmitsErrorAndKeepsPassword() = runViewModelTest {
        repository.loginResult = AuthResult.Failure(AuthError.InvalidCredentials)
        val vm = viewModel()

        vm.type(AuthAction.OnEmailChanged("ivan@example.com"), AuthAction.OnPasswordChanged("password123"), AuthAction.OnSubmit)

        assertEquals(AuthEvent.ShowError(AuthError.InvalidCredentials), vm.events.first())
        assertEquals("password123", vm.state.value.password)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun registerValidatesEveryField() = runViewModelTest {
        val vm = viewModel()

        vm.type(
            AuthAction.OnModeSelected(AuthMode.Register),
            AuthAction.OnUserNameChanged("x"),
            AuthAction.OnEmailChanged("ivan@example.com"),
            AuthAction.OnPasswordChanged("weakpassword"),
            AuthAction.OnConfirmPasswordChanged("other"),
            AuthAction.OnSubmit,
        )

        with(vm.state.value) {
            assertTrue(isUserNameError)
            assertFalse(isEmailError)
            assertTrue(isPasswordError)
            assertTrue(isConfirmPasswordError)
            assertTrue(isTermsError)
        }
        assertEquals(emptyList(), repository.calls)
    }

    @Test
    fun successfulRegisterAsksToVerifyEmail() = runViewModelTest {
        val vm = viewModel()

        vm.type(
            AuthAction.OnModeSelected(AuthMode.Register),
            AuthAction.OnUserNameChanged("ivan"),
            AuthAction.OnEmailChanged("ivan@example.com"),
            AuthAction.OnPasswordChanged("Str0ng!pass"),
            AuthAction.OnConfirmPasswordChanged("Str0ng!pass"),
            AuthAction.OnTermsChanged(true),
            AuthAction.OnSubmit,
        )

        assertEquals(AuthMode.Verify, vm.state.value.mode)
        assertEquals("", vm.state.value.password)
        assertEquals("", vm.state.value.confirmPassword)
        assertEquals(listOf("register:ivan:ivan@example.com"), repository.calls)
    }

    @Test
    fun weakPasswordFromServerMarksPasswordField() = runViewModelTest {
        repository.registerResult = AuthResult.Failure(AuthError.WeakPassword)
        val vm = viewModel()

        vm.type(
            AuthAction.OnModeSelected(AuthMode.Register),
            AuthAction.OnUserNameChanged("ivan"),
            AuthAction.OnEmailChanged("ivan@example.com"),
            AuthAction.OnPasswordChanged("Str0ng!pass"),
            AuthAction.OnConfirmPasswordChanged("Str0ng!pass"),
            AuthAction.OnTermsChanged(true),
            AuthAction.OnSubmit,
        )

        assertEquals(AuthEvent.ShowError(AuthError.WeakPassword), vm.events.first())
        assertTrue(vm.state.value.isPasswordError)
        assertEquals(AuthMode.Register, vm.state.value.mode)
    }

    @Test
    fun forgotPasswordSendsLinkAndShowsSentScreen() = runViewModelTest {
        val vm = viewModel()

        vm.type(AuthAction.OnModeSelected(AuthMode.Forgot), AuthAction.OnEmailChanged("ivan@example.com"), AuthAction.OnSubmit)

        assertEquals(AuthMode.Sent, vm.state.value.mode)
        assertEquals(listOf("reset:ivan@example.com"), repository.calls)
    }

    @Test
    fun switchingModeClearsErrors() = runViewModelTest {
        val vm = viewModel()
        vm.type(AuthAction.OnSubmit)

        vm.type(AuthAction.OnModeSelected(AuthMode.Register))

        assertFalse(vm.state.value.isEmailError)
        assertFalse(vm.state.value.isPasswordError)
    }

    @Test
    fun resendVerificationShowsConfirmation() = runViewModelTest {
        val vm = viewModel()

        vm.type(AuthAction.OnEmailChanged("ivan@example.com"), AuthAction.OnResendVerification)

        assertEquals(AuthEvent.ShowVerificationResent, vm.events.first())
        assertEquals(listOf("resend:ivan@example.com"), repository.calls)
    }

    @Test
    fun guestGoesStraightToMain() = runViewModelTest {
        val vm = viewModel()

        vm.type(AuthAction.OnTogglePasswordVisibility, AuthAction.OnContinueAsGuest)

        assertTrue(vm.state.value.isPasswordVisible)
        assertEquals(AuthEvent.NavigateToMain, vm.events.first())
    }
}
