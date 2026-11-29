package com.bilatchuk.auctionhouse.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.app_name
import auction_house.shared.generated.resources.auth_back_to_login
import auction_house.shared.generated.resources.auth_bids_note
import auction_house.shared.generated.resources.auth_confirm_password
import auction_house.shared.generated.resources.auth_confirm_password_hint
import auction_house.shared.generated.resources.auth_create_account
import auction_house.shared.generated.resources.auth_email
import auction_house.shared.generated.resources.auth_email_hint
import auction_house.shared.generated.resources.auth_error_confirm
import auction_house.shared.generated.resources.auth_error_email
import auction_house.shared.generated.resources.auth_error_password
import auction_house.shared.generated.resources.auth_error_password_strong
import auction_house.shared.generated.resources.auth_error_username
import auction_house.shared.generated.resources.auth_resend_verification
import auction_house.shared.generated.resources.auth_text_verify
import auction_house.shared.generated.resources.auth_title_verify
import auction_house.shared.generated.resources.auth_username
import auction_house.shared.generated.resources.auth_username_hint
import auction_house.shared.generated.resources.auth_verification_resent
import auction_house.shared.generated.resources.auth_error_terms
import auction_house.shared.generated.resources.auth_forgot
import auction_house.shared.generated.resources.auth_guest
import auction_house.shared.generated.resources.auth_hide_password
import auction_house.shared.generated.resources.auth_live
import auction_house.shared.generated.resources.auth_password
import auction_house.shared.generated.resources.auth_password_hint
import auction_house.shared.generated.resources.auth_quote
import auction_house.shared.generated.resources.auth_resend
import auction_house.shared.generated.resources.auth_return_to_login
import auction_house.shared.generated.resources.auth_send_link
import auction_house.shared.generated.resources.auth_show_password
import auction_house.shared.generated.resources.auth_sign_in
import auction_house.shared.generated.resources.auth_tab_login
import auction_house.shared.generated.resources.auth_tab_register
import auction_house.shared.generated.resources.auth_terms_and
import auction_house.shared.generated.resources.auth_terms_prefix
import auction_house.shared.generated.resources.auth_terms_privacy
import auction_house.shared.generated.resources.auth_terms_rules
import auction_house.shared.generated.resources.auth_text_forgot
import auction_house.shared.generated.resources.auth_text_login
import auction_house.shared.generated.resources.auth_text_register
import auction_house.shared.generated.resources.auth_text_sent
import auction_house.shared.generated.resources.auth_title_forgot
import auction_house.shared.generated.resources.auth_title_login
import auction_house.shared.generated.resources.auth_title_register
import auction_house.shared.generated.resources.auth_title_sent
import auction_house.shared.generated.resources.home_eyebrow
import auction_house.shared.generated.resources.photo_hall
import auction_house.shared.generated.resources.photo_painting
import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.ui.adaptive.ScreenLayout
import com.bilatchuk.auctionhouse.ui.adaptive.currentScreenLayout
import com.bilatchuk.auctionhouse.ui.components.CenteredScrollColumn
import com.bilatchuk.auctionhouse.ui.components.KeepWords
import com.bilatchuk.auctionhouse.ui.components.NoirSnackbarHost
import com.bilatchuk.auctionhouse.ui.components.BackdropPhoto
import com.bilatchuk.auctionhouse.ui.components.Eyebrow
import com.bilatchuk.auctionhouse.ui.components.GoldButton
import com.bilatchuk.auctionhouse.ui.components.FittedGoldFrame
import com.bilatchuk.auctionhouse.ui.components.GoldSeal
import com.bilatchuk.auctionhouse.ui.components.ObserveEvents
import com.bilatchuk.auctionhouse.ui.components.wallpaper
import com.bilatchuk.auctionhouse.ui.theme.Noir
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val log = Logger.withTag("Auth")

@Composable
fun AuthScreen(
    onNavigateToMain: () -> Unit,
    viewModel: AuthViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showSnackbar(message: StringResource) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(getString(message))
        }
    }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            AuthEvent.NavigateToMain -> onNavigateToMain()
            is AuthEvent.ShowError -> showSnackbar(event.error.message)
            AuthEvent.ShowVerificationResent -> showSnackbar(Res.string.auth_verification_resent)
        }
    }

    Box(Modifier.fillMaxSize()) {
        AuthContent(state, viewModel::onAction)
        NoirSnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).safeDrawingPadding())
    }
}

