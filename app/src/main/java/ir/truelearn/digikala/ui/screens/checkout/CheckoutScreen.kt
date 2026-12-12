package ir.truelearn.digikala.ui.screens.checkout

import ir.truelearn.digikala.core.session.LocalSession
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Text
import androidx.compose.ui.res.stringResource
import ir.truelearn.digikala.R
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import ir.truelearn.digikala.util.Money
import ir.truelearn.digikala.data.model.checkout.OrderDetail
import ir.truelearn.digikala.data.model.basket.checkoutFingerprint
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.ui.components.OurLoading
import ir.truelearn.digikala.ui.screens.basket.BuyProcessContinue
import ir.truelearn.digikala.ui.screens.basket.CartPriceDetailSection
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.viewmodel.BasketViewModel
import ir.truelearn.digikala.viewmodel.CheckoutViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun CheckoutScreen(
    navController: NavHostController,
    basketViewModel: BasketViewModel = hiltViewModel(),
    checkoutViewModel: CheckoutViewModel = hiltViewModel()
) {
    val sessionToken = LocalSession.current.token
    val cartDetail = basketViewModel.cartDetail.collectAsStateWithLifecycle().value
    val currentCartItems by basketViewModel.ourCartItems.collectAsStateWithLifecycle()


    var shippingCost by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(false) }

    var address by remember { mutableStateOf("") }
    var addressName by remember { mutableStateOf("") }
    var addressPhone by remember { mutableStateOf("") }



    LaunchedEffect(true) {
        if (address.isNotBlank())
            checkoutViewModel.getShippingCost(address)
        else
            checkoutViewModel.getShippingCost("")
    }


    val shippingCostResult by checkoutViewModel.shippingCost.collectAsStateWithLifecycle()
    when (shippingCostResult) {
        is NetworkResult.Success -> {
            shippingCost = shippingCostResult.data ?: -1
            loading = false
        }
        is NetworkResult.Error -> {
            loading = false
        }
        is NetworkResult.Loading -> {
            loading = true
        }
    }


    var submittedTotal by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Long?>(null) }
    var submittedCart by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    val currentTotals = remember(currentCartItems) { Money.cartDetails(currentCartItems) }
    val total = currentTotals?.let { Money.add(it.payablePrice, shippingCost.toLong()) }


    LaunchedEffect(Dispatchers.Main) {
        checkoutViewModel.orderResponse.collectLatest { orderResult->
            when (orderResult) {
                is NetworkResult.Success -> {
                    val orderId = orderResult.data?.takeIf(String::isNotBlank)
                    val amount = submittedTotal
                    if (orderId != null && amount != null) {
                        submittedTotal = null
                        checkoutViewModel.orderResponse.value = NetworkResult.Loading()
                        navController.navigate(Screen.ConfirmPurchase.withArgs(android.net.Uri.encode(orderId), amount) + "?cart=$submittedCart")
                    }
                }
                is NetworkResult.Error -> {
                    submittedTotal = null
                        }
                is NetworkResult.Loading -> {
                }
            }
        }
    }


    val coroutineScope = rememberCoroutineScope()
    val modalSheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        confirmValueChange = { it != ModalBottomSheetValue.HalfExpanded },
        skipHalfExpanded = false
    )

    ModalBottomSheetLayout(
        sheetState = modalSheetState,
        sheetContent = {
            DeliveryTimeBottomSheet()
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn() {
                item { CheckoutTopBarSection(navController) }
                item {
                    CartAddressSection(navController) { addressList ->
                        if (addressList.isNotEmpty()) {
                            address = addressList[0].address
                            addressName = addressList[0].name
                            addressPhone = addressList[0].phone
                        }
                    }
                }
                if (cartDetail != null) item {
                    CartItemReviewSection(cartDetail, currentCartItems) {
                        coroutineScope.launch {
                            if (modalSheetState.isVisible) {
                                modalSheetState.hide()
                            } else {
                                modalSheetState.show()
                            }
                        }

                    }
                }
                item { CartInfoSection() }
                item {
                    if (cartDetail == null || total == null || Money.toRial(total) == null) {
                        Text(stringResource(R.string.amount_unavailable))
                    } else {
                        CartPriceDetailSection(cartDetail, shippingCost)
                    }
                }
            }


            if (loading) {
                OurLoading(height = 65.dp, isDark = true)
            } else if (currentTotals != null && total != null && total > 0 && Money.toRial(total) != null &&
                shippingCostResult is NetworkResult.Success && currentCartItems.isNotEmpty() && submittedTotal == null
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    BuyProcessContinue(currentTotals.payablePrice, shippingCost) {
                        submittedTotal = total
                        submittedCart = currentCartItems.checkoutFingerprint()
                        checkoutViewModel.addNewOrder(
                            OrderDetail(
                                orderAddress = address,
                                orderProducts = currentCartItems,
                                orderTotalDiscount = currentTotals.totalDiscount,
                                orderTotalPrice = total,
                                orderUserPhone = addressPhone,
                                orderUserName = addressName,
                                token = (sessionToken ?: "null")
                            )
                        )
                    }
                }
            }

        }
    }


}