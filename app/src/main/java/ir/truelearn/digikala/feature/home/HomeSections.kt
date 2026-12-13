package ir.truelearn.digikala.feature.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.model.home.AmazingItem
import ir.truelearn.digikala.data.model.home.MainCategory
import ir.truelearn.digikala.data.model.home.Slider
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.util.DigitHelper

@Composable
internal fun HomeCarousel(banners: List<Slider>, artwork: (String) -> Int?) {
    val pager = rememberPagerState { banners.size }
    val colors = LocalShopColors.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
    ) {
        HorizontalPager(state = pager, key = { index -> "${banners[index]._id}:$index" },
            userScrollEnabled = banners.size > 1, modifier = Modifier.fillMaxWidth()) { index ->
            val banner = banners[index]
            BannerImage(banner, artwork(banner._id), Modifier.fillMaxWidth().aspectRatio(2.55f),
                stringResource(R.string.home_banner_position, index + 1, banners.size))
        }
        if (banners.size > 1) {
            val position = stringResource(R.string.home_banner_position, pager.currentPage + 1, banners.size)
            Row(Modifier.semantics { contentDescription = position },
                horizontalArrangement = Arrangement.spacedBy(ShopSpace.xxs)) {
                repeat(banners.size) { index ->
                    val active = index == pager.currentPage
                    Box(Modifier.size(if (active) 16.dp else 5.dp, 5.dp).clip(CircleShape)
                        .background(if (active) colors.action else colors.outline))
                }
            }
        }
    }
}

@Composable
private fun BannerImage(banner: Slider, artwork: Int?, modifier: Modifier, description: String? = null) {
    val colors = LocalShopColors.current
    val fallback = painterResource(R.drawable.product_image_placeholder)
    Box(modifier.clip(MaterialTheme.shapes.medium).background(colors.selected), contentAlignment = Alignment.Center) {
        if (artwork == null && banner.image.isNullOrBlank()) {
            Icon(Icons.Default.Image, description ?: stringResource(R.string.home_media_unavailable),
                tint = colors.muted, modifier = Modifier.size(ShopSpace.xxl))
        } else {
            AsyncImage(artwork ?: banner.image, description, Modifier.fillMaxSize(),
                placeholder = fallback, error = fallback, fallback = fallback, contentScale = ContentScale.Fit)
        }
    }
}

@Composable
internal fun HomeInlineBanner(banner: Slider, artwork: (String) -> Int?) {
    BannerImage(banner, artwork(banner._id), Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md).aspectRatio(3.2f))
}

@Composable
internal fun HomeBannerRow(banners: List<Slider>, artwork: (String) -> Int?) {
    LazyRow(contentPadding = PaddingValues(horizontal = ShopSpace.md),
        horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
        itemsIndexed(banners, key = { index, banner -> "${banner._id}:$index" }) { index, banner ->
            BannerImage(banner, artwork(banner._id), Modifier.width(176.dp).aspectRatio(1.7f),
                stringResource(R.string.home_banner_position, index + 1, banners.size))
        }
    }
}

@Composable
internal fun HomeCategories(categories: List<MainCategory>, artwork: (String) -> Int?, onCategory: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
        HomeSectionTitle(R.string.category_title)
        LazyRow(contentPadding = PaddingValues(horizontal = ShopSpace.md),
            horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            itemsIndexed(categories, key = { index, category -> "${category._id}:$index" }) { _, category ->
                HomeShortcut(category.name.orEmpty(), artwork(category._id), category.image,
                    category._id.takeIf { !it.isNullOrBlank() }?.let { id -> { onCategory(id) } })
            }
        }
    }
}

@Composable
private fun HomeShortcut(label: String, artwork: Int?, url: String? = null, onClick: (() -> Unit)?) {
    val shape = MaterialTheme.shapes.small
    val hit = if (onClick == null) Modifier else Modifier.clip(shape).clickable(role = Role.Button, onClick = onClick)
    val width = if (LocalDensity.current.fontScale > 1.25f) 114.dp else 86.dp
    Column(
        Modifier.width(width).then(hit).padding(ShopSpace.xxs),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs),
    ) {
        val colors = LocalShopColors.current
        Surface(color = colors.elevated, shape = shape) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                val model = artwork ?: url?.takeIf(String::isNotBlank)
                if (model == null || artwork == R.drawable.category_outline || artwork == R.drawable.cart_outline) {
                    Icon(painterResource(artwork ?: R.drawable.category_outline), null,
                        tint = colors.accent, modifier = Modifier.size(ShopDimensions.icon))
                } else {
                    val fallback = painterResource(R.drawable.product_image_placeholder)
                    AsyncImage(model, null, Modifier.fillMaxSize().padding(ShopSpace.xs),
                        placeholder = fallback, error = fallback, fallback = fallback, contentScale = ContentScale.Fit)
                }
            }
        }
        Text(label, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
internal fun HomeOffers(
    @StringRes title: Int, offers: List<AmazingItem>, onProduct: (String) -> Unit,
    artwork: (String) -> Int?, market: Boolean = false,
) {
    val colors = LocalShopColors.current
    val panel = if (market) colors.info else colors.action
    val ink = if (market) colors.background else colors.onAction
    Surface(Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md),
        shape = MaterialTheme.shapes.medium, color = panel, contentColor = ink) {
        Column(Modifier.padding(vertical = ShopSpace.sm), verticalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
            HomeSectionTitle(title)
            HomeProductRow(offers, { it._id }, onProduct) {
                homeProduct(it.name, it.price, it.discountPercent, it.image, artwork(it._id))
            }
        }
    }
}