@Composable
private fun AuthContent(state: AuthState, onAction: (AuthAction) -> Unit) {
    val layout = currentScreenLayout()
    LaunchedEffect(layout) { log.d { "Auth layout: $layout" } }

    Box(Modifier.fillMaxSize().wallpaper()) {
        when (layout) {
            ScreenLayout.Compact -> StackedLayout(state, onAction)
            ScreenLayout.Landscape, ScreenLayout.Expanded -> TwoPaneLayout(state, onAction, layout)
        }
    }
}

@Composable
private fun StackedLayout(state: AuthState, onAction: (AuthAction) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        BackdropPhoto(Modifier.matchParentSize(), topShade = 0.55f, bottomShade = 0.97f)
        CenteredScrollColumn(
            Modifier.fillMaxSize().safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val name = stringResource(Res.string.app_name)
                GoldSeal(name.take(1))
                Text(
                    name.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 6.sp),
                    modifier = Modifier.padding(top = 16.dp, bottom = 22.dp),
                    autoSize = KeepWords,
                )
                AuthHeader(
                    state,
                    centered = true,
                    titleStyle = MaterialTheme.typography.displayMedium,
                )
                AuthForm(state, onAction, Modifier.padding(top = 24.dp))
            }
            Column(
                Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GuestLink(onAction)
                BidsNote()
            }
        }
    }
}

@Composable
private fun TwoPaneLayout(state: AuthState, onAction: (AuthAction) -> Unit, layout: ScreenLayout) {
    val headerInSidePane = layout == ScreenLayout.Landscape
    val sideWeight = if (headerInSidePane) 0.42f else 0.5f
    val formWidth = if (headerInSidePane) 440.dp else 420.dp
    val formPadding = PaddingValues(
        horizontal = 32.dp,
        vertical = if (headerInSidePane) 16.dp else 40.dp,
    )

    Row(Modifier.fillMaxSize()) {
        val sideModifier = Modifier.weight(sideWeight).fillMaxHeight()
        if (headerInSidePane) BrandPanel(state, onAction, sideModifier) else ShowcasePanel(sideModifier)

        Box(Modifier.width(1.dp).fillMaxHeight().background(Noir.GoldLine))

        CenteredScrollColumn(
            Modifier.weight(1f - sideWeight).fillMaxHeight().safeDrawingPadding(),
            contentPadding = formPadding,
            maxWidth = formWidth + 32.dp * 2,
        ) {
            if (!headerInSidePane) {
                AuthHeader(
                    state,
                    centered = false,
                    titleStyle = MaterialTheme.typography.displayMedium,
                )
                Spacer(Modifier.height(32.dp))
            }
            AuthForm(state, onAction)
            if (!headerInSidePane) FooterRow(onAction, Modifier.padding(top = 32.dp))
        }
    }
}

@Composable
private fun BrandPanel(state: AuthState, onAction: (AuthAction) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier) {
        BackdropPhoto(Modifier.matchParentSize(), painterResource(Res.drawable.photo_hall), topShade = 0.4f, bottomShade = 0.92f)
        Column(
            Modifier.fillMaxSize().systemBarsPadding().displayCutoutPadding().padding(horizontal = 28.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val name = stringResource(Res.string.app_name)
                GoldSeal(name.take(1))
                Text(name.uppercase(), Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 6.sp), autoSize = KeepWords)
            }
            AuthHeader(state, centered = false, titleStyle = MaterialTheme.typography.displaySmall)
            Column {
                GuestLink(onAction)
                BidsNote()
            }
        }
    }
}

@Composable
private fun FooterRow(onAction: (AuthAction) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Noir.GoldLine))
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BidsNote()
            GuestLink(onAction)
        }
    }
}

@Composable
private fun BidsNote() {
    Text(
        stringResource(Res.string.auth_bids_note),
        style = MaterialTheme.typography.bodySmall,
        color = Noir.Faint,
        autoSize = KeepWords,
    )
}

@Composable
private fun ShowcasePanel(modifier: Modifier = Modifier) {
    Box(modifier) {
        BackdropPhoto(Modifier.matchParentSize(), painterResource(Res.drawable.photo_hall), topShade = 0.25f, bottomShade = 0.9f)
        Column(Modifier.fillMaxSize().systemBarsPadding().displayCutoutPadding().padding(start = 64.dp, end = 64.dp, top = 40.dp, bottom = 48.dp)) {
            Text(stringResource(Res.string.app_name).uppercase(), style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 8.sp), autoSize = KeepWords)
            FittedGoldFrame(
                ratio = 0.85f,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 32.dp),
                fill = 1f,
                limit = 400.dp,
                painter = painterResource(Res.drawable.photo_painting),
            )
            Column(Modifier.widthIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Eyebrow(stringResource(Res.string.home_eyebrow), trailing = stringResource(Res.string.auth_live))
                Text(
                    stringResource(Res.string.auth_quote),
                    style = MaterialTheme.typography.displaySmall,
                    autoSize = KeepWords,
                )
            }
        }
    }
}

