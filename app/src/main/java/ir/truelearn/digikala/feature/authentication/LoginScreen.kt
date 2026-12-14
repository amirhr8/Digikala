package ir.truelearn.digikala.feature.authentication

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.profile.SignInUiState
import ir.truelearn.digikala.util.InputValidation

@Composable
internal fun LoginScreen(
    state: SignInUiState,
    onIdentifier: (String) -> Unit,
    onPassword: (String) -> Unit,
    onContinue: () -> Unit,
    onSubmit: () -> Unit,
    onEditIdentifier: () -> Unit,
    initiallyInvalid: Boolean = false,
    initiallyVisible: Boolean = false,
    focusField: Boolean = false,
    autoFocusPassword: Boolean = true,
    signedIn: Boolean = false,
) {
    val passwordStep = state.showPassword
    var fieldError by remember(passwordStep) { mutableIntStateOf(0) }
    var visible by remember(passwordStep) { mutableStateOf(initiallyVisible) }
    val fieldFocus = remember(passwordStep) { FocusRequester() }
    val fieldBounds = remember(passwordStep) { BringIntoViewRequester() }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val colors = LocalShopColors.current
    val error = state.result as? NetworkResult.Error
    val feedback = when (error?.kind) {
        null -> null
        FailureKind.Network -> R.string.auth_network_error
        FailureKind.Authentication, FailureKind.BusinessRule -> R.string.auth_rejected
        else -> R.string.auth_unavailable
    }
    fun dismissKeyboard() {
        focus.clearFocus()
        keyboard?.hide()
    }
    fun editIdentifier() {
        dismissKeyboard()
        onEditIdentifier()
    }
    fun submit() {
        if (state.submitting || signedIn) return
        fieldError = if (passwordStep) passwordError(state.password) else identifierError(state.phone)
        if (fieldError != 0) return
        if (passwordStep) {
            dismissKeyboard()
            visible = false
            onSubmit()
        } else {
            onContinue()
        }
    }

    LaunchedEffect(fieldError) {
        if (fieldError != 0) fieldBounds.bringIntoView()
    }
    LaunchedEffect(passwordStep) {
        if (initiallyInvalid) {
            fieldError = if (passwordStep) passwordError(state.password) else identifierError(state.phone)
        }
        if (!signedIn && (focusField || autoFocusPassword && passwordStep && !initiallyInvalid && !state.submitting)) {
            fieldFocus.requestFocus()
        }
    }
    BackHandler(enabled = passwordStep && !signedIn) { editIdentifier() }

    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 480.dp).fillMaxWidth().fillMaxHeight().imePadding()
                    .verticalScroll(rememberScrollState()).padding(horizontal = ShopSpace.lg, vertical = ShopSpace.md),
                verticalArrangement = Arrangement.spacedBy(ShopSpace.md),
            ) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium, color = colors.action)
                Text(
                    stringResource(if (signedIn) R.string.login_completed else if (passwordStep) R.string.auth_password_title else R.string.auth_title),
                    Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall,
                )
                if (!signedIn) {
                    Text(
                        stringResource(if (passwordStep) R.string.auth_password_intro else R.string.auth_identifier_intro),
                        color = colors.muted, style = MaterialTheme.typography.bodyMedium,
                    )
                    if (passwordStep) {
                        ShopField(
                            state.phone, {}, stringResource(R.string.phone_and_email), Modifier.fillMaxWidth(),
                            kind = ShopFieldKind.Identifier, readOnly = true,
                        )
                        ShopButton(stringResource(R.string.auth_edit_identifier), ::editIdentifier, kind = ShopButtonKind.Text)
                    }
                    val label = stringResource(if (passwordStep) R.string.auth_password_label else R.string.phone_and_email)
                    ShopField(
                        value = if (passwordStep) state.password else state.phone,
                        onValueChange = {
                            fieldError = 0
                            if (passwordStep) onPassword(it) else onIdentifier(it)
                        },
                        label = label,
                        modifier = Modifier.fillMaxWidth().bringIntoViewRequester(fieldBounds).focusRequester(fieldFocus),
                        kind = if (passwordStep) ShopFieldKind.Password else ShopFieldKind.Identifier,
                        enabled = !state.submitting,
                        error = fieldError.takeIf { it != 0 }?.let { stringResource(it) },
                        imeAction = if (passwordStep) ImeAction.Done else ImeAction.Next,
                        keyboardActions = KeyboardActions(onNext = { submit() }, onDone = { submit() }),
                        passwordVisible = visible,
                        onPasswordVisibilityChange = if (passwordStep) ({ visible = !visible }) else null,
                    )
                    feedback?.let {
                        Text(
                            stringResource(it), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = colors.error, style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    ShopButton(
                        stringResource(if (!passwordStep) R.string.auth_continue else if (feedback != null) R.string.basket_retry else R.string.auth_submit),
                        ::submit, Modifier.fillMaxWidth(), loading = state.submitting,
                    )
                    if (!passwordStep) {
                        Text(
                            stringResource(R.string.terms_and_rules_full),
                            style = MaterialTheme.typography.bodySmall, color = colors.muted,
                        )
                    }
                }
            }
        }
    }
}

private fun identifierError(value: String): Int = when {
    value.isBlank() -> R.string.auth_identifier_required
    InputValidation.isValidPhoneNumber(value) || InputValidation.isValidEmail(value) -> 0
    else -> R.string.login_error
}

private fun passwordError(value: String): Int = when {
    value.isBlank() -> R.string.auth_password_required
    InputValidation.isValidPassword(value) -> 0
    else -> R.string.auth_password_length
}