@Composable
internal fun HomeProducts(
    @StringRes title: Int, products: List<StoreProduct>, onProduct: (String) -> Unit, artwork: (String) -> Int?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
        HomeSectionTitle(title)
        HomeProductRow(products, { it._id }, onProduct) {
            homeProduct(it.name, it.price, it.discountPercent, it.image, artwork(it._id))
        }
    }
}

@Composable
private fun <T> HomeProductRow(
    entries: List<T>, id: (T) -> String, onProduct: (String) -> Unit, item: (T) -> ShopProduct,
) {
    val width = if (LocalDensity.current.fontScale > 1.25f) 190.dp else 148.dp
    LazyRow(contentPadding = PaddingValues(horizontal = ShopSpace.md),
        horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
        itemsIndexed(entries, key = { index, entry -> "${id(entry)}:$index" }) { _, entry ->
            val key = id(entry)
            ShopCompactProductCard(item(entry), Modifier.width(width),
                key.takeIf { !it.isNullOrBlank() }?.let { { onProduct(it) } })
        }
    }
}

internal fun homeProduct(name: String?, price: Long, discount: Int, url: String?, artwork: Int?): ShopProduct {
    val valid = discount.takeIf { it in 1..100 && price > 0L }
    val current = valid?.let { DigitHelper.applyDiscount(price, it) } ?: price
    return ShopProduct(name.orEmpty(), current, price.takeIf { valid != null && current < price }, valid,
        imageUrl = url, image = artwork)
}

@Composable
private fun HomeSectionTitle(@StringRes title: Int) {
    ShopSectionHeader(stringResource(title), Modifier.padding(horizontal = ShopSpace.md).semantics { heading() })
}

@Composable
internal fun HomeBannerSkeleton() {
    val loading = stringResource(R.string.ds_loading)
    Box(Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md).aspectRatio(2.55f)
        .clip(MaterialTheme.shapes.medium).background(LocalShopColors.current.skeleton)
        .semantics { contentDescription = loading }, contentAlignment = Alignment.Center) {
        Icon(Icons.Default.Image, null, tint = LocalShopColors.current.outline)
    }
}

@Composable
internal fun HomeLoading() {
    Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.md)) {
        HomeBannerSkeleton()
        ShopSkeleton(Modifier.padding(horizontal = ShopSpace.md))
        Row(Modifier.padding(horizontal = ShopSpace.md), horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            repeat(2) {
                Box(Modifier.weight(1f).aspectRatio(0.82f).clip(MaterialTheme.shapes.medium)
                    .background(LocalShopColors.current.skeleton))
            }
        }
    }
}

private data class Service(@StringRes val title: Int, val artwork: Int, val url: String)
private val services = listOf(
    Service(R.string.digikala_jet, R.drawable.digijet, Constants.DIGIJET_URL),
    Service(R.string.digi_style, R.drawable.auction, Constants.AUCTION_URL),
    Service(R.string.digi_pay, R.drawable.digipay, Constants.DIGIPAY_URL),
    Service(R.string.pindo, R.drawable.pindo, Constants.PINDO_URL),
    Service(R.string.digi_shopping, R.drawable.shopping, Constants.SHOPPING_URL),
    Service(R.string.gift_card, R.drawable.giftcard, Constants.GIFT_CARD_URL),
    Service(R.string.digi_plus, R.drawable.digiplus, Constants.DIGIPLUS_URL),
    Service(R.string.more, R.drawable.more, Constants.MORE_URL),
)

@Composable
internal fun HomeServices(onService: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
        HomeSectionTitle(R.string.home_services)
        LazyRow(contentPadding = PaddingValues(horizontal = ShopSpace.md),
            horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            itemsIndexed(services, key = { _, service -> service.title }) { _, service ->
                HomeShortcut(stringResource(service.title), service.artwork) { onService(service.url) }
            }
        }
    }
}
