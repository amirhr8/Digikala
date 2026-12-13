package ir.truelearn.digikala.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.util.DigitHelper

@Composable
fun ShopProductPainter(url: String?, @DrawableRes drawable: Int? = null): androidx.compose.ui.graphics.painter.Painter {
    val placeholder = painterResource(R.drawable.product_image_placeholder)
    return rememberAsyncImagePainter(
        model = drawable ?: url?.takeIf(String::isNotBlank),
        placeholder = placeholder, fallback = placeholder, error = placeholder,
        contentScale = ContentScale.Fit,
    )
}

@Composable
fun ShopProductImage(
    url: String?,
    modifier: Modifier = Modifier,
    description: String? = null,
    @DrawableRes drawable: Int? = null,
) {
    val fallback = painterResource(R.drawable.product_image_placeholder)
    AsyncImage(
        model = drawable ?: url?.takeIf(String::isNotBlank),
        contentDescription = description,
        modifier = modifier.clip(MaterialTheme.shapes.small).background(LocalShopColors.current.elevated),
        placeholder = fallback, error = fallback, fallback = fallback, contentScale = ContentScale.Fit,
    )
}

@Composable
fun ShopPrice(
    amount: String,
    modifier: Modifier = Modifier,
    unit: String = stringResource(R.string.ds_toman),
    original: String? = null,
    minimumLines: Int = 1,
) {
    Column(modifier, horizontalAlignment = Alignment.End) {
        if (original != null) {
            Text(
                original, color = LocalShopColors.current.muted, style = MaterialTheme.typography.bodySmall,
                textDecoration = TextDecoration.LineThrough,
            )
        }
        Text(stringResource(R.string.ds_price_with_unit, amount, unit), style = MaterialTheme.typography.titleMedium, minLines = minimumLines)
    }
}

@Composable
fun ShopDiscount(label: String) {
    val c = LocalShopColors.current
    Surface(color = c.discount, contentColor = c.onDiscount, shape = MaterialTheme.shapes.extraSmall) {
        Text(label, Modifier.padding(horizontal = ShopSpace.xs, vertical = ShopSpace.xxs), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun ShopRating(rating: String) {
    val description = stringResource(R.string.ds_rating, rating)
    Row(Modifier.semantics(mergeDescendants = true) { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(ShopSpace.xxs), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Star, null, tint = LocalShopColors.current.warning, modifier = Modifier.size(16.dp))
        Text(rating, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun ShopFavorite(selected: Boolean, onChange: (Boolean) -> Unit) {
    val label = stringResource(if (selected) R.string.ds_unfavorite else R.string.ds_favorite)
    IconToggleButton(selected, onChange, modifier = Modifier.sizeIn(minWidth = ShopDimensions.touch, minHeight = ShopDimensions.touch)) {
        Icon(if (selected) Icons.Default.Favorite else Icons.Default.FavoriteBorder, label, tint = LocalShopColors.current.action)
    }
}

@Composable
fun ShopSwatch(label: String, color: Color, selected: Boolean, onSelect: () -> Unit) {
    val c = LocalShopColors.current
    val stroke = animateColorAsState(
        if (selected) c.action else c.outline, tween(ShopMotion.selectionMillis), label = "Swatch outline",
    )
    Surface(
        modifier = Modifier.semantics { contentDescription = label }.selectable(selected, role = Role.RadioButton, onClick = onSelect),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(ShopDimensions.border, stroke.value),
    ) {
        Box(Modifier.size(ShopDimensions.touch), contentAlignment = Alignment.Center) {
            Box(Modifier.size(ShopDimensions.icon).clip(CircleShape).background(color))
        }
    }
}

@Composable
fun ShopAvailability(label: String) {
    Text(label, style = MaterialTheme.typography.labelMedium, color = LocalShopColors.current.muted)
}

enum class ProductCardKind { Vertical, Horizontal, Grid, Promotional, Bestseller }

data class ShopProduct(
    val title: String,
    val price: Long,
    val originalPrice: Long? = null,
    val discount: Int? = null,
    val rating: String? = null,
    val seller: String? = null,
    val availability: String? = null,
    val imageUrl: String? = null,
    @DrawableRes val image: Int? = null,
)

@Composable
fun ShopProductTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium)
}

@Composable
fun ShopProductCard(
    product: ShopProduct,
    kind: ProductCardKind,
    modifier: Modifier = Modifier,
    onOpen: (() -> Unit)? = null,
    favorite: Boolean? = null,
    onFavorite: ((Boolean) -> Unit)? = null,
) {
    val c = LocalShopColors.current
    val persian = LocalLayoutDirection.current == LayoutDirection.Rtl
    fun price(value: Long) = if (persian) DigitHelper.digitByLocateAndSeparator(value.toString())
        else DigitHelper.digitBySeparator(value.toString())

    val details: @Composable ColumnScope.() -> Unit = {
        ShopProductTitle(product.title)
        product.seller?.takeIf(String::isNotBlank)?.let { Text(it, color = c.muted, style = MaterialTheme.typography.bodySmall) }
        product.rating?.takeIf(String::isNotBlank)?.let { ShopRating(it) }
        product.availability?.takeIf(String::isNotBlank)?.let { ShopAvailability(it) }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs), horizontalAlignment = Alignment.End) {
            product.discount?.takeIf { it in 1..100 }?.let {
                val value = if (persian) DigitHelper.digitByLocate(it.toString()) else it.toString()
                ShopDiscount(stringResource(R.string.ds_percent, value))
            }
            ShopPrice(price(product.price), original = product.originalPrice?.takeIf { it > product.price }?.let(::price))
        }
        if (favorite != null && onFavorite != null) ShopFavorite(favorite, onFavorite)
    }
    val content: @Composable () -> Unit = {
        if (kind == ProductCardKind.Horizontal || kind == ProductCardKind.Bestseller) {
            Row(Modifier.fillMaxWidth().padding(ShopSpace.sm), horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
                ShopProductImage(product.imageUrl, Modifier.size(ShopDimensions.thumbnail), drawable = product.image)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs), content = details)
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(ShopSpace.sm), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                ShopProductImage(product.imageUrl, Modifier.fillMaxWidth().aspectRatio(if (kind == ProductCardKind.Promotional) 1.65f else 1.3f), drawable = product.image)
                details()
            }
        }
    }
    val container = when (kind) {
        ProductCardKind.Promotional -> c.promotion
        ProductCardKind.Bestseller -> c.elevated
        else -> c.surface
    }
    val border = BorderStroke(ShopDimensions.border, c.border)
    if (onOpen == null) Surface(modifier, MaterialTheme.shapes.medium, container, c.ink, border = border, content = content)
    else Surface(onOpen, modifier, shape = MaterialTheme.shapes.medium, color = container, contentColor = c.ink, border = border, content = content)
}

