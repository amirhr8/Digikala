package ir.truelearn.digikala.feature.basket

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopButton
import ir.truelearn.digikala.core.designsystem.component.ShopPrice
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.util.DigitHelper
import ir.truelearn.digikala.util.Money

@Composable
fun BuyProcessContinue(price: Long, shippingCost: Int = 0, onClick: () -> Unit) {
    val c = LocalShopColors.current
    val finalPrice = Money.add(price, shippingCost.toLong())
    val title = stringResource(if (shippingCost > 0) R.string.final_price else R.string.goods_total_price)
    val summary: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.End) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = c.muted)
            ShopPrice(DigitHelper.digitByLocateAndSeparator(finalPrice.toString()))
        }
    }
    val action: @Composable (Modifier) -> Unit = { modifier ->
        ShopButton(stringResource(R.string.purchase_process), onClick, modifier, enabled = finalPrice != null)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small,
        color = c.surface, border = BorderStroke(ShopDimensions.border, c.border),
    ) {
        BoxWithConstraints(Modifier.padding(ShopSpace.sm)) {
            if (maxWidth < 300.dp || LocalDensity.current.fontScale > 1.25f) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    summary()
                    action(Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    action(Modifier)
                    summary()
                }
            }
        }
    }
}
