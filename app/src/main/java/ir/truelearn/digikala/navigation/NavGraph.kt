package ir.truelearn.digikala.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ir.truelearn.digikala.R
import ir.truelearn.digikala.data.model.product_detail.ProductDetail
import ir.truelearn.digikala.data.remote.NetworkResult
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.feature.address.AddAddressScreen
import ir.truelearn.digikala.feature.address.ShowAddressScreen
import ir.truelearn.digikala.feature.basket.BasketScreen
import ir.truelearn.digikala.feature.category.CategoryScreen
import ir.truelearn.digikala.feature.category.SubCategoryScreen
import ir.truelearn.digikala.feature.checkout.CheckoutScreen
import ir.truelearn.digikala.feature.checkout.ConfirmPurchaseScreen
import ir.truelearn.digikala.feature.checkout.PurchaseViewModel
import ir.truelearn.digikala.feature.favorites.FavoriteListScreen
import ir.truelearn.digikala.feature.home.HomeRoute
import ir.truelearn.digikala.core.designsystem.component.ShopLoading
import ir.truelearn.digikala.core.designsystem.component.ShopFeedback
import ir.truelearn.digikala.core.designsystem.component.FeedbackKind
import ir.truelearn.digikala.feature.home.WebPageScreen
import ir.truelearn.digikala.feature.orders.TabLayoutScreen
import ir.truelearn.digikala.feature.product.*
import ir.truelearn.digikala.feature.profile.ProfileScreen
import ir.truelearn.digikala.feature.profile.UserAccountScreen
import ir.truelearn.digikala.feature.settings.SettingScreen
import ir.truelearn.digikala.ui.screens.splash.SplashScreen
import ir.truelearn.digikala.util.Constants

