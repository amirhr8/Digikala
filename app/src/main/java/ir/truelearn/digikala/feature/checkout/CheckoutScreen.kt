package ir.truelearn.digikala.feature.checkout

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.Text
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.ui.components.OurLoading
import ir.truelearn.digikala.feature.basket.BuyProcessContinue
import ir.truelearn.digikala.feature.basket.CartPriceDetailSection
import ir.truelearn.digikala.feature.checkout.CheckoutViewModel
import ir.truelearn.digikala.feature.checkout.CheckoutUiState
import kotlinx.coroutines.launch

@Composable
fun CheckoutScreen(navController: NavHostController, viewModel: CheckoutViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val account = LocalSession.current.account
    val receipt = state.receipt?.takeIf { it.account == account }
    LaunchedEffect(receipt) {
        if (receipt == null) return@LaunchedEffect
        navController.navigate(
            Screen.ConfirmPurchase.withArgs(Uri.encode(receipt.orderId), receipt.toman) + "?cart=${receipt.fingerprint}&account=${Uri.encode(receipt.account)}",
        ) { launchSingleTop = true }
        viewModel.consumeReceipt(receipt)
    }
    CheckoutContent(state, navController, viewModel::submit)
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun CheckoutContent(state: CheckoutUiState, navController: NavHostController, onSubmit: () -> Unit) {
    val scope = rememberCoroutineScope()
    val sheet = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        confirmValueChange = { it != ModalBottomSheetValue.HalfExpanded },
        skipHalfExpanded = false,
    )
    val totals = state.cart?.totals
    ModalBottomSheetLayout(sheetState = sheet, sheetContent = { DeliveryTimeBottomSheet() }) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn {
                item("top") { CheckoutTopBarSection(navController) }
                item("address") {
                    CartAddressSection(navController, state.address, state.addressIndex, state.loadingAddress)
                }
                if (totals != null) item("cart") {
                    CartItemReviewSection(totals, state.cart.items) {
                        scope.launch { if (sheet.isVisible) sheet.hide() else sheet.show() }
                    }
                }
                item("info") { CartInfoSection() }
                item("total") {
                    val shipping = state.shipping
                    when {
                        state.reviewRequired -> Text(stringResource(R.string.payment_review_required))
                        state.orderFailed -> Text(stringResource(R.string.payment_unavailable))
                        state.shippingFailed || totals == null -> Text(stringResource(R.string.amount_unavailable))
                        shipping != null -> CartPriceDetailSection(totals, shipping)
                    }
                }
            }
            if (state.submitting || state.loadingAddress) {
                OurLoading(height = 65.dp, isDark = true)
            } else if (state.canSubmit && totals != null && state.shipping != null) {
                Row(Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
                    BuyProcessContinue(totals.payablePrice, state.shipping, onSubmit)
                }
            }
        }
    }
}
