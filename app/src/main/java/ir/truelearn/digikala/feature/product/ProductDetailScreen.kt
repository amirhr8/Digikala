package ir.truelearn.digikala.feature.product

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.data.model.product_detail.ProductDetail
import ir.truelearn.digikala.data.model.product_detail.primaryImage
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.util.Constants

@Composable
fun ProductDetailScreen(
    navController: NavHostController,
    productId: String,
    viewModel: ProductDetailViewModel = hiltViewModel(),
    actions: ProductActionsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(productId, viewModel) { viewModel.load(productId) }
    val quantityFlow = remember(productId, actions) { actions.quantity(productId) }
    val favoriteFlow = remember(productId, actions) { actions.favorite(productId) }
    val quantity by quantityFlow.collectAsStateWithLifecycle(null)
    val favorite by favoriteFlow.collectAsStateWithLifecycle(null)
    val basketStatus by actions.basketStatus.collectAsStateWithLifecycle()
    val favoriteStatus by actions.favoriteStatus.collectAsStateWithLifecycle()
    val session = LocalSession.current
    val context = LocalContext.current
    val product = state.product.data?.takeIf { state.requestedId == productId && it._id == productId }
    val shareTitle = stringResource(R.string.share_product)
    val shareText = product?.name?.takeIf(String::isNotBlank)?.let { name ->
        val price = product.validPrice()
        if (price == null) "$name\nhttps://truelearn.ir/"
        else stringResource(R.string.pd_share_message, name, productDigits(price.current))
    }
    fun open(screen: String) { navController.navigate(screen) { launchSingleTop = true } }

    ProductDetails(
        state = state, activeId = productId,
        purchase = PurchaseUi(quantity, basketStatus),
        favorite = FavoriteUi(favorite, favoriteStatus),
        onBack = { navController.popBackStack() },
        onRetry = viewModel::retry,
        onBasket = { open(Screen.Basket.route) },
        onAdd = { product?.let { actions.add(productId, it) } },
        onFavorite = { selected -> product?.let { actions.changeFavorite(productId, it, selected) } },
        onShare = shareText?.let { message -> {
            val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, message)
            context.startActivity(Intent.createChooser(intent, shareTitle))
        } },
        onDescription = { open(Screen.ProductDescription.withQuery("productId" to productId)) },
        onSpecs = { open(Screen.ProductTechnicalFeatures.withQuery("productId" to productId)) },
        onHistory = { open(Screen.ProductPriceChart.withQuery("productId" to productId)) },
        onReviews = {
            val count = product?.commentCount?.takeIf { it >= 0 } ?: product?.comments.orEmpty().size
            open(Screen.AllComment.withArgs(productId, count, Constants.PRODUCT_COMMENTS))
        },
        onWriteReview = {
            if (session.token.isNullOrBlank()) open(Screen.Profile.route)
            else product?.let {
                open(Screen.NewComment.withQuery("productId" to productId, "productName" to it.name.orEmpty(),
                    "imageUrl" to it.primaryImage()))
            }
        },
        onRelated = { id -> if (id != productId) open(Screen.ProductDetail.withArgs(id)) },
    )
}

internal data class PurchaseUi(val quantity: Int? = null, val status: ProductActionStatus = ProductActionStatus.Idle)
internal data class FavoriteUi(val selected: Boolean? = null, val status: ProductActionStatus = ProductActionStatus.Idle)

@Composable
internal fun ProductDetails(
    state: ProductUiState,
    activeId: String,
    purchase: PurchaseUi,
    favorite: FavoriteUi,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onBasket: () -> Unit,
    onAdd: () -> Unit,
    onFavorite: (Boolean) -> Unit,
    onShare: (() -> Unit)?,
    onDescription: () -> Unit,
    onSpecs: () -> Unit,
    onHistory: () -> Unit,
    onReviews: () -> Unit,
    onWriteReview: () -> Unit,
    onRelated: (String) -> Unit,
    modifier: Modifier = Modifier,
    artwork: (String) -> Int? = { null },
) {
    val colors = LocalShopColors.current
    val product = state.product.data?.takeIf { state.requestedId == activeId &&
        (it._id.isNullOrBlank() || it._id == activeId) }
    val validId = product?._id == activeId && activeId.isNotBlank()
    val price = remember(product) { product?.validPrice() }
    val variants = remember(product) { product?.variants().orEmpty() }
    var selected by rememberSaveable(activeId) { mutableStateOf<String?>(null) }
    val currentVariant = variants.selectedVariant(selected)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShopTopBar(stringResource(R.string.pd_title), onBack) {
                if (validId) ProductFavoriteAction(favorite, price != null || favorite.selected == true, onFavorite)
                if (onShare != null && product != null) ShopIconButton(Icons.Default.Share, stringResource(R.string.share_product), onShare)
                ShopIconButton(Icons.Default.ShoppingCart, stringResource(R.string.basket), onBasket)
            }
        },
        bottomBar = {
            if (product != null) ProductPurchaseBar(price, validId, purchase, onAdd, onBasket)
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), contentAlignment = Alignment.TopCenter) {
            key(activeId) {
                LazyColumn(
                    Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxSize(),
                    contentPadding = PaddingValues(bottom = ShopSpace.lg),
                    verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
                ) {
                    if (product == null) {
                        item("state") {
                            when {
                                state.requestedId != activeId || state.product is NetworkResult.Loading -> ProductLoading()
                                state.product is NetworkResult.Error -> ShopFeedback(
                                    stringResource(when {
                                        state.product.kind == FailureKind.MissingConfiguration -> R.string.storefront_configuration_missing
                                        state.product.kind == FailureKind.Http &&
                                            state.product.message == "Request failed (HTTP 404)" -> R.string.page_unavailable
                                        else -> R.string.pd_load_error
                                    }),
                                    kind = FeedbackKind.Error,
                                    action = stringResource(R.string.retry_request), onAction = onRetry,
                                )
                                else -> ShopFeedback(stringResource(R.string.page_unavailable))
                            }
                        }
                    } else {
                        val comments = product.comments.orEmpty().filterNotNull()
                        val history = product.priceList.usableHistory()
                        val specs = product.technicalFeatures.productSpecs()
                        item("gallery") { ProductGallery(product, artwork) }
                        item("identity") { ProductIdentity(product) }
                        if (favorite.status == ProductActionStatus.Error) item("favorite-error") {
                            ProductNotice(stringResource(R.string.pd_favorite_error))
                        }
                        if (variants.isNotEmpty()) item("variants") {
                            ProductVariants(variants, currentVariant) { selected = it }
                        }
                        product.seller?.takeIf(String::isNotBlank)?.let { seller ->
                            item("seller") { ProductSeller(seller) }
                        }
                        product.description?.takeIf(String::isNotBlank)?.let { description ->
                            item("description") { ProductDescriptionSummary(description, if (validId) onDescription else null) }
                        }
                        if (specs.isNotEmpty()) item("specs") { ProductSpecifications(specs.take(3), if (validId) onSpecs else null) }
                        item("reviews") {
                            ProductReviews(product, comments, if (validId) onReviews else null, if (validId) onWriteReview else null)
                        }
                        if (history.isNotEmpty()) item("history") { ProductHistorySummary(history, if (validId) onHistory else null) }
                        if (!state.similar.data.isNullOrEmpty()) item("related") {
                            ProductRelated(state.similar.data, activeId, artwork, onRelated)
                        }
                    }
                }
            }
        }
    }
}
