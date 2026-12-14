package ir.truelearn.digikala.feature.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.feature.basket.BuyProcessContinue
import ir.truelearn.digikala.feature.basket.CartPriceDetailSection
import ir.truelearn.digikala.feature.basket.CommercePanel
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.paymentRoute

@Composable
fun CheckoutScreen(navController: NavHostController, viewModel: CheckoutViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val account = LocalSession.current.account
    val receipt = state.receipt?.takeIf { it.account == account }
    LaunchedEffect(receipt) {
        if (receipt == null) return@LaunchedEffect
        navController.navigate(
            paymentRoute(receipt.orderId, receipt.toman, receipt.fingerprint, receipt.account),
        ) { launchSingleTop = true }
        viewModel.consumeReceipt(receipt)
    }
    CheckoutContent(
        state, onBack = { navController.popBackStack() },
        onAddress = { navController.navigate(Screen.ShowAddressScreen.withArgs(state.addressIndex)) },
        onSubmit = viewModel::submit,
    )
}

@Composable
internal fun CheckoutContent(
    state: CheckoutUiState,
    onBack: () -> Unit,
    onAddress: () -> Unit,
    onSubmit: () -> Unit,
    initiallyShowDelivery: Boolean = false,
) {
    val total = state.total
    val cart = state.cart
    val totals = cart?.totals
    val shipping = state.shipping
    var showDelivery by rememberSaveable { mutableStateOf(initiallyShowDelivery) }
    val issue = when {
        state.reviewRequired -> R.string.payment_review_required
        state.orderFailed -> R.string.payment_unavailable
        state.shippingFailed || (cart != null && totals == null) -> R.string.amount_unavailable
        cart?.items?.isEmpty() == true -> R.string.cart_is_empty
        shipping != null && total == null -> R.string.amount_unavailable
        else -> null
    }

    Surface(Modifier.fillMaxSize(), color = LocalShopColors.current.background) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                ShopTopBar(stringResource(R.string.checkout_title), onBack = onBack)
                LazyColumn(
                    Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(ShopSpace.md),
                    verticalArrangement = Arrangement.spacedBy(ShopSpace.sm),
                ) {
                    item("address") {
                        CommercePanel {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.LocationOn, null, tint = LocalShopColors.current.action)
                                Text(stringResource(R.string.send_to), style = MaterialTheme.typography.titleMedium)
                            }
                            if (state.loadingAddress) {
                                ShopLoading(Modifier.fillMaxWidth())
                            } else {
                                val address = state.address
                                Text(address?.address ?: stringResource(R.string.no_address), style = MaterialTheme.typography.bodyLarge)
                                if (address != null && address.name.isNotBlank()) {
                                    Text(address.name, style = MaterialTheme.typography.bodyMedium, color = LocalShopColors.current.muted)
                                }
                                ShopButton(
                                    stringResource(if (address == null) R.string.add_address else R.string.change_address),
                                    onAddress, kind = ShopButtonKind.Outlined, enabled = !state.submitting,
                                )
                            }
                        }
                    }
                    if (totals != null && cart.items.isNotEmpty()) item("delivery") {
                        CartItemReviewSection(totals, cart.items) { showDelivery = true }
                    }
                    item("invoice") {
                        CommercePanel {
                            Text(stringResource(R.string.factor_info), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    item("amount") {
                        when {
                            issue != null -> ShopFeedback(stringResource(issue), kind = FeedbackKind.Error)
                            totals != null && shipping != null -> CartPriceDetailSection(totals, shipping, total)
                            state.address != null || cart == null -> ShopLoading(Modifier.fillMaxWidth())
                            else -> CartPriceDetailSection(totals ?: return@item)
                        }
                    }
                }
                if (state.submitting) {
                    Surface(color = LocalShopColors.current.surface) {
                        ShopLoading(Modifier.fillMaxWidth().padding(ShopSpace.sm))
                    }
                } else if (!state.loadingAddress && state.canSubmit && total != null) {
                    BuyProcessContinue(total, checkout = true, onClick = onSubmit)
                }
            }
        }
    }

    if (showDelivery && totals != null && cart.items.isNotEmpty()) {
        val title = stringResource(R.string.checkout_delivery_details)
        val method = stringResource(R.string.pishtaz_post)
        val estimate = deliveryEstimate()
        val done = stringResource(R.string.checkout_delivery_done)
        val density = LocalDensity.current
        ShopBottomSheet(onDismiss = { showDelivery = false }) {
            CompositionLocalProvider(LocalDensity provides density) {
                DeliveryTimeBottomSheet(title, method, estimate, done, onDone = { showDelivery = false })
            }
        }
    }
}
