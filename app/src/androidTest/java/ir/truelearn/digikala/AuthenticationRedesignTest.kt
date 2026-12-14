package ir.truelearn.digikala

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.authentication.LoginScreen
import ir.truelearn.digikala.feature.profile.SignInUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthenticationRedesignTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun identifierValidationAndImeKeepTheExistingTwoStepFlow() {
        val state = mutableStateOf(SignInUiState())
        render(state)
        text(R.string.auth_continue).performClick()
        text(R.string.auth_identifier_required).assertIsDisplayed()
        field(R.string.phone_and_email).performTextInput("invalid")
        field(R.string.phone_and_email).performImeAction()
        text(R.string.login_error).assertIsDisplayed()
        field(R.string.phone_and_email).performTextReplacement("sample@example.invalid")
        field(R.string.phone_and_email).performImeAction()
        text(R.string.auth_password_title).assertIsDisplayed()
        text(R.string.auth_edit_identifier).performClick()
        field(R.string.phone_and_email).assertTextContains("sample@example.invalid")
    }

    @Test
    fun passwordRemainsExactThroughVisibilityValidationAndDone() {
        val state = mutableStateOf(SignInUiState(phone = "09123456789", showPassword = true))
        var sent: String? = null
        render(state, direction = LayoutDirection.Rtl) {
            sent = state.value.password
            state.value = state.value.copy(submitting = true)
        }
        field(R.string.auth_password_label).performImeAction()
        text(R.string.auth_password_required).assertIsDisplayed()
        field(R.string.auth_password_label).performTextInput("abc")
        text(R.string.auth_submit).performScrollTo().performClick()
        text(R.string.auth_password_length).assertIsDisplayed()
        field(R.string.auth_password_label).performTextReplacement(" alpha123 ")
        compose.onNodeWithContentDescription(label(R.string.auth_show_password)).performClick()
        field(R.string.auth_password_label).assertTextContains(" alpha123 ")
        compose.onNodeWithContentDescription(label(R.string.auth_hide_password)).assertExists()
        field(R.string.auth_password_label).performImeAction()
        text(R.string.auth_submit).assertIsNotEnabled()
        compose.runOnIdle { assertEquals(" alpha123 ", sent) }
    }

    @Test
    fun safeNetworkMessageAllowsRetryAndNeverRendersRawDetail() {
        val state = mutableStateOf(
            SignInUiState(
                phone = "sample@example.invalid", password = "fixture-only", showPassword = true,
                result = NetworkResult.Error("private fixture response", kind = FailureKind.Network),
            ),
        )
        var attempts = 0
        render(state) { attempts++ }
        text(R.string.auth_network_error).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("private fixture response").assertDoesNotExist()
        text(R.string.basket_retry).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, attempts) }
    }

    private fun render(
        state: MutableState<SignInUiState>,
        direction: LayoutDirection = LayoutDirection.Ltr,
        onSubmit: () -> Unit = {},
    ) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                DigikalaTheme {
                    LoginScreen(
                        state.value,
                        onIdentifier = { state.value = state.value.copy(phone = it) },
                        onPassword = { state.value = state.value.copy(password = it) },
                        onContinue = { state.value = state.value.copy(showPassword = true) },
                        onSubmit = onSubmit,
                        onEditIdentifier = { state.value = SignInUiState(phone = state.value.phone) },
                        autoFocusPassword = false,
                    )
                }
            }
        }
    }

    private fun label(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
    private fun text(id: Int) = compose.onNodeWithText(label(id))
    private fun field(id: Int) = compose.onNode(hasText(label(id)) and hasSetTextAction())
}
