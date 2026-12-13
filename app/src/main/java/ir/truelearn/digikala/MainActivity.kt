package ir.truelearn.digikala

import android.os.Bundle
import android.content.Intent
import android.content.res.Configuration
import android.view.ContextThemeWrapper
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.feature.authentication.SessionViewModel
import androidx.activity.viewModels
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import ir.truelearn.digikala.core.designsystem.component.ShopLoading
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import ir.truelearn.digikala.core.designsystem.component.ShopFeedback
import ir.truelearn.digikala.core.designsystem.component.FeedbackKind
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ir.truelearn.digikala.data.model.purchase.PaymentCallback
import ir.truelearn.digikala.feature.checkout.PurchaseViewModel
import ir.truelearn.digikala.navigation.BottomNavigationBar
import ir.truelearn.digikala.navigation.openTopLevel
import ir.truelearn.digikala.navigation.SetupNavGraph
import ir.truelearn.digikala.ui.components.ApplyStorefrontBars
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.navigation.Screen
import androidx.compose.foundation.background
import ir.truelearn.digikala.ui.theme.DigikalaTheme
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.util.Constants.ENGLISH_LANG

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val sessionViewModel: SessionViewModel by viewModels()
    private val purchaseViewModel: PurchaseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        routePaymentCallback(intent)
        setContent {
            DigikalaTheme {
                if (Constants.API_KEY.isEmpty() || Constants.KEY.isEmpty() || Constants.IV.isEmpty()) {
                    ApplyStorefrontBars(window)
                    Box(
                        modifier = Modifier.fillMaxSize().background(LocalShopColors.current.background).padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ShopFeedback(stringResource(R.string.storefront_configuration_missing), kind = FeedbackKind.Configuration)
                    }
                    return@DigikalaTheme
                }

                val session by sessionViewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(sessionViewModel) { sessionViewModel.initialize() }
                if (!session.initialized) {
                    ApplyStorefrontBars(window)
                    Box(Modifier.fillMaxSize().background(LocalShopColors.current.background), contentAlignment = Alignment.Center) {
                        ShopLoading()
                    }
                    return@DigikalaTheme
                }

                val navController = rememberNavController()
                val backStack by navController.currentBackStackEntryAsState()
                ApplyStorefrontBars(window, splash = backStack?.destination?.route == Screen.Splash.route)


                val language = session.language
                val baseContext = LocalContext.current
                val configuration = LocalConfiguration.current
                val localized = remember(configuration, language) {
                    Configuration(configuration).apply { setLocale(Locale(language)) }
                }
                val localizedContext = remember(baseContext, localized) {
                    ContextThemeWrapper(baseContext, R.style.Theme_Digikala).apply {
                        applyOverrideConfiguration(localized)
                    }
                }
                val direction = if (language == ENGLISH_LANG) {
                    androidx.compose.ui.unit.LayoutDirection.Ltr
                } else {
                    androidx.compose.ui.unit.LayoutDirection.Rtl
                }
                CompositionLocalProvider(
                    LocalLayoutDirection provides direction,
                    LocalSession provides session,
                    LocalContext provides localizedContext,
                    LocalConfiguration provides localized,
                ) {

                    Scaffold(
                        containerColor = LocalShopColors.current.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            BottomNavigationBar(
                                navController = navController,
                                onItemClick = {
                                    navController.openTopLevel(it)
                                })
                        }
                    ) { insets ->
                        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets).imePadding()) {
                            SetupNavGraph(navController = navController, purchaseViewModel = purchaseViewModel)
                        }
                    }

                }


            }
        }
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routePaymentCallback(intent)
    }

    private fun routePaymentCallback(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val callback = intent.dataString?.let(PaymentCallback::parse)
        intent.data = null
        if (Constants.API_KEY.isNotEmpty() && Constants.KEY.isNotEmpty() && Constants.IV.isNotEmpty()) {
            callback?.let(purchaseViewModel::receiveCallback)
        }
    }
}
