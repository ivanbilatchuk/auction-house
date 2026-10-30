package com.bilatchuk.auctionhouse.ui.auth

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import com.bilatchuk.auctionhouse.domain.auth.AuthValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

@Stable
class AuthViewModel : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(capacity = Channel.BUFFERED)
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    fun onAction(action: AuthAction) {
        when (action) {
            is AuthAction.OnModeSelected -> selectMode(action.mode)
            is AuthAction.OnEmailChanged -> _state.update { it.copy(email = action.value, isEmailError = false) }
            is AuthAction.OnPasswordChanged -> _state.update { it.copy(password = action.value, isPasswordError = false) }
            is AuthAction.OnConfirmPasswordChanged -> _state.update {
                it.copy(confirmPassword = action.value, isConfirmPasswordError = false)
            }
            is AuthAction.OnTermsChanged -> _state.update { it.copy(termsAccepted = action.accepted, isTermsError = false) }
            AuthAction.OnTogglePasswordVisibility -> _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            AuthAction.OnSubmit -> submit()
            AuthAction.OnContinueAsGuest -> _events.trySend(AuthEvent.NavigateToMain)
        }
    }

    private fun selectMode(mode: AuthMode) {
        _state.update {
            it.copy(
                mode = mode,
                isEmailError = false,
                isPasswordError = false,
                isConfirmPasswordError = false,
                isTermsError = false,
            )
        }
    }

    private fun submit() {
        when (_state.value.mode) {
            AuthMode.Login -> signIn()
            AuthMode.Register -> register()
            AuthMode.Forgot -> sendResetLink()
            AuthMode.Sent -> Unit
        }
    }

    private fun signIn() {
        val state = _state.value
        val isEmailError = !AuthValidator.isEmailValid(state.email)
        val isPasswordError = !AuthValidator.isPasswordValid(state.password)
        _state.update { it.copy(isEmailError = isEmailError, isPasswordError = isPasswordError) }
        if (!isEmailError && !isPasswordError) _events.trySend(AuthEvent.NavigateToMain)
    }

    private fun register() {
        val state = _state.value
        val isEmailError = !AuthValidator.isEmailValid(state.email)
        val isPasswordError = !AuthValidator.isPasswordValid(state.password)
        val isConfirmPasswordError = state.confirmPassword != state.password
        val isTermsError = !state.termsAccepted
        _state.update {
            it.copy(
                isEmailError = isEmailError,
                isPasswordError = isPasswordError,
                isConfirmPasswordError = isConfirmPasswordError,
                isTermsError = isTermsError,
            )
        }
        if (!isEmailError && !isPasswordError && !isConfirmPasswordError && !isTermsError) {
            _events.trySend(AuthEvent.NavigateToMain)
        }
    }

    private fun sendResetLink() {
        if (AuthValidator.isEmailValid(_state.value.email)) {
            selectMode(AuthMode.Sent)
        } else {
            _state.update { it.copy(isEmailError = true) }
        }
    }
}
