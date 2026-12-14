package ir.truelearn.digikala.feature.checkout

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.model.purchase.PaymentStage
import ir.truelearn.digikala.feature.basket.CommerceDetailRow
import ir.truelearn.digikala.feature.basket.CommercePanel
import ir.truelearn.digikala.feature.basket.commerceAmount
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.util.Constants.ZARINPAL_PAYMENT_URL

@Composable
fun ConfirmPurchaseScreen(
    navController: NavController,
    orderId: String,
    orderPrice: Long,
    purchaseViewModel: PurchaseViewModel,
    cartFingerprint: String,
    expectedAccount: String,
) {
    val context = LocalContext.current
    val payment by purchaseViewModel.payment.collectAsStateWithLifecycle()
    val browserAuthority by purchaseViewModel.browserAuthority.collectAsStateWithLifecycle()
    val stage = payment?.takeIf { it.orderId == orderId }?.stage

    LaunchedEffect(orderId, orderPrice) {
        purchaseViewModel.startPurchase(orderId, orderPrice, cartFingerprint, expectedAccount)
    }
    LaunchedEffect(browserAuthority, orderId) {
        val authority = browserAuthority ?: return@LaunchedEffect
        if (purchaseViewModel.payment.value?.orderId != orderId) return@LaunchedEffect
        purchaseViewModel.browserOpened()
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ZARINPAL_PAYMENT_URL + authority))
                .addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            purchaseViewModel.abandon(orderId)
        }
    }

    PaymentResultContent(orderId, orderPrice, stage) {
        purchaseViewModel.abandon(orderId)
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Home.route) { inclusive = true }
        }
    }
}

@Composable
internal fun PaymentResultContent(orderId: String, orderPrice: Long, stage: PaymentStage?, onHome: () -> Unit) {
    val colors = LocalShopColors.current
    val title = when (stage) {
        PaymentStage.CONFIRMED -> R.string.purchase_is_ok
        PaymentStage.CANCELLED -> R.string.payment_cancelled
        PaymentStage.FAILED -> R.string.payment_unavailable
        PaymentStage.REVIEW_REQUIRED -> R.string.payment_review_required
        PaymentStage.VERIFYING -> R.string.checkout_verifying
        else -> R.string.waiting_for_purchase
    }
    val icon = when (stage) {
        PaymentStage.CONFIRMED -> Icons.Default.CheckCircle
        PaymentStage.FAILED -> Icons.Default.ErrorOutline
        else -> Icons.Default.Info
    }
    val tint = when (stage) {
        PaymentStage.CONFIRMED -> colors.success
        PaymentStage.FAILED -> colors.error
        PaymentStage.CANCELLED, PaymentStage.REVIEW_REQUIRED -> colors.warning
        else -> colors.info
    }

    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                ShopTopBar(stringResource(R.string.checkout_payment_status))
                Column(
                    Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(ShopSpace.md),
                    verticalArrangement = Arrangement.spacedBy(ShopSpace.md),
                ) {
                    CommercePanel {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = ShopSpace.md)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(ShopSpace.sm),
                        ) {
                            Icon(icon, null, Modifier.size(40.dp), tint = tint)
                            Text(
                                stringResource(title), style = MaterialTheme.typography.titleLarge,
                                color = tint, textAlign = TextAlign.Center,
                            )
                        }
                        CommerceDetailRow(stringResource(R.string.final_price), commerceAmount(orderPrice))
                        CommerceDetailRow(stringResource(R.string.order_code), orderId)
                    }
                    ShopButton(stringResource(R.string.return_to_home_page), onHome, Modifier.fillMaxWidth())
                }
            }
        }
    }
}
