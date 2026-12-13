package ir.truelearn.digikala.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.openTopLevel

@Composable
internal fun HomeRoute(nav: NavHostController, viewModel: HomeViewModel = hiltViewModel()) {
    val language = LocalSession.current.language
    LaunchedEffect(language) { viewModel.selectLanguage(language) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onRefresh = viewModel::refresh,
        onProduct = { id -> nav.navigate(Screen.ProductDetail.withArgs(id)) { launchSingleTop = true } },
        onCategory = { nav.openTopLevel(Screen.Category.route) },
        onService = { url -> nav.navigate(Screen.WebView.withQuery("url" to url)) { launchSingleTop = true } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(
    state: HomeUiState,
    onRefresh: () -> Unit,
    onProduct: (String) -> Unit,
    onCategory: (String) -> Unit,
    onService: (String) -> Unit,
    modifier: Modifier = Modifier,
    artwork: HomeArtwork = HomeArtwork(),
) {
    val results = with(state) {
        listOf(slider, categories, amazingItems, banners, superMarketItems, centerBannerItems,
            bestSellerItems, mostFavoriteItems, mostVisitedItems, mostDiscountedItems)
    }
    val hasContent = results.any { !it.data.isNullOrEmpty() }
    val loading = results.any { it is NetworkResult.Loading }
    val failed = results.any { it is NetworkResult.Error }
    val colors = LocalShopColors.current
    Surface(modifier.fillMaxSize(), color = colors.background) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(color = colors.surface) {
                Column(Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth()
                    .padding(horizontal = ShopSpace.md, vertical = ShopSpace.xs)) {
                    ShopSearchHeader(stringResource(R.string.ds_search_storefront))
                    Text(stringResource(R.string.home_search_unavailable), color = colors.muted,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(start = ShopSpace.sm, top = ShopSpace.xxs))
                }
            }
            PullToRefreshBox(
                isRefreshing = state.refreshing && !loading,
                onRefresh = onRefresh,
                modifier = Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth().weight(1f),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = ShopSpace.sm, bottom = ShopSpace.lg),
                    verticalArrangement = Arrangement.spacedBy(ShopSpace.md),
                ) {
                    if (!hasContent) {
                        when {
                            loading -> item("loading") { HomeLoading() }
                            failed -> item("error") {
                                ShopFeedback(stringResource(R.string.home_load_error), kind = FeedbackKind.Error,
                                    action = stringResource(R.string.retry_request), onAction = onRefresh)
                            }
                            else -> item("empty") { ShopFeedback(stringResource(R.string.home_empty)) }
                        }
                    } else {
                        if (!state.slider.data.isNullOrEmpty()) item("slider") { HomeCarousel(state.slider.data, artwork.banner) }
                        else if (state.slider is NetworkResult.Loading) item("slider-loading") { HomeBannerSkeleton() }
                        if (!state.categories.data.isNullOrEmpty()) item("categories") {
                            HomeCategories(state.categories.data, artwork.category, onCategory)
                        }
                        if (!state.amazingItems.data.isNullOrEmpty()) item("amazing") {
                            HomeOffers(R.string.home_amazing, state.amazingItems.data, onProduct, artwork.product)
                        }
                        if (!state.banners.data.isNullOrEmpty()) item("proposal") {
                            HomeBannerRow(state.banners.data, artwork.banner)
                        }
                        if (!state.superMarketItems.data.isNullOrEmpty()) item("market") {
                            HomeOffers(R.string.home_market, state.superMarketItems.data, onProduct, artwork.product, market = true)
                        }
                        val center = state.centerBannerItems.data.orEmpty()
                        center.getOrNull(0)?.let { image -> item("center-0") { HomeInlineBanner(image, artwork.banner) } }
                        if (!state.bestSellerItems.data.isNullOrEmpty()) item("best-sellers") {
                            HomeProducts(R.string.best_selling_products, state.bestSellerItems.data, onProduct, artwork.product)
                        }
                        center.getOrNull(1)?.let { image -> item("center-1") { HomeInlineBanner(image, artwork.banner) } }
                        if (!state.mostFavoriteItems.data.isNullOrEmpty()) item("favorites") {
                            HomeProducts(R.string.favorite_product, state.mostFavoriteItems.data, onProduct, artwork.product)
                        }
                        center.getOrNull(2)?.let { image -> item("center-2") { HomeInlineBanner(image, artwork.banner) } }
                        if (!state.mostVisitedItems.data.isNullOrEmpty()) item("visited") {
                            HomeProducts(R.string.most_visited_products, state.mostVisitedItems.data, onProduct, artwork.product)
                        }
                        center.drop(3).forEachIndexed { index, image ->
                            item("center-rest-$index") { HomeInlineBanner(image, artwork.banner) }
                        }
                        if (!state.mostDiscountedItems.data.isNullOrEmpty()) item("discounted") {
                            HomeProducts(R.string.most_discounted_products, state.mostDiscountedItems.data, onProduct, artwork.product)
                        }
                        if (failed) item("partial") {
                            ShopFeedback(stringResource(R.string.home_partial_error), kind = FeedbackKind.Error,
                                action = stringResource(R.string.retry_request), onAction = onRefresh)
                        }
                    }
                    item("services") { HomeServices(onService) }
                }
            }
        }
    }
}

/** Local artwork can be supplied by debug and test callers. The production route uses backend URLs. */
internal class HomeArtwork(
    val banner: (String) -> Int? = { null },
    val category: (String) -> Int? = { null },
    val product: (String) -> Int? = { null },
)
