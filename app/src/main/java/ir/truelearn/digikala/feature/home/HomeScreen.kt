package ir.truelearn.digikala.feature.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import ir.truelearn.digikala.core.session.LocalSession
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import ir.truelearn.digikala.feature.home.HomeViewModel

@Composable
fun HomeScreen(navController: NavHostController, viewModel: HomeViewModel = hiltViewModel()) {
    val language = LocalSession.current.language
    LaunchedEffect(language) { viewModel.selectLanguage(language) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(state, navController, viewModel::refresh)
}

@Composable
internal fun HomeContent(state: HomeUiState, navController: NavHostController, onRefresh: () -> Unit) {
    SwipeRefresh(state = rememberSwipeRefreshState(state.refreshing), onRefresh = onRefresh) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(bottom = 60.dp)) {
            item("search") { SearchBarSection() }
            item("slider") { TopSliderSection(state.slider) }
            item("showcase") { ShowcaseSection(navController) }
            item("amazing") { AmazingOfferSection(navController, state.amazingItems) }
            item("banners") { ProposalCardSection(state.banners) }
            item("market") { SuperMarketOfferSection(navController, state.superMarketItems) }
            item("categories") { CategoryListSection(state.categories) }
            item("banner-1") { CenterBannerSection(1, state.centerBannerItems) }
            item("best-sellers") { BestSellerOfferSection(state.bestSellerItems) }
            item("banner-2") { CenterBannerSection(2, state.centerBannerItems) }
            item("favorites") { MostFavoriteProductSection(navController, state.mostFavoriteItems) }
            item("banner-3") { CenterBannerSection(3, state.centerBannerItems) }
            item("visited") { MostVisitedOfferSection(state.mostVisitedItems) }
            item("banner-4") { CenterBannerSection(4, state.centerBannerItems) }
            item("banner-5") { CenterBannerSection(5, state.centerBannerItems) }
            item("discounted") { MostDiscountedSection(state.mostDiscountedItems) }
        }
    }
}
