package ir.truelearn.digikala.debug

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.authentication.LoginScreen
import ir.truelearn.digikala.feature.profile.SignInUiState
import ir.truelearn.digikala.ui.components.ApplyStorefrontBars
import java.util.Locale

class AuthenticationPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val fa = intent.getStringExtra("locale") != "en"
        val dark = intent.getBooleanExtra("dark", false)
        val narrow = intent.getBooleanExtra("narrow", false)
        val scenario = intent.getStringExtra("state").orEmpty()
        val scale = intent.getFloatExtra("fontScale", 1f).takeIf { it.isFinite() }?.coerceIn(1f, 2f) ?: 1f
        val config = Configuration(resources.configuration).apply {
            setLocale(Locale.forLanguageTag(if (fa) "fa" else "en-US"))
            fontScale = scale
        }
        val context = createConfigurationContext(config)
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalContext provides context, LocalConfiguration provides config,
                LocalLayoutDirection provides if (fa) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(density.density, scale),
            ) {
                DigikalaTheme(dark) {
                    ApplyStorefrontBars(window)
                    Box(
                        Modifier.fillMaxSize().background(LocalShopColors.current.background).safeDrawingPadding(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column((if (narrow) Modifier.widthIn(max = 320.dp) else Modifier).fillMaxSize()) {
                            Text(
                                if (fa) "پیش‌نمایش آزمایشی · دادهٔ ساختگی" else "Authentication preview · Synthetic data",
                                Modifier.fillMaxWidth().background(LocalShopColors.current.selected)
                                    .padding(horizontal = ShopSpace.md, vertical = ShopSpace.xxs),
                                style = MaterialTheme.typography.labelSmall,
                            )
                            AuthenticationPreview(scenario)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticationPreview(scenario: String) {
    var state by remember(scenario) {
        mutableStateOf(
            SignInUiState(
                phone = when (scenario) {
                    "empty", "keyboard" -> ""
                    "invalid" -> "sample"
                    else -> "sample@example.invalid"
                },
                password = when (scenario) {
                    "hidden", "visible", "loading", "rejected", "network" -> "example-only"
                    "password-invalid" -> "abc"
                    else -> ""
                },
                showPassword = scenario in setOf("password", "hidden", "visible", "loading", "rejected", "network", "password-invalid", "password-keyboard"),
                submitting = scenario == "loading",
                result = when (scenario) {
                    "rejected" -> NetworkResult.Error("Fixture", kind = FailureKind.Authentication)
                    "network" -> NetworkResult.Error("Fixture", kind = FailureKind.Network)
                    else -> NetworkResult.Loading()
                },
            ),
        )
    }
    var successful by remember(scenario) { mutableStateOf(scenario == "success") }
    LoginScreen(
        state, onIdentifier = { state = state.copy(phone = it) },
        onPassword = { state = state.copy(password = it, result = NetworkResult.Loading()) },
        onContinue = { state = state.copy(showPassword = true) },
        onSubmit = { state = SignInUiState(); successful = true },
        onEditIdentifier = { state = SignInUiState(phone = state.phone) },
        initiallyInvalid = scenario == "invalid" || scenario == "password-invalid",
        initiallyVisible = scenario == "visible",
        focusField = scenario == "keyboard" || scenario == "password-keyboard",
        autoFocusPassword = scenario == "password-keyboard",
        signedIn = successful,
    )
}
