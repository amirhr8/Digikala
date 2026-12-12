package ir.truelearn.digikala.feature.basket

import ir.truelearn.digikala.core.session.LocalSession
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.ui.theme.darkText
import ir.truelearn.digikala.ui.theme.spacing
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.feature.basket.BasketViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ShoppingCart(
    navController: NavController,
    viewModel: BasketViewModel = hiltViewModel()
) {

    val sessionToken = LocalSession.current.token
    val cart by viewModel.currentCart.collectAsStateWithLifecycle()
    ShoppingCartContent(navController, sessionToken != null, cart)
}

@Composable
private fun ShoppingCartContent(navController: NavController, signedIn: Boolean, cart: ir.truelearn.digikala.feature.basket.BasketSnapshot?) {
    val cartDetail = cart?.totals
    val cartItems = cart?.items
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(bottom = 60.dp),
        ) {

            item {
                if (!signedIn) {
                   LoginOrRegisterSection(navController)
                }
            }

            when {
                cartItems != null -> {
                    if (cartItems.isEmpty()) {
                        item { EmptyBasketShopping() }
                        item { SuggestListSection(navController) }
                    } else {
                        items(cartItems, key = { it.itemId }) { item ->
                            CartItemCard(item, CartStatus.CURRENT_CART, navController)
                        }

                        item {
                            if (cartDetail == null) Text(stringResource(R.string.amount_unavailable))
                            else CartPriceDetailSection(cartDetail)
                        }
                    }
                }
                else -> {
                    item {
                        Column(
                            modifier = Modifier
                                .height(LocalConfiguration.current.screenHeightDp.dp - 60.dp)
                                .fillMaxWidth()
                                .padding(vertical = MaterialTheme.spacing.small),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.please_wait),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.h5,
                                color = MaterialTheme.colors.darkText,
                            )
                        }
                    }
                }
            }


        }

        if (!cartItems.isNullOrEmpty() && cartDetail != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
            ) {
                BuyProcessContinue(cartDetail.payablePrice){
                    if (!signedIn) {
                        navController.navigate(Screen.Profile.route)
                    }else{
                        navController.navigate(Screen.Checkout.route)
                    }
                }
            }
        }

    }


}