@Composable
private fun AuthHeader(state: AuthState, centered: Boolean, titleStyle: TextStyle) {
    val title = when (state.mode) {
        AuthMode.Login -> Res.string.auth_title_login
        AuthMode.Register -> Res.string.auth_title_register
        AuthMode.Forgot -> Res.string.auth_title_forgot
        AuthMode.Sent -> Res.string.auth_title_sent
        AuthMode.Verify -> Res.string.auth_title_verify
    }
    val text = when (state.mode) {
        AuthMode.Login -> stringResource(Res.string.auth_text_login)
        AuthMode.Register -> stringResource(Res.string.auth_text_register)
        AuthMode.Forgot -> stringResource(Res.string.auth_text_forgot)
        AuthMode.Sent -> stringResource(Res.string.auth_text_sent, state.email.trim())
        AuthMode.Verify -> stringResource(Res.string.auth_text_verify, state.email.trim())
    }
    val align = if (centered) TextAlign.Center else TextAlign.Start
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(title),
            style = titleStyle,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
            autoSize = KeepWords,
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = Noir.Muted,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
            autoSize = KeepWords,
        )
    }
}

@Composable
private fun AuthForm(state: AuthState, onAction: (AuthAction) -> Unit, modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val confirmFocus = remember { FocusRequester() }

    val submit = {
        keyboard?.hide()
        focusManager.clearFocus()
        onAction(AuthAction.OnSubmit)
    }
    val isTabs = state.mode == AuthMode.Login || state.mode == AuthMode.Register

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        if (isTabs) AuthTabs(state.mode, onAction)

        if (state.mode == AuthMode.Register) {
            AuthField(
                label = stringResource(Res.string.auth_username),
                value = state.userName,
                onValueChange = { onAction(AuthAction.OnUserNameChanged(it)) },
                placeholder = stringResource(Res.string.auth_username_hint),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(onNext = { emailFocus.requestFocus() }),
                error = if (state.isUserNameError) stringResource(Res.string.auth_error_username) else null,
            )
        }

        if (state.mode != AuthMode.Sent && state.mode != AuthMode.Verify) {
            AuthField(
                label = stringResource(Res.string.auth_email),
                value = state.email,
                onValueChange = { onAction(AuthAction.OnEmailChanged(it)) },
                placeholder = stringResource(Res.string.auth_email_hint),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    imeAction = if (isTabs) ImeAction.Next else ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocus.requestFocus() },
                    onDone = { submit() },
                ),
                modifier = Modifier.focusRequester(emailFocus),
                error = if (state.isEmailError) stringResource(Res.string.auth_error_email) else null,
            )
        }

        if (isTabs) {
            PasswordField(
                state = state,
                onAction = onAction,
                modifier = Modifier.focusRequester(passwordFocus),
                imeAction = if (state.mode == AuthMode.Login) ImeAction.Done else ImeAction.Next,
                keyboardActions = KeyboardActions(
                    onNext = { confirmFocus.requestFocus() },
                    onDone = { submit() },
                ),
            )
        }

        if (state.mode == AuthMode.Register) {
            AuthField(
                label = stringResource(Res.string.auth_confirm_password),
                value = state.confirmPassword,
                onValueChange = { onAction(AuthAction.OnConfirmPasswordChanged(it)) },
                placeholder = stringResource(Res.string.auth_confirm_password_hint),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.focusRequester(confirmFocus),
                error = if (state.isConfirmPasswordError) stringResource(Res.string.auth_error_confirm) else null,
                visualTransformation = passwordTransformation(state),
            )
            TermsCheckbox(state, onAction)
        }

        when (state.mode) {
            AuthMode.Login -> SubmitButton(Res.string.auth_sign_in, state.isLoading, submit)
            AuthMode.Register -> SubmitButton(Res.string.auth_create_account, state.isLoading, submit)
            AuthMode.Forgot -> {
                SubmitButton(Res.string.auth_send_link, state.isLoading, submit)
                TextAction(Res.string.auth_back_to_login, Noir.Gold) { onAction(AuthAction.OnModeSelected(AuthMode.Login)) }
            }
            AuthMode.Sent -> {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { SentIcon() }
                SubmitButton(Res.string.auth_return_to_login) { onAction(AuthAction.OnModeSelected(AuthMode.Login)) }
                TextAction(Res.string.auth_resend, Noir.Muted) { onAction(AuthAction.OnModeSelected(AuthMode.Forgot)) }
            }
            AuthMode.Verify -> {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { SentIcon() }
                SubmitButton(Res.string.auth_return_to_login) { onAction(AuthAction.OnModeSelected(AuthMode.Login)) }
                TextAction(Res.string.auth_resend_verification, Noir.Muted) { onAction(AuthAction.OnResendVerification) }
            }
        }
    }
}