@Composable
fun SetupNavGraph(navController: NavHostController, purchaseViewModel: PurchaseViewModel) {
    NavHost(navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Home.route) { HomeRoute(navController) }
        catalogRoutes(navController)
        accountRoutes(navController)
        checkoutRoutes(navController, purchaseViewModel)
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(navController, purchaseViewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            purchaseViewModel.returnedOrder.collect { payment ->
                if (payment == null) return@collect
                val entry = navController.currentBackStackEntry
                val onOrder = entry?.destination?.route?.startsWith(Screen.ConfirmPurchase.route + "/") == true &&
                    entry.arguments?.getString("orderId") == payment.orderId
                if (!onOrder) {
                    navController.navigate(paymentRoute(payment.orderId, payment.toman)) {
                        launchSingleTop = true
                        if (entry?.destination?.route == Screen.Splash.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
                purchaseViewModel.consumeReturn()
            }
        }
    }
}

private fun NavGraphBuilder.catalogRoutes(nav: NavHostController) {
    composable(Screen.Category.route) { CategoryScreen(nav) }
    composable(
        Screen.SubCategoryScreen.route + "/{categoryId}?scope={scope}&title={title}&count={count}",
        listOf(required("categoryId"), optional("scope"), optional("title"), optional("count")),
    ) { entry ->
        val id = entry.arguments?.getString("categoryId").routeId()
        if (id == null) InvalidDestination(nav) else SubCategoryScreen(
            navController = nav,
            categoryId = id,
            title = entry.arguments?.getString("title")?.take(160)?.takeIf(String::isNotBlank),
            count = entry.arguments?.getString("count")?.toIntOrNull()?.takeIf { it > 0 },
        )
    }
    composable(Screen.ProductDetail.route + "/{productId}", listOf(required("productId"))) { entry ->
        val id = entry.arguments?.getString("productId").routeId()
        if (id == null) InvalidDestination(nav) else ProductDetailScreen(nav, id)
    }
    composable(Screen.ProductDescription.route + "?productId={productId}", listOf(optional("productId"))) { entry ->
        ProductInformationRoute(nav, entry.arguments?.getString("productId").routeId()) { product ->
            ProductDescriptionScreen(nav, product.description.orEmpty())
        }
    }
    composable(Screen.ProductTechnicalFeatures.route + "?productId={productId}", listOf(optional("productId"))) { entry ->
        ProductInformationRoute(nav, entry.arguments?.getString("productId").routeId()) { product ->
            ProductTechnicalFeaturesScreen(nav, product.technicalFeatures?.toString().orEmpty())
        }
    }
    composable(Screen.ProductDescription.route + "/{description}", listOf(required("description"))) { entry ->
        ProductDescriptionScreen(nav, entry.arguments?.getString("description").orEmpty())
    }
    composable(Screen.ProductTechnicalFeatures.route + "/{jsonString}", listOf(required("jsonString"))) { entry ->
        ProductTechnicalFeaturesScreen(nav, entry.arguments?.getString("jsonString").orEmpty())
    }
    composable(
        Screen.ProductPriceChart.route + "?jsonString={jsonString}&productId={productId}",
        listOf(optional("jsonString"), optional("productId")),
    ) { entry ->
        val id = entry.arguments?.getString("productId").routeId()
        if (id == null) {
            ProductPriceChartScreen(nav, entry.arguments?.getString("jsonString").orEmpty())
        } else {
            ProductInformationRoute(nav, id) { product ->
                ProductPriceChartContent(nav, product.priceList.orEmpty())
            }
        }
    }
    composable(
        Screen.NewComment.route + "?productId={productId}&productName={productName}&imageUrl={imageUrl}",
        listOf(optional("productId"), optional("productName"), optional("imageUrl")),
    ) { entry ->
        val args = entry.arguments
        val id = args?.getString("productId").routeId()
        if (id == null) InvalidDestination(nav)
        else NewCommentScreen(nav, id, args?.getString("productName").orEmpty(), args?.getString("imageUrl").orEmpty())
    }
    composable(
        Screen.AllComment.route + "/{productId}/{commentsCount}/{pageName}",
        listOf(required("productId"), required("commentsCount"), required("pageName")),
    ) { entry ->
        val args = entry.arguments
        val id = args?.getString("productId").routeId()
        val count = args?.getString("commentsCount")?.toIntOrNull()?.takeIf { it >= 0 }
        val page = args?.getString("pageName")?.takeIf { it == Constants.PRODUCT_COMMENTS || it == Constants.USER_COMMENTS }
        if (id == null || page == null || count == null) InvalidDestination(nav)
        else AllProductCommentsScreen(navController = nav, productId = id, commentsCount = count.toString(), pageName = page)
    }
    composable(Screen.WebView.route + "?url={url}", listOf(optional("url"))) { entry ->
        WebPageScreen(nav, entry.arguments?.getString("url").orEmpty())
    }
}

private fun NavGraphBuilder.accountRoutes(nav: NavHostController) {
    composable(Screen.Profile.route) { ProfileScreen(nav) }
    composable(Screen.Setting.route) { SettingScreen(nav) }
    composable(Screen.UserAccount.route) { UserAccountScreen(nav) }
    composable(Screen.FavoriteList.route) { FavoriteListScreen(nav) }
    composable(Screen.AddAddressScreen.route) { AddAddressScreen(nav) }
    composable(Screen.ShowAddressScreen.route + "/{isFromBasket}", listOf(required("isFromBasket"))) { entry ->
        val origin = entry.arguments?.getString("isFromBasket").addressOrigin()
        if (origin == null) InvalidDestination(nav)
        else ShowAddressScreen(navController = nav, isFromBasket = origin)
    }
    // Accept the legacy route, but load orders for the active account from its repository.
    composable(Screen.TabLayoutScreen.route + "?orders={orders}", listOf(optional("orders"))) {
        TabLayoutScreen(nav)
    }
}

private fun NavGraphBuilder.checkoutRoutes(nav: NavHostController, payment: PurchaseViewModel) {
    composable(Screen.Basket.route) { BasketScreen(nav) }
    composable(Screen.Checkout.route) { CheckoutScreen(nav) }
    composable(
        Screen.ConfirmPurchase.route + "/{orderId}/{orderPrice}?cart={cart}&account={account}",
        listOf(required("orderId"), required("orderPrice"), optional("cart"), optional("account")),
    ) { entry ->
        val args = entry.arguments
        val id = args?.getString("orderId").routeId()
        val amount = args?.getString("orderPrice").orderAmount()
        if (id == null || amount == null) InvalidDestination(nav)
        else ConfirmPurchaseScreen(
            navController = nav, orderId = id, orderPrice = amount, purchaseViewModel = payment,
            cartFingerprint = args?.getString("cart").orEmpty(), expectedAccount = args?.getString("account").orEmpty(),
        )
    }
}

@Composable
private fun ProductInformationRoute(
    nav: NavHostController,
    id: String?,
    content: @Composable (ProductDetail) -> Unit,
) {
    if (id == null) {
        InvalidDestination(nav)
        return
    }
    val parent = remember(nav, id, nav.currentBackStackEntry) {
        nav.previousBackStackEntry?.takeIf {
            it.destination.route == Screen.ProductDetail.route + "/{productId}" &&
                it.arguments?.getString("productId") == id
        }
    }
    val viewModel: ProductDetailViewModel = if (parent == null) hiltViewModel() else hiltViewModel(parent)
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(id, viewModel) { viewModel.load(id) }
    if (state.requestedId != id) {
        ShopLoading()
        return
    }
    when (val result = state.product) {
        is NetworkResult.Loading -> ShopLoading()
        is NetworkResult.Error -> ShopFeedback(stringResource(R.string.pd_load_error), kind = FeedbackKind.Error,
            action = stringResource(R.string.retry_request), onAction = viewModel::retry)
        is NetworkResult.Success -> {
            val product = result.data?.takeIf { it._id.isNullOrBlank() || it._id == id }
            if (product == null) InvalidDestination(nav) else content(product)
        }
    }
}

private fun required(name: String) = navArgument(name) { type = NavType.StringType }

private fun optional(name: String) = navArgument(name) {
    type = NavType.StringType
    defaultValue = ""
}

@Composable
private fun InvalidDestination(nav: NavHostController) {
    TextButton(onClick = { if (!nav.popBackStack()) nav.navigate(Screen.Home.route) }) {
        Text(stringResource(R.string.page_unavailable))
    }
}
