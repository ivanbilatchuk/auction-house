package com.bilatchuk.auctionhouse.ui.auth

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.auth.AuthValidator
import com.bilatchuk.auctionhouse.domain.auth.LoginUseCase
import com.bilatchuk.auctionhouse.domain.auth.RegisterUseCase
import com.bilatchuk.auctionhouse.domain.auth.RequestPasswordResetUseCase
import com.bilatchuk.auctionhouse.domain.auth.ResendVerificationUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Stable
class AuthViewModel(
    private val login: LoginUseCase,
    private val register: RegisterUseCase,
    private val requestPasswordReset: RequestPasswordResetUseCase,
    private val resendVerification: ResendVerificationUseCase,
) : ViewModel() {
    private val log = Logger.withTag("AuthViewModel")

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(capacity = Channel.BUFFERED)
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    fun onAction(action: AuthAction) {
        when (action) {
            is AuthAction.OnModeSelected -> selectMode(action.mode)
            is AuthAction.OnUserNameChanged -> _state.update { it.copy(userName = action.value, isUserNameError = false) }
            is AuthAction.OnEmailChanged -> _state.update { it.copy(email = action.value, isEmailError = false) }
            is AuthAction.OnPasswordChanged -> _state.update { it.copy(password = action.value, isPasswordError = false) }
            is AuthAction.OnConfirmPasswordChanged -> _state.update {
                it.copy(confirmPassword = action.value, isConfirmPasswordError = false)
            }
            is AuthAction.OnTermsChanged -> _state.update { it.copy(termsAccepted = action.accepted, isTermsError = false) }
            AuthAction.OnTogglePasswordVisibility -> _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            AuthAction.OnSubmit -> submit()
            AuthAction.OnResendVerification -> resend()
            AuthAction.OnContinueAsGuest -> _events.trySend(AuthEvent.NavigateToMain)
        }
    }

    private fun selectMode(mode: AuthMode) {
        _state.update {
            it.copy(
                mode = mode,
                isUserNameError = false,
                isEmailError = false,
                isPasswordError = false,
                isConfirmPasswordError = false,
                isTermsError = false,
            )
        }
    }

    private fun submit() {
        if (_state.value.isLoading) return
        when (_state.value.mode) {
            AuthMode.Login -> signIn()
            AuthMode.Register -> signUp()
            AuthMode.Forgot -> sendResetLink()
            AuthMode.Sent, AuthMode.Verify -> Unit
        }
    }

    private fun signIn() {
        val state = _state.value
        val isEmailError = !AuthValidator.isEmailValid(state.email)
        val isPasswordError = !AuthValidator.isPasswordValid(state.password)
        _state.update { it.copy(isEmailError = isEmailError, isPasswordError = isPasswordError) }
        if (isEmailError || isPasswordError) return

        launchRequest({ login(state.email, state.password) }) { user ->
            log.i { "Signed in as ${user.userName}" }
            _state.update { it.copy(password = "") }
            _events.send(AuthEvent.NavigateToMain)
        }
    }

    private fun signUp() {
        val state = _state.value
        val isUserNameError = !AuthValidator.isUserNameValid(state.userName)
        val isEmailError = !AuthValidator.isEmailValid(state.email)
        val isPasswordError = !AuthValidator.isPasswordStrong(state.password)
        val isConfirmPasswordError = state.confirmPassword != state.password
        val isTermsError = !state.termsAccepted
        _state.update {
            it.copy(
                isUserNameError = isUserNameError,
                isEmailError = isEmailError,
                isPasswordError = isPasswordError,
                isConfirmPasswordError = isConfirmPasswordError,
                isTermsError = isTermsError,
            )
        }
        if (isUserNameError || isEmailError || isPasswordError || isConfirmPasswordError || isTermsError) return

        launchRequest({ register(state.userName, state.email, state.password) }) {
            _state.update { it.copy(password = "", confirmPassword = "") }
            selectMode(AuthMode.Verify)
        }
    }

    private fun sendResetLink() {
        val email = _state.value.email
        if (!AuthValidator.isEmailValid(email)) {
            _state.update { it.copy(isEmailError = true) }
            return
        }
        launchRequest({ requestPasswordReset(email) }) { selectMode(AuthMode.Sent) }
    }

    private fun resend() {
        if (_state.value.isLoading) return
        launchRequest({ resendVerification(_state.value.email) }) {
            _events.send(AuthEvent.ShowVerificationResent)
        }
    }

    private fun <T> launchRequest(request: suspend () -> AuthResult<T>, onSuccess: suspend (T) -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val result = request()
            _state.update { it.copy(isLoading = false) }
            when (result) {
                is AuthResult.Success -> onSuccess(result.value)
                is AuthResult.Failure -> showError(result.error)
            }
        }
    }

    private suspend fun showError(error: AuthError) {
        log.w { "Auth request failed: $error" }
        if (error == AuthError.WeakPassword) _state.update { it.copy(isPasswordError = true) }
        _events.send(AuthEvent.ShowError(error))
    }
}
