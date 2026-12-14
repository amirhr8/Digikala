package ir.truelearn.digikala.feature.basket

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.model.basket.CartDetails
import ir.truelearn.digikala.util.DigitHelper
import ir.truelearn.digikala.util.Money

@Composable
internal fun commerceNumber(value: Long): String =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) DigitHelper.digitByLocateAndSeparator(value.toString())
    else DigitHelper.digitBySeparator(value.toString())

@Composable
internal fun CommercePanel(content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalShopColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surface,
        border = BorderStroke(ShopDimensions.border, colors.border),
    ) {
        Column(Modifier.padding(ShopSpace.md), verticalArrangement = Arrangement.spacedBy(ShopSpace.sm), content = content)
    }
}

@Composable
internal fun CartPriceDetailSection(item: CartDetails, shippingCost: Int? = null, total: Long? = null) {
    val colors = LocalShopColors.current
    CommercePanel {
        Text(
            stringResource(if (shippingCost == null) R.string.basket_summary else R.string.cost_details),
            style = MaterialTheme.typography.titleMedium,
        )
        CommerceDetailRow(stringResource(R.string.goods_price), commerceAmount(item.totalPrice))
        val percent = Money.discountPercent(item.totalDiscount, item.totalPrice)
        val discount = commerceAmount(item.totalDiscount)
        CommerceDetailRow(
            stringResource(R.string.goods_discount),
            if (percent > 0) stringResource(R.string.basket_discount_detail, commerceNumber(percent.toLong()), discount)
            else discount,
        )
        CommerceDetailRow(stringResource(R.string.goods_total_price), commerceAmount(item.payablePrice))
        if (shippingCost != null) {
            CommerceDetailRow(stringResource(R.string.delivery_cost), commerceAmount(shippingCost.toLong()))
            if (total != null) {
                HorizontalDivider(color = colors.border)
                CommerceDetailRow(stringResource(R.string.final_price), commerceAmount(total))
            }
        }
        Text(
            stringResource(if (shippingCost == null) R.string.shipping_cost_alert else R.string.shipping_cost_last_alert),
            style = MaterialTheme.typography.bodySmall, color = colors.muted,
        )
        HorizontalDivider(color = colors.border)
        CommerceDetailRow(
            stringResource(R.string.digiclub_score),
            stringResource(R.string.basket_score_value, commerceNumber(item.payablePrice / 100_000)),
        )
        Text(stringResource(R.string.digiclub_description), style = MaterialTheme.typography.bodySmall, color = colors.muted)
    }
}

@Composable
internal fun commerceQuantity(count: Int): String =
    pluralStringResource(R.plurals.basket_item_count, count, commerceNumber(count.toLong()))

@Composable
internal fun commerceAmount(toman: Long): String =
    stringResource(R.string.ds_price_with_unit, commerceNumber(toman), stringResource(R.string.ds_toman))

@Composable
internal fun CommerceDetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), color = LocalShopColors.current.muted, style = MaterialTheme.typography.bodyMedium)
        Text(value, Modifier.weight(1f), textAlign = TextAlign.End, style = MaterialTheme.typography.titleSmall)
    }
}
