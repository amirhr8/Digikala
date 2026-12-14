package ir.truelearn.digikala.feature.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopButton
import ir.truelearn.digikala.core.designsystem.component.ShopButtonKind
import ir.truelearn.digikala.core.designsystem.component.ShopProductImage
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.data.model.basket.CartDetails
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.feature.basket.CommercePanel
import ir.truelearn.digikala.feature.basket.commerceQuantity
import ir.truelearn.digikala.util.DigitHelper

@Composable
internal fun CartItemReviewSection(totals: CartDetails, items: List<CartItem>, onDelivery: () -> Unit) {
    CommercePanel {
        Text(stringResource(R.string.deliveryAndTimeMethod), style = MaterialTheme.typography.titleMedium)
        Text(
            commerceQuantity(totals.totalCount),
            style = MaterialTheme.typography.bodyMedium, color = LocalShopColors.current.muted,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
            items(items, key = { it.itemId }) { item ->
                Column(Modifier.width(96.dp), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    ShopProductImage(item.image, Modifier.fillMaxWidth().height(72.dp), description = item.name)
                    Text(
                        commerceQuantity(item.count),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        Text(stringResource(R.string.pishtaz_post), style = MaterialTheme.typography.bodyLarge)
        Text(deliveryEstimate(), style = MaterialTheme.typography.bodySmall, color = LocalShopColors.current.muted)
        ShopButton(stringResource(R.string.checkout_delivery_details), onDelivery, kind = ShopButtonKind.Outlined)
    }
}

@Composable
internal fun deliveryEstimate(): String {
    val estimate = stringResource(R.string.delivery_delay)
    return if (LocalLayoutDirection.current == LayoutDirection.Rtl) DigitHelper.digitByLocate(estimate) else estimate
}
