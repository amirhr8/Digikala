package ir.truelearn.digikala.feature.basket

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.navigation.Screen

@Composable
fun BasketScreen(navController: NavHostController, viewModel: BasketViewModel = hiltViewModel()) {
    val signedIn = LocalSession.current.token != null
    val current by viewModel.currentCart.collectAsStateWithLifecycle()
    val saved by viewModel.nextCartItems.collectAsStateWithLifecycle()
    val currentCount by viewModel.currentCartItemsCount.collectAsStateWithLifecycle(0)
    val savedCount by viewModel.nextCartItemsCount.collectAsStateWithLifecycle(0)
    val suggestions by viewModel.suggestedList.collectAsStateWithLifecycle()

    BasketContent(
        signedIn, current, saved, currentCount, savedCount, suggestions,
        onSignIn = { navController.navigate(Screen.Profile.route) },
        onContinue = { navController.navigate(if (signedIn) Screen.Checkout.route else Screen.Profile.route) },
        onProduct = { navController.navigate(Screen.ProductDetail.withArgs(it)) },
        onQuantity = viewModel::changeCartItemCount,
        onRemove = viewModel::removeCartItem,
        onMove = viewModel::changeCartItemStatus,
        onLoadSuggestions = viewModel::getSuggestedItems,
        onAdd = { item ->
            viewModel.insertCartItem(
                CartItem(item._id, item.name, item.seller, item.price, item.discountPercent,
                    item.image, 1, CartStatus.CURRENT_CART)
            )
        },
    )
}

@Composable
internal fun BasketContent(
    signedIn: Boolean,
    current: BasketSnapshot?,
    saved: BasketScreenState<List<CartItem>>,
    currentCount: Int,
    savedCount: Int,
    suggestions: NetworkResult<List<StoreProduct>>,
    onSignIn: () -> Unit,
    onContinue: () -> Unit,
    onProduct: (String) -> Unit,
    onQuantity: (String, Int) -> Unit,
    onRemove: (CartItem) -> Unit,
    onMove: (String, CartStatus) -> Unit,
    onLoadSuggestions: () -> Unit,
    onAdd: (StoreProduct) -> Unit,
    initialTab: Int = 0,
) {
    var selected by rememberSaveable { mutableIntStateOf(initialTab) }
    val currentList = rememberLazyListState()
    val savedList = rememberLazyListState()
    val isCurrent = selected == 0
    val mode = if (isCurrent) CartStatus.CURRENT_CART else CartStatus.NEXT_CART
    val products = if (isCurrent) current?.items else (saved as? BasketScreenState.Success)?.data
    val showSuggestions = isCurrent && products?.isEmpty() == true
    val totals = current?.totals
    LaunchedEffect(showSuggestions) {
        if (showSuggestions) onLoadSuggestions()
    }

    Surface(Modifier.fillMaxSize(), color = LocalShopColors.current.background) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                BasketTabs(selected, currentCount, savedCount) { selected = it }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    state = if (isCurrent) currentList else savedList,
                    contentPadding = PaddingValues(ShopSpace.md),
                    verticalArrangement = Arrangement.spacedBy(ShopSpace.sm),
                ) {
                    if (!signedIn) item("sign-in") {
                        CommercePanel {
                            Text(stringResource(R.string.login_or_register_msg), style = MaterialTheme.typography.bodyMedium)
                            ShopButton(stringResource(R.string.login_or_register), onSignIn, kind = ShopButtonKind.Outlined)
                        }
                    }
                    when {
                        !isCurrent && saved is BasketScreenState.Error -> item("error") {
                            ShopFeedback(stringResource(R.string.basket_read_error), kind = FeedbackKind.Error)
                        }
                        products == null -> item("loading") { ShopLoading(Modifier.fillMaxWidth()) }
                        products.isEmpty() -> item("empty") {
                            ShopFeedback(
                                stringResource(if (isCurrent) R.string.cart_is_empty else R.string.next_cart_list_is_empty),
                                body = if (isCurrent) null else stringResource(R.string.next_cart_list_is_empty_msg),
                            )
                        }
                        else -> {
                            items(products, key = { "cart/${it.itemId}" }) { item ->
                                CartItemCard(
                                    item, mode, onOpen = { onProduct(item.itemId) },
                                    onQuantity = { onQuantity(item.itemId, it) },
                                    onRemove = { onRemove(item) },
                                    onMove = {
                                        onMove(item.itemId, if (isCurrent) CartStatus.NEXT_CART else CartStatus.CURRENT_CART)
                                    },
                                )
                            }
                            if (isCurrent) item("summary") {
                                if (totals == null) ShopFeedback(
                                    stringResource(R.string.amount_unavailable), kind = FeedbackKind.Error,
                                ) else CartPriceDetailSection(totals)
                            }
                        }
                    }
                    if (showSuggestions) {
                        item("suggestions") {
                            ShopSectionHeader(stringResource(R.string.suggestion_for_you))
                            when (suggestions) {
                                is NetworkResult.Loading -> ShopLoading(Modifier.fillMaxWidth())
                                is NetworkResult.Error -> ShopFeedback(
                                    stringResource(R.string.basket_suggestions_error),
                                    kind = FeedbackKind.Error,
                                    action = stringResource(R.string.basket_retry),
                                    onAction = onLoadSuggestions,
                                )
                                is NetworkResult.Success -> SuggestedProducts(suggestions.data.orEmpty(), onProduct, onAdd)
                            }
                        }
                    }
                }
                if (isCurrent && !products.isNullOrEmpty() && totals != null) {
                    BuyProcessContinue(totals.payablePrice, onClick = onContinue)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BasketTabs(selected: Int, currentCount: Int, savedCount: Int, onSelect: (Int) -> Unit) {
    val colors = LocalShopColors.current
    val labels = listOf(
        basketTabLabel(R.string.cart, currentCount),
        basketTabLabel(R.string.next_cart_list, savedCount),
    )
    SecondaryTabRow(selectedTabIndex = selected, containerColor = colors.surface) {
        labels.forEachIndexed { index, label ->
            Tab(
                selected = selected == index, onClick = { onSelect(index) },
                selectedContentColor = colors.action, unselectedContentColor = colors.muted,
            ) {
                Box(
                    Modifier.fillMaxWidth().heightIn(min = ShopDimensions.touch).padding(ShopSpace.xs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun basketTabLabel(label: Int, count: Int): String =
    if (count > 0) stringResource(R.string.basket_tab_count, stringResource(label), commerceNumber(count.toLong()))
    else stringResource(label)
