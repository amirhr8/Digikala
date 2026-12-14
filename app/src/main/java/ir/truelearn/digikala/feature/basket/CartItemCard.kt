package ir.truelearn.digikala.feature.basket

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.util.Money

@Composable
internal fun CartItemCard(
    item: CartItem,
    mode: CartStatus,
    onOpen: () -> Unit,
    onQuantity: (Int) -> Unit,
    onRemove: () -> Unit,
    onMove: () -> Unit,
) {
    val colors = LocalShopColors.current
    val current = mode == CartStatus.CURRENT_CART
    val discount = Money.discountAmount(item.price, item.discountPercent)
    CommercePanel {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(vertical = ShopSpace.xs),
            horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm),
        ) {
            ShopProductImage(item.image, Modifier.size(72.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                if (item.seller.isNotBlank()) {
                    Text(item.seller, color = colors.muted, style = MaterialTheme.typography.bodyMedium)
                }
                if (!current) Text(
                    commerceQuantity(item.count),
                    style = MaterialTheme.typography.bodySmall, color = colors.muted,
                )
            }
        }

        FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.md),
            verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
        ) {
            if (current) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShopIconButton(
                        if (item.count <= 1) Icons.Default.DeleteOutline else Icons.Default.Remove,
                        stringResource(if (item.count <= 1) R.string.basket_remove_item else R.string.ds_decrease),
                        { if (item.count <= 1) onRemove() else onQuantity(item.count - 1) },
                    )
                    Text(commerceNumber(item.count.toLong()), style = MaterialTheme.typography.titleSmall)
                    ShopIconButton(
                        Icons.Default.Add, stringResource(R.string.ds_increase),
                        { onQuantity(item.count + 1) }, enabled = item.count < Int.MAX_VALUE,
                    )
                }
            }
            Column(Modifier.align(Alignment.CenterVertically)) {
                if (discount == null) {
                    Text(stringResource(R.string.amount_unavailable), color = colors.error)
                } else {
                    if (discount > 0) Text(
                        stringResource(R.string.basket_item_savings, commerceAmount(discount)),
                        color = colors.action, style = MaterialTheme.typography.bodySmall,
                    )
                    if (item.count > 1) Text(
                        stringResource(R.string.basket_unit_price),
                        color = colors.muted, style = MaterialTheme.typography.labelSmall,
                    )
                    ShopPrice(
                        commerceNumber(item.price - discount),
                        original = if (discount > 0) commerceAmount(item.price) else null,
                    )
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            ShopButton(
                stringResource(if (current) R.string.save_to_next_list else R.string.basket_return_to_cart),
                onMove, kind = if (current) ShopButtonKind.Text else ShopButtonKind.Outlined,
            )
            if (!current) ShopButton(stringResource(R.string.delete_from_list), onRemove, kind = ShopButtonKind.Text)
        }
    }
}
