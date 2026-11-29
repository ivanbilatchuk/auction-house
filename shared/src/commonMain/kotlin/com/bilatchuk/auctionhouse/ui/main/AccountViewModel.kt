package com.bilatchuk.auctionhouse.ui.main

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.auth.GetCurrentUserUseCase
import com.bilatchuk.auctionhouse.domain.auth.IsLoggedInUseCase
import com.bilatchuk.auctionhouse.domain.auth.LogoutUseCase
import com.bilatchuk.auctionhouse.domain.auth.User
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AccountState(
    val isGuest: Boolean = true,
    val user: User? = null,
    val isLoading: Boolean = false,
)

sealed class AccountAction {
    data object OnSignOut : AccountAction()
    data object OnSignIn : AccountAction()
}

sealed class AccountEvent {
    data object NavigateToAuth : AccountEvent()
}

@Stable
class AccountViewModel(
    isLoggedIn: IsLoggedInUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AccountState(isGuest = !isLoggedIn()))
    val state: StateFlow<AccountState> = _state.asStateFlow()

    private val _events = Channel<AccountEvent>(capacity = Channel.BUFFERED)
    val events: Flow<AccountEvent> = _events.receiveAsFlow()

    init {
        if (!_state.value.isGuest) loadUser()
    }

    fun onAction(action: AccountAction) {
        when (action) {
            AccountAction.OnSignOut -> signOut()
            AccountAction.OnSignIn -> _events.trySend(AccountEvent.NavigateToAuth)
        }
    }

    private fun loadUser() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            when (val result = getCurrentUser()) {
                is AuthResult.Success -> _state.update { it.copy(user = result.value, isLoading = false) }
                is AuthResult.Failure -> _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun signOut() {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            logout()
            _state.update { AccountState(isGuest = true) }
            _events.send(AccountEvent.NavigateToAuth)
        }
    }
}
