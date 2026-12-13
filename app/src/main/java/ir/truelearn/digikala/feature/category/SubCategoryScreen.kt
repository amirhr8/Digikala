package ir.truelearn.digikala.feature.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.routeId
import ir.truelearn.digikala.util.DigitHelper

@Composable
fun SubCategoryScreen(
    navController: NavHostController,
    categoryId: String,
    title: String?,
    count: Int?,
    viewModel: CategoryViewModel = hiltViewModel(),
) {
    LaunchedEffect(categoryId, viewModel) { viewModel.selectCategory(categoryId) }
    val products = viewModel.productByCategoryList.collectAsLazyPagingItems()
    CatalogListing(
        title = title ?: stringResource(R.string.catalog_products),
        count = count,
        products = products,
        onBack = { navController.popBackStack() },
        onProduct = { id -> navController.navigate(Screen.ProductDetail.withArgs(id)) { launchSingleTop = true } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CatalogListing(
    title: String,
    products: LazyPagingItems<StoreProduct>,
    onBack: () -> Unit,
    onProduct: (String) -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    artwork: (String) -> Int? = { null },
) {
    val colors = LocalShopColors.current
    val hasProducts = products.itemCount > 0
    val states = products.loadState
    val refresh = states.refresh
    val append = states.append
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val cellWidth = if (LocalDensity.current.fontScale > 1.25f) 188.dp else ShopDimensions.productGridMin
    Surface(modifier.fillMaxSize(), color = colors.background) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(color = colors.surface) {
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = ShopSpace.xs),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    ShopIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.ds_back), onBack)
                    Text(title, Modifier.weight(1f).padding(vertical = ShopSpace.xs).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (count != null) {
                Text(localizedCatalogCount(count), Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth()
                    .padding(horizontal = ShopSpace.md, vertical = ShopSpace.xs), color = colors.muted,
                    style = MaterialTheme.typography.bodySmall)
            }
            PullToRefreshBox(
                isRefreshing = hasProducts && refresh is LoadState.Loading, onRefresh = products::refresh,
                modifier = Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth().weight(1f),
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(cellWidth),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(ShopSpace.md),
                    horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs),
                    verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
                ) {
                    if (!hasProducts) {
                        when (refresh) {
                            is LoadState.Loading -> items(4, key = { "loading-$it" }) { CatalogProductPlaceholder(it == 0) }
                            is LoadState.Error -> item("initial-error", span = { GridItemSpan(maxLineSpan) }) {
                                CatalogNotice(R.string.catalog_product_error, products::retry)
                            }
                            is LoadState.NotLoading -> item("empty", span = { GridItemSpan(maxLineSpan) }) {
                                ShopFeedback(stringResource(R.string.catalog_empty_products))
                            }
                        }
                    } else {
                        if (refresh is LoadState.Error || states.prepend is LoadState.Error) {
                            item("refresh-error", span = { GridItemSpan(maxLineSpan) }) {
                                CatalogNotice(R.string.catalog_product_error, products::retry)
                            }
                        }
                        items(products.itemCount, key = products.itemKey { it._id }, contentType = products.itemContentType { "product" }) { index ->
                            val product = products[index]
                            if (product == null) CatalogProductPlaceholder(announce = false)
                            else {
                                val id = product._id.routeId()
                                val rating = product.star.takeIf { it.isFinite() && it > 0 && it <= 5 }?.toString()
                                ShopCompactProductCard(
                                    shopPricedProduct(product.name, product.price, product.discountPercent, product.image,
                                        id?.let(artwork)).copy(
                                        seller = product.seller?.takeIf(String::isNotBlank),
                                        rating = if (rtl && rating != null) DigitHelper.digitByLocate(rating).replace('.', '٫') else rating,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    onOpen = id?.let { { onProduct(it) } },
                                    showDetails = true,
                                )
                            }
                        }
                        item("append", span = { GridItemSpan(maxLineSpan) }) {
                            when (append) {
                                is LoadState.Loading -> Box(Modifier.fillMaxWidth().padding(ShopSpace.sm),
                                    contentAlignment = Alignment.Center) { ShopLoading() }
                                is LoadState.Error -> CatalogNotice(R.string.catalog_append_error, products::retry)
                                is LoadState.NotLoading -> if (append.endOfPaginationReached && refresh is LoadState.NotLoading) {
                                    Text(stringResource(R.string.catalog_end), Modifier.padding(vertical = ShopSpace.xs),
                                        color = colors.muted, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogProductPlaceholder(announce: Boolean) {
    val colors = LocalShopColors.current
    val label = stringResource(R.string.ds_loading)
    val semantics = if (announce) Modifier.semantics {
        contentDescription = label
        liveRegion = LiveRegionMode.Polite
    } else Modifier
    Surface(Modifier.fillMaxWidth().then(semantics), shape = MaterialTheme.shapes.small, color = colors.surface) {
        Column(Modifier.padding(ShopSpace.xs), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1.35f).clip(MaterialTheme.shapes.small).background(colors.skeleton))
            repeat(3) { line ->
                Box(Modifier.fillMaxWidth(if (line == 0) 0.9f else 0.65f)
                    .height(ShopSpace.sm).clip(MaterialTheme.shapes.extraSmall).background(colors.skeleton))
            }
            Spacer(Modifier.height(ShopSpace.lg))
        }
    }
}