@Composable
private fun PasswordField(
    state: AuthState,
    onAction: (AuthAction) -> Unit,
    imeAction: ImeAction,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
) {
    AuthField(
        label = stringResource(Res.string.auth_password),
        value = state.password,
        onValueChange = { onAction(AuthAction.OnPasswordChanged(it)) },
        placeholder = stringResource(Res.string.auth_password_hint),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false,
            imeAction = imeAction,
        ),
        keyboardActions = keyboardActions,
        modifier = modifier,
        error = when {
            !state.isPasswordError -> null
            state.mode == AuthMode.Register -> stringResource(Res.string.auth_error_password_strong)
            else -> stringResource(Res.string.auth_error_password)
        },
        visualTransformation = passwordTransformation(state),
        labelAction = if (state.mode == AuthMode.Login) {
            {
                Box(
                    Modifier
                        .clickable(role = Role.Button) { onAction(AuthAction.OnModeSelected(AuthMode.Forgot)) }
                        .padding(vertical = 4.dp),
                ) {
                    Text(stringResource(Res.string.auth_forgot), style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = Noir.Gold, autoSize = KeepWords)
                }
            }
        } else {
            null
        },
        trailing = {
            PasswordToggle(
                visible = state.isPasswordVisible,
                description = stringResource(if (state.isPasswordVisible) Res.string.auth_hide_password else Res.string.auth_show_password),
                onClick = { onAction(AuthAction.OnTogglePasswordVisibility) },
            )
        },
    )
}

private fun passwordTransformation(state: AuthState): VisualTransformation =
    if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()

@Composable
private fun TermsCheckbox(state: AuthState, onAction: (AuthAction) -> Unit) {
    val prefix = stringResource(Res.string.auth_terms_prefix)
    val rules = stringResource(Res.string.auth_terms_rules)
    val and = stringResource(Res.string.auth_terms_and)
    val privacy = stringResource(Res.string.auth_terms_privacy)
    val text = buildAnnotatedString {
        append("$prefix ")
        withStyle(SpanStyle(color = Noir.Gold)) { append(rules) }
        append(" $and ")
        withStyle(SpanStyle(color = Noir.Gold)) { append(privacy) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AuthCheckbox(
            checked = state.termsAccepted,
            onCheckedChange = { onAction(AuthAction.OnTermsChanged(it)) },
        ) {
            Text(text, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp), color = Noir.Muted, autoSize = KeepWords)
        }
        if (state.isTermsError) AuthError(stringResource(Res.string.auth_error_terms))
    }
}

@Composable
private fun AuthTabs(mode: AuthMode, onAction: (AuthAction) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth()) {
            AuthTab(Res.string.auth_tab_login, mode == AuthMode.Login, Modifier.weight(1f)) {
                onAction(AuthAction.OnModeSelected(AuthMode.Login))
            }
            AuthTab(Res.string.auth_tab_register, mode == AuthMode.Register, Modifier.weight(1f)) {
                onAction(AuthAction.OnModeSelected(AuthMode.Register))
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Noir.GoldLine))
    }
}

@Composable
private fun AuthTab(title: StringResource, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .heightIn(min = 46.dp)
            .drawBehind {
                if (active) {
                    val line = 2.dp.toPx()
                    drawRect(Noir.Gold, Offset(0f, size.height - line), Size(size.width, line))
                }
            }
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(title).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = if (active) Noir.Gold else Noir.Muted,
            autoSize = KeepWords,
        )
    }
}

@Composable
private fun SubmitButton(text: StringResource, loading: Boolean = false, onClick: () -> Unit) {
    GoldButton(stringResource(text), onClick, Modifier.fillMaxWidth(), loading = loading)
}

@Composable
private fun TextAction(text: StringResource, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = color, autoSize = KeepWords)
    }
}

@Composable
private fun GuestLink(onAction: (AuthAction) -> Unit) {
    Box(
        Modifier
            .heightIn(min = 44.dp)
            .clickable(role = Role.Button) { onAction(AuthAction.OnContinueAsGuest) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(Res.string.auth_guest),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.drawBehind {
                val line = 1.dp.toPx()
                drawRect(Noir.GoldLineStrong, Offset(0f, size.height), Size(size.width, line))
            },
            autoSize = KeepWords,
        )
    }
}
