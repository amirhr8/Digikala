package ir.truelearn.digikala.feature.product

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import com.google.gson.JsonObject
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.model.product_detail.*
import ir.truelearn.digikala.navigation.routeId
import ir.truelearn.digikala.util.DigitHelper

@Composable
internal fun productDigits(amount: Long): String =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) DigitHelper.digitByLocateAndSeparator(amount.toString())
    else DigitHelper.digitBySeparator(amount.toString())

private fun imageUrl(value: String?): String? = value?.takeIf { url ->
    val uri = Uri.parse(url)
    uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank() && uri.userInfo == null
}

@Composable
internal fun ProductGallery(product: ProductDetail, artwork: (String) -> Int?) {
    val images = product.imageSlider.orEmpty().filterNotNull().mapNotNull { image ->
        val drawable = artwork(image._id)
        val url = imageUrl(image.image)
        if (drawable == null && url == null) null else url to drawable
    }
    val colors = LocalShopColors.current
    Surface(color = colors.surface) {
        Column(Modifier.fillMaxWidth().padding(ShopSpace.md), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val height = (maxWidth / 1.32f).coerceAtMost(290.dp)
                if (images.isEmpty()) {
                    ShopProductImage(null, Modifier.fillMaxWidth().height(height), stringResource(R.string.pd_no_image))
                } else {
                    val pager = rememberPagerState { images.size }
                    HorizontalPager(pager, Modifier.fillMaxWidth().height(height), userScrollEnabled = images.size > 1) { index ->
                        val (url, drawable) = images[index]
                        ShopProductImage(url, Modifier.fillMaxSize(),
                            stringResource(R.string.pd_image_page, index + 1, images.size), drawable)
                    }
                    if (images.size > 1) {
                        val page = pager.currentPage.coerceIn(images.indices)
                        val position = stringResource(R.string.pd_image_page, page + 1, images.size)
                        Row(
                            Modifier.align(Alignment.BottomCenter).padding(ShopSpace.xs)
                                .clip(MaterialTheme.shapes.small).background(colors.surface)
                                .padding(horizontal = ShopSpace.xs, vertical = ShopSpace.xxs)
                                .semantics { contentDescription = position; liveRegion = LiveRegionMode.Polite },
                            horizontalArrangement = Arrangement.spacedBy(ShopSpace.xxs),
                        ) {
                            images.indices.take(12).forEach { index ->
                                val selected = index == page
                                Box(Modifier.size(if (selected) 12.dp else 5.dp, 5.dp).clip(CircleShape)
                                    .background(if (selected) colors.action else colors.outline))
                            }
                            if (images.size > 12) Text("${page + 1}/${images.size}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProductLoading() {
    val loading = stringResource(R.string.ds_loading)
    Column(Modifier.fillMaxWidth().padding(ShopSpace.md).semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(ShopSpace.md)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height((maxWidth / 1.32f).coerceAtMost(290.dp))
                .clip(MaterialTheme.shapes.medium).background(LocalShopColors.current.skeleton))
        }
        Text(loading, style = MaterialTheme.typography.bodyMedium)
        ShopSkeleton(Modifier.fillMaxWidth())
    }
}

@Composable
private fun ProductSection(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), color = LocalShopColors.current.surface) {
        Column(Modifier.padding(ShopSpace.md), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs), content = content)
    }
}

@Composable
private fun ProductHeading(title: String) {
    ShopSectionHeader(title, Modifier.semantics { heading() })
}

@Composable
internal fun ProductIdentity(product: ProductDetail) = ProductSection {
    product.category?.takeIf(String::isNotBlank)?.let {
        Text(it, color = LocalShopColors.current.accent, style = MaterialTheme.typography.labelLarge)
    }
    Text(product.name?.takeIf(String::isNotBlank) ?: stringResource(R.string.pd_title),
        Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
    product.star?.let { ratingLabel(it) }?.let { ShopRating(it) }
    product.commentCount?.takeIf { it >= 0 }?.let {
        Text(stringResource(R.string.pd_review_count, productDigits(it.toLong())), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ratingLabel(rating: Double): String? {
    if (!rating.isFinite() || rating !in 0.0..5.0 || rating == 0.0) return null
    val label = rating.toString()
    return if (LocalLayoutDirection.current == LayoutDirection.Rtl) DigitHelper.digitByLocate(label).replace('.', '٫') else label
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProductVariants(variants: List<ProductColor>, selected: ProductColor?, onSelect: (String) -> Unit) = ProductSection {
    ProductHeading(stringResource(R.string.pd_color))
    val colors = LocalShopColors.current
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs),
        verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
        variants.forEachIndexed { index, variant ->
            val active = variant._id == selected?._id
            val name = variant.color?.takeIf(String::isNotBlank) ?: stringResource(R.string.pd_variant, index + 1)
            val color = remember(variant.code) {
                val code = variant.code?.trim().orEmpty()
                runCatching { Color(android.graphics.Color.parseColor(if (code.matches(Regex("[0-9a-fA-F]{6}"))) "#$code" else code)) }.getOrNull()
            }
            Surface(shape = MaterialTheme.shapes.small, color = if (active) colors.selected else colors.surface,
                border = androidx.compose.foundation.BorderStroke(ShopDimensions.border, if (active) colors.action else colors.border)) {
                Row(Modifier.selectable(active, role = Role.RadioButton, onClick = { onSelect(variant._id) })
                    .heightIn(min = ShopDimensions.touch).padding(horizontal = ShopSpace.xs, vertical = ShopSpace.xxs),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    if (color != null) {
                        Surface(Modifier.size(18.dp), shape = CircleShape, color = color,
                            border = androidx.compose.foundation.BorderStroke(ShopDimensions.border, colors.outline)) {}
                    }
                    Text(name, Modifier.widthIn(max = 188.dp), style = MaterialTheme.typography.bodyMedium)
                    if (active) Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = colors.action)
                }
            }
        }
    }
}

@Composable
internal fun ProductSeller(seller: String) = ProductSection {
    ProductHeading(stringResource(R.string.seller))
    Text(seller, style = MaterialTheme.typography.bodyLarge)
}

internal fun JsonObject?.productSpecs(): List<Pair<String, String>> =
    this?.entrySet()?.mapNotNull { (name, value) ->
        if (name.isBlank() || value.isJsonNull) null
        else name to if (value.isJsonPrimitive) value.asString else value.toString()
    }.orEmpty()

@Composable
internal fun ProductSpecifications(specs: List<Pair<String, String>>, full: (() -> Unit)? = null) = ProductSection {
    ProductHeading(stringResource(R.string.technical_specifications))
    specs.forEachIndexed { index, (label, value) ->
        if (index > 0) HorizontalDivider(color = LocalShopColors.current.border)
        Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs)) {
            Text(label, color = LocalShopColors.current.muted, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
    if (full != null) ShopButton(stringResource(R.string.see_all), full, kind = ShopButtonKind.Outlined)
}

@Composable
internal fun ProductDescriptionSummary(raw: String, onFull: (() -> Unit)? = null, expanded: Boolean = false) = ProductSection {
    if (!expanded) ProductHeading(stringResource(R.string.pd_description))
    val text = remember(raw) {
        if (Regex("</?[a-zA-Z][^>]*>").containsMatchIn(raw))
            HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()
        else raw.trim()
    }
    if (text.isNotBlank()) Text(text, style = MaterialTheme.typography.bodyLarge,
        maxLines = if (expanded) Int.MAX_VALUE else 4, overflow = TextOverflow.Ellipsis)
    if (onFull != null) ShopButton(stringResource(R.string.pd_read_description), onFull, kind = ShopButtonKind.Outlined)
}

@Composable
internal fun ProductReviewCard(comment: Comment) {
    val colors = LocalShopColors.current
    Surface(color = colors.elevated, shape = MaterialTheme.shapes.small) {
        Column(Modifier.fillMaxWidth().padding(ShopSpace.sm), verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs)) {
            comment.title?.takeIf(String::isNotBlank)?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
            ratingLabel(comment.star.toDouble())?.let { ShopRating(it) }
            comment.description?.takeIf(String::isNotBlank)?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            comment.userName?.takeIf(String::isNotBlank)?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.muted) }
            val date = (comment.updatedAt?.takeIf(String::isNotBlank) ?: comment.createdAt)
                ?.substringBefore('T')?.takeIf(String::isNotBlank)
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val localized = remember(date, rtl) {
                val parts = date?.split('-')?.mapNotNull(String::toIntOrNull)
                if (rtl && parts?.size == 3 && parts[0] in 1..9999 && parts[1] in 1..12 && parts[2] in 1..31)
                    DigitHelper.digitByLocate(DigitHelper.gregorianToJalali(parts[0], parts[1], parts[2]))
                else date
            }
            localized?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = colors.muted) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProductReviews(product: ProductDetail, comments: List<Comment>, onReviews: (() -> Unit)?, onWrite: (() -> Unit)?) =
    ProductSection {
        ProductHeading(stringResource(R.string.pd_reviews))
        if (comments.isEmpty()) Text(stringResource(R.string.pd_no_reviews), color = LocalShopColors.current.muted)
        else comments.take(2).forEach { ProductReviewCard(it) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            if (onReviews != null && (comments.isNotEmpty() || (product.commentCount ?: 0) > 0)) {
                ShopButton(stringResource(R.string.see_all), onReviews, kind = ShopButtonKind.Outlined)
            }
            if (onWrite != null) ShopButton(stringResource(R.string.write_your_comment), onWrite, kind = ShopButtonKind.Text)
        }
    }

@Composable
internal fun ProductRelated(products: List<StoreProduct>, activeId: String, artwork: (String) -> Int?, onOpen: (String) -> Unit) {
    val entries = remember(products, activeId) {
        products.filterNotNull().filter { it._id.routeId() != null && it._id != activeId }.distinctBy { it._id }
    }
    if (entries.isEmpty()) return
    Surface(color = LocalShopColors.current.surface) {
        Column(Modifier.fillMaxWidth().padding(vertical = ShopSpace.md), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            ShopSectionHeader(stringResource(R.string.pd_related), Modifier.padding(horizontal = ShopSpace.md).semantics { heading() })
            LazyRow(contentPadding = PaddingValues(horizontal = ShopSpace.md),
                horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                items(entries, key = { it._id }) { item ->
                    val width = if (LocalDensity.current.fontScale > 1.25f) 190.dp else ShopDimensions.productGridMin
                    ShopCompactProductCard(shopPricedProduct(item.name, item.price, item.discountPercent,
                        imageUrl(item.image), artwork(item._id)), Modifier.width(width), onOpen = { onOpen(item._id) })
                }
            }
        }
    }
}

@Composable
internal fun ProductNotice(message: String) {
    Text(message, Modifier.fillMaxWidth().padding(ShopSpace.md).semantics { liveRegion = LiveRegionMode.Polite },
        color = LocalShopColors.current.error, style = MaterialTheme.typography.bodyMedium)
}

@Composable
internal fun ProductFavoriteAction(state: FavoriteUi, available: Boolean, onFavorite: (Boolean) -> Unit) {
    val selected = state.selected == true
    val label = stringResource(if (selected) R.string.ds_unfavorite else R.string.ds_favorite)
    val saving = state.status == ProductActionStatus.Saving
    IconToggleButton(selected, onFavorite, Modifier.size(ShopDimensions.touch),
        enabled = available && state.selected != null && !saving) {
        if (saving) ShopLoading(showLabel = false)
        else Icon(if (selected) Icons.Default.Favorite else Icons.Default.FavoriteBorder, label,
            tint = if (selected) LocalShopColors.current.action else LocalShopColors.current.ink)
    }
}

@Composable
internal fun ProductPurchaseBar(price: ProductPrice?, validId: Boolean, purchase: PurchaseUi, onAdd: () -> Unit, onBasket: () -> Unit) {
    val colors = LocalShopColors.current
    val busy = purchase.status == ProductActionStatus.Saving
    val quantity = purchase.quantity ?: 0
    Surface(color = colors.surface) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalDivider(color = colors.border)
            if (purchase.status == ProductActionStatus.Error) ProductNotice(stringResource(R.string.pd_basket_error))
            val priceBlock: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs)) {
                    if (price == null) Text(stringResource(R.string.amount_unavailable), color = colors.error)
                    else {
                        price.original?.let { original ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                                price.discount?.let { ShopDiscount(stringResource(R.string.ds_percent, productDigits(it.toLong()))) }
                                Text(productDigits(original), color = colors.muted, style = MaterialTheme.typography.bodySmall,
                                    textDecoration = TextDecoration.LineThrough)
                            }
                        }
                        ShopPrice(productDigits(price.current))
                    }
                }
            }
            val action: @Composable (Modifier) -> Unit = { modifier ->
                if (quantity > 0) ShopButton(stringResource(R.string.pd_in_basket, productDigits(quantity.toLong())),
                    onBasket, modifier, kind = ShopButtonKind.Outlined)
                else ShopButton(stringResource(R.string.add_to_basket), onAdd, modifier,
                    enabled = price != null && validId && purchase.quantity != null, loading = busy)
            }
            BoxWithConstraints(Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth().padding(ShopSpace.sm)) {
                if (maxWidth < 350.dp || LocalDensity.current.fontScale > 1.25f) {
                    Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                        priceBlock()
                        action(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
                        Box(Modifier.weight(1f)) { priceBlock() }
                        action(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