internal fun shopPricedProduct(name: String?, price: Long, discount: Int, url: String?, artwork: Int?): ShopProduct {
    val valid = discount.takeIf { it in 1..100 && price > 0L }
    val current = valid?.let { DigitHelper.applyDiscount(price, it) } ?: price
    return ShopProduct(name.orEmpty(), current, price.takeIf { valid != null && current < price }, valid,
        imageUrl = url, image = artwork)
}

@Composable
internal fun ShopCompactProductCard(
    product: ShopProduct,
    modifier: Modifier = Modifier,
    onOpen: (() -> Unit)? = null,
    showDetails: Boolean = false,
) {
    val colors = LocalShopColors.current
    val persian = LocalLayoutDirection.current == LayoutDirection.Rtl
    val typography = MaterialTheme.typography
    fun price(value: Long) = if (persian) DigitHelper.digitByLocateAndSeparator(value.toString())
        else DigitHelper.digitBySeparator(value.toString())
    val content: @Composable () -> Unit = {
        Column(Modifier.padding(ShopSpace.xs), verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs)) {
            ShopProductImage(product.imageUrl, Modifier.fillMaxWidth().aspectRatio(1.35f), drawable = product.image)
            Text(product.title, style = typography.bodyMedium, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (showDetails) {
                Row(Modifier.fillMaxWidth().heightIn(min = with(androidx.compose.ui.platform.LocalDensity.current) {
                    typography.labelSmall.lineHeight.toDp()
                }), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.xxs)) {
                    Text(product.seller.orEmpty(), Modifier.weight(1f), color = colors.muted,
                        style = typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    product.rating?.let { ShopRating(it) }
                }
            }
            Row(
                Modifier.fillMaxWidth().heightIn(min = with(androidx.compose.ui.platform.LocalDensity.current) {
                    typography.labelMedium.lineHeight.toDp()
                } + ShopSpace.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                product.discount?.let {
                    val digits = if (persian) DigitHelper.digitByLocate(it.toString()) else it.toString()
                    ShopDiscount(stringResource(R.string.ds_percent, digits))
                } ?: Spacer(Modifier.width(ShopSpace.xxs))
                product.originalPrice?.let {
                    Text(price(it), style = typography.labelSmall, color = colors.muted,
                        textDecoration = TextDecoration.LineThrough, modifier = Modifier.padding(start = ShopSpace.xxs))
                }
            }
            ShopPrice(
                if (product.price >= 0L) price(product.price) else stringResource(R.string.amount_unavailable),
                modifier = Modifier.fillMaxWidth(),
                unit = if (product.price >= 0L) stringResource(R.string.ds_toman) else "",
                minimumLines = 2,
            )
        }
    }
    val shape = MaterialTheme.shapes.small
    val border = BorderStroke(ShopDimensions.border, colors.border)
    if (onOpen == null) Surface(modifier, shape, colors.surface, colors.ink, border = border, content = content)
    else Surface(onOpen, modifier, shape = shape, color = colors.surface, contentColor = colors.ink,
        border = border, content = content)
}
