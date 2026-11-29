package com.bilatchuk.auctionhouse.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.account_guest
import auction_house.shared.generated.resources.account_roles
import auction_house.shared.generated.resources.account_sign_in
import auction_house.shared.generated.resources.account_sign_out
import auction_house.shared.generated.resources.account_signed_in_as
import auction_house.shared.generated.resources.lang_en
import auction_house.shared.generated.resources.lang_uk
import auction_house.shared.generated.resources.language
import auction_house.shared.generated.resources.nav_account
import com.bilatchuk.auctionhouse.ui.components.Eyebrow
import com.bilatchuk.auctionhouse.ui.components.GoldButton
import com.bilatchuk.auctionhouse.ui.components.GoldChip
import com.bilatchuk.auctionhouse.ui.components.KeepWords
import com.bilatchuk.auctionhouse.ui.components.ObserveEvents
import com.bilatchuk.auctionhouse.ui.components.OutlineButton
import com.bilatchuk.auctionhouse.ui.theme.Noir
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountContent(
    wide: Boolean,
    currentLanguage: String?,
    onLanguageSelected: (String) -> Unit,
    onNavigateToAuth: () -> Unit,
    viewModel: AccountViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            AccountEvent.NavigateToAuth -> onNavigateToAuth()
        }
    }

    val pad = if (wide) 56.dp else 20.dp
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = pad, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(stringResource(Res.string.nav_account), style = MaterialTheme.typography.displayMedium, autoSize = KeepWords)
        ProfileSection(state, viewModel::onAction)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow(stringResource(Res.string.language))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldChip(stringResource(Res.string.lang_en), currentLanguage == "en", { onLanguageSelected("en") })
                GoldChip(stringResource(Res.string.lang_uk), currentLanguage == "uk", { onLanguageSelected("uk") })
            }
        }
    }
}

@Composable
private fun ProfileSection(state: AccountState, onAction: (AccountAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.isGuest) {
            Text(stringResource(Res.string.account_guest), style = MaterialTheme.typography.bodyMedium, color = Noir.Muted, autoSize = KeepWords)
            GoldButton(stringResource(Res.string.account_sign_in), { onAction(AccountAction.OnSignIn) })
            return@Column
        }

        Eyebrow(stringResource(Res.string.account_signed_in_as))
        val user = state.user
        when {
            user != null -> {
                Text(user.displayName ?: user.userName, style = MaterialTheme.typography.headlineMedium, autoSize = KeepWords)
                user.email?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Noir.Muted, autoSize = KeepWords) }
                if (user.roles.isNotEmpty()) {
                    Text(
                        stringResource(Res.string.account_roles, user.roles.joinToString()),
                        style = MaterialTheme.typography.bodySmall,
                        color = Noir.Faint,
                        autoSize = KeepWords,
                    )
                }
            }
            state.isLoading -> CircularProgressIndicator(Modifier.size(24.dp), color = Noir.Gold, strokeWidth = 2.dp)
        }
        OutlineButton(stringResource(Res.string.account_sign_out), { onAction(AccountAction.OnSignOut) })
    }
}
